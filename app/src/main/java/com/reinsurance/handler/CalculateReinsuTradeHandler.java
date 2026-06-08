package com.reinsurance.handler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import cn.hutool.core.map.MapUtil;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.system.service.ISysDictTypeService;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.enums.BasicDataEnums.FormulaType;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.query.DwsReinsuTradeQuery;
import com.reinsurance.utils.CedeoutUtils;
import com.reinsurance.utils.ReinsuJsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.system.service.ISysConfigService;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.CedeoutRateDataDTO;
import com.reinsurance.dto.ReservesFactorDTO;
import com.reinsurance.service.ICedeoutBatchLogService;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.service.ICedeoutRateInfoService;
import com.reinsurance.service.IFormulaService;
import com.reinsurance.service.IReservesFactorService;
import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 计算待分出保单<br/>
 * 1、获取所有待计算的原始分出记录<br/>
 * 2、查询准备金、费率、计算风险保额<br/>
 * 3、计算分出保额、分出保费、分保佣金、占用风险保额<br/>
 * 4、查询所有待计算的复制分出记录<br/>
 * 5、原始分出记录的字段值赋值给复制分出记录<br/>
 * 6、更新分出记录<br/>
 * @author wzcking
 * @date 2024-05-28 16:34:28
 * @version 1.0
 */

@Slf4j
@Component("calculateReinsuTradeHandler")
public class CalculateReinsuTradeHandler {
    
    @Autowired
	private IFormulaService formulaService;

    @Autowired
	private ISysConfigService sysConfigService;
    
    @Autowired
	private ISysDictTypeService sysDictTypeService;

	@Autowired
	private IReservesFactorService reservesFactorService;
	
	@Autowired
	private ICedeoutRateInfoService cedeoutRateInfoService;
	
	@Autowired
	private IDwsReinsuTradeService dwsReinsuTradeService;
	
	@Autowired
    private ICedeoutBatchLogService cedeoutBatchLogService;
	

	public void handler(String batchNo, JobParamDTO jobParam, CedeoutBatchLogDTO cedeoutBatchLogDTO) {
		try {
			log.info("再保计算待分出保单任务开始, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam));
			/**被保险人占用的风险保额*/
			Map<String, BigDecimal> insuredOccupyRiskAmount = new HashMap<String, BigDecimal>();
			/**查询所有个单分出未计算的再保数据*/
			int limit = Integer.valueOf(sysConfigService.selectConfigByKey(RsConstant.jobLimitRows));
			
			Map<String, String> mustHaveReservesRiskMap = MapUtil.newHashMap();
			List<SysDictData> mustHaveReservesRiskList = sysDictTypeService.selectDictDataByType(RsConstant.mustHaveReservesRiskCode);
			if(CollUtil.isNotEmpty(mustHaveReservesRiskList)) {//必须匹配准备金的险种列表
				mustHaveReservesRiskMap = mustHaveReservesRiskList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
			}
			
			Map<String, String> ignoreRateGetDutyCodeMap = MapUtil.newHashMap();
			List<SysDictData> ignoreRateGetDutyCodeList = sysDictTypeService.selectDictDataByType(RsConstant.ignoreRateGetDutyCode);
			if(CollUtil.isNotEmpty(ignoreRateGetDutyCodeList)) {//不需要匹配费率/折扣率/佣金率的给付责任
				ignoreRateGetDutyCodeMap = ignoreRateGetDutyCodeList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
			}
			
			while(true) {//循环处理，查询到的数据小于limit时跳出循环
				int passCount = 0;
				int failCount = 0;
				List<DwsReinsuTradeDTO> dwsReinsuTradeList = dwsReinsuTradeService.selectWaitCedeoutDwsReinsuTrade(jobParam, CedeoutEnums.数据_原始.getValue(), limit);
				if(CollUtil.isEmpty(dwsReinsuTradeList)) {
					log.info("再保计算待分出保单任务结束, 未查询到需要计算的分出保单");
					return;
				}
				for(DwsReinsuTradeDTO dwsReinsuTrade : dwsReinsuTradeList) {
					try {
						boolean calcReCost = !ignoreRateGetDutyCodeMap.containsKey(dwsReinsuTrade.getGetDutyCodes());
						if(StringUtils.isNotBlank(dwsReinsuTrade.getComRateCode()) && dwsReinsuTrade.getContYear() == BigDecimal.ONE.intValue()) {//第一个保单年度才计算佣金
							CedeoutRateDataDTO comRateData = cedeoutRateInfoService.selectCedeoutRateData(CedeoutEnums.费率维护_佣金率.getValue(), dwsReinsuTrade);
							if(comRateData == null) {//
								failCount++;
								log.error("再保计算待分出保单任务进行中, 未查询到分保佣金, id:{}", dwsReinsuTrade.getId());
								dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
								dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少佣金率.getValue());
								continue;
							}
							dwsReinsuTrade.setComRateDataId(comRateData.getId());
							dwsReinsuTrade.setComRateDataValue(comRateData.getRateValue());
						}
						
						if(CedeoutEnums.分出模式_净保费.getValue() == dwsReinsuTrade.getCedeoutMode()) {//净保费分保
							if(mustHaveReservesRiskMap.containsKey(dwsReinsuTrade.getRiskCode())){
								ReservesFactorDTO reservesFactor = reservesFactorService.selectReservesFactor(dwsReinsuTrade);
								if(reservesFactor == null) {//获取准备金
									failCount++;
									log.error("再保计算待分出保单任务进行中, 未查询到准备金, id:{}", dwsReinsuTrade.getId());
									dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
									dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少准备金.getValue());
									continue;
								}
								dwsReinsuTrade.setReservesId(reservesFactor.getId());
								dwsReinsuTrade.setReserves(CedeoutUtils.getContReserve(dwsReinsuTrade, reservesFactor));
							}else {
								dwsReinsuTrade.setReservesId(BigDecimal.ZERO.longValue());
								dwsReinsuTrade.setReserves(BigDecimal.ZERO);
							}
							
							if(calcReCost) {//需要匹配费率
								CedeoutRateDataDTO rateData = cedeoutRateInfoService.selectCedeoutRateData(CedeoutEnums.费率维护_费率.getValue(), dwsReinsuTrade);
								if(rateData == null) {//获取费率
									failCount++;
									log.error("再保计算待分出保单任务进行中, 未查询到分保费率, id:{}", dwsReinsuTrade.getId());
									dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
									dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少费率.getValue());
									continue;
								}
								dwsReinsuTrade.setRateDataId(rateData.getId());
								dwsReinsuTrade.setRateDataUnit(rateData.getRateUnit());
								dwsReinsuTrade.setRateDataValue(rateData.getRateValue());
								dwsReinsuTrade.setCedeoutRateDataValue(rateData.getRateValue());
								if(StringUtils.isNotBlank(dwsReinsuTrade.getDisRateCode())) {//折扣费率
									CedeoutRateDataDTO disRateData = cedeoutRateInfoService.selectCedeoutRateData(CedeoutEnums.费率维护_折扣率.getValue(), dwsReinsuTrade);
									if(disRateData == null) {//
										failCount++;
										log.error("再保计算待分出保单任务进行中, 未查询到分保折扣率, id:{}", dwsReinsuTrade.getId());
										dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
										dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少折扣率.getValue());
										continue;
									}
									dwsReinsuTrade.setDisRateDataId(disRateData.getId());
									dwsReinsuTrade.setDisRateDataValue(disRateData.getRateValue());
									dwsReinsuTrade.setCedeoutRateDataValue(dwsReinsuTrade.getRateDataValue().multiply(dwsReinsuTrade.getDisRateDataValue()).setScale(4, RoundingMode.HALF_UP));
								}
							}

							//计算保单的风险保额
							dwsReinsuTrade.setK1(CedeoutUtils.queryK(dwsReinsuTrade.getInsuredAppAge(), dwsReinsuTrade.getContYear(), BigDecimal.ZERO));
					        dwsReinsuTrade.setK2(CedeoutUtils.queryK(dwsReinsuTrade.getInsuredAppAge(), dwsReinsuTrade.getContYear(), BigDecimal.ONE));
							R<BigDecimal> formulaCalcResult = formulaService.getFormulaCalcResultValue(CedeoutEnums.计算大类_风险保额.getValue(), FormulaType.风险保额.getCode(), dwsReinsuTrade);
							if(formulaCalcResult.getCode() != R.SUCCESS) {
								failCount++;
								log.error("再保计算待分出保单任务进行中, 计算风险保额失败, id:{}", dwsReinsuTrade.getId());
								dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
								dwsReinsuTrade.setCalcFailCode(Integer.valueOf(formulaCalcResult.getMsg()));
								continue;
							}
							dwsReinsuTrade.setInitRiskAmount(formulaCalcResult.getData());
							
							if(CedeoutEnums.累计风险保额方式_责任层累计.getValue() == dwsReinsuTrade.getAddupAmountType()) {//累计风险保额
								//计算分出保额、自留额、占用风险保额
								BigDecimal occupyRiskAmount = BigDecimal.ZERO;
								String insuredAddupRiskCodeKey = dwsReinsuTrade.getInsuredNo() + RsConstant.splicing + dwsReinsuTrade.getAddupRiskCode();
								//获取被保险人已占用的风险保额
								if(insuredOccupyRiskAmount.containsKey(insuredAddupRiskCodeKey)) {
									occupyRiskAmount = insuredOccupyRiskAmount.get(insuredAddupRiskCodeKey);
								}else {
									DwsReinsuTradeQuery occupyRiskAmountQuery = new DwsReinsuTradeQuery();
									occupyRiskAmountQuery.setStatus(CedeoutEnums.状态_有效.getValue());
									occupyRiskAmountQuery.setInsuredNo(dwsReinsuTrade.getInsuredNo());
									occupyRiskAmountQuery.setAddupRiskCode(dwsReinsuTrade.getAddupRiskCode());
									occupyRiskAmountQuery.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
									occupyRiskAmountQuery.getParams().put("calcStatus", CedeoutEnums.计算状态_忽略.getValue());
									occupyRiskAmount = dwsReinsuTradeService.selectOccupyRiskAmountByInsuredNo(occupyRiskAmountQuery);
									insuredOccupyRiskAmount.put(insuredAddupRiskCodeKey, occupyRiskAmount);
								}

								if(CedeoutEnums.分出方式_溢额.getValue() == dwsReinsuTrade.getCedeoutWay()) {//溢额分保
									//1、已占用风险保额 >= 方案最大自留额 全部分出
									if(occupyRiskAmount.floatValue() >= dwsReinsuTrade.getProgrammeSelfAmount().floatValue()) {
										dwsReinsuTrade.setSelfAmount(BigDecimal.ZERO);
										dwsReinsuTrade.setSelfScale(BigDecimal.ZERO);
										dwsReinsuTrade.setCedeoutScale(BigDecimal.ONE);
										dwsReinsuTrade.setOccupyRiskAmount(BigDecimal.ZERO);
										dwsReinsuTrade.setCedeoutAmount(dwsReinsuTrade.getInitRiskAmount());
									}else {
										//2、根据方案计算出本单的自留额
										BigDecimal usableRiskAmount = dwsReinsuTrade.getInitRiskAmount().min(dwsReinsuTrade.getProgrammeSelfAmount());
										//3、方案最大自留额 >= 本单自留额+已占用风险保额，第2步的值全部自留
										if(dwsReinsuTrade.getProgrammeSelfAmount().floatValue() >= usableRiskAmount.add(occupyRiskAmount).floatValue()) {
											dwsReinsuTrade.setSelfAmount(usableRiskAmount);
										}else {//4、方案最大自留额 - 已占用自留额
											dwsReinsuTrade.setSelfAmount(dwsReinsuTrade.getProgrammeSelfAmount().subtract(occupyRiskAmount));
										}
									}
								}else if(CedeoutEnums.分出方式_成数.getValue() == dwsReinsuTrade.getCedeoutWay()) {//成数分保
									//1、根据方案计算出本单的自留额
									dwsReinsuTrade.setSelfAmount(dwsReinsuTrade.getInitRiskAmount().multiply(dwsReinsuTrade.getProgrammeSelfScale()));
								}else {//混合分保
									//1、已占用风险保额 >= 方案最大自留额 全部分出
									if(occupyRiskAmount.floatValue() >= dwsReinsuTrade.getProgrammeSelfAmount().floatValue()) {
										dwsReinsuTrade.setSelfAmount(BigDecimal.ZERO);
										dwsReinsuTrade.setSelfScale(BigDecimal.ZERO);
										dwsReinsuTrade.setCedeoutScale(BigDecimal.ONE);
										dwsReinsuTrade.setOccupyRiskAmount(BigDecimal.ZERO);
										dwsReinsuTrade.setCedeoutAmount(dwsReinsuTrade.getInitRiskAmount());
									}else {
										//1、根据方案计算出本单的自留额	min((保单保额 * 分保比例), 方案最大自留额)
										BigDecimal usableRiskAmount = dwsReinsuTrade.getInitRiskAmount().multiply(dwsReinsuTrade.getProgrammeSelfScale()).min(dwsReinsuTrade.getProgrammeSelfAmount());
										//2、方案溢额最大自留额 >= 本单自留额 + 已占用自留额，第1步的值全部自留
										if(dwsReinsuTrade.getProgrammeSelfAmount().floatValue() >= usableRiskAmount.add(occupyRiskAmount).floatValue()) {
											dwsReinsuTrade.setSelfAmount(usableRiskAmount);
										}else {//3、方案溢额最大自留额 - 已占用自留额
											dwsReinsuTrade.setSelfAmount(dwsReinsuTrade.getProgrammeSelfAmount().subtract(occupyRiskAmount));
										}
									}
								}
								dwsReinsuTrade.setCedeoutAmount(dwsReinsuTrade.getInitRiskAmount().subtract(dwsReinsuTrade.getSelfAmount()));
								dwsReinsuTrade.setCedeoutScale(CedeoutUtils.getCedeoutScale(dwsReinsuTrade));
								dwsReinsuTrade.setSelfScale(CedeoutUtils.getSelfScale(dwsReinsuTrade));
								dwsReinsuTrade.setOccupyRiskAmount(dwsReinsuTrade.getSelfAmount());
								occupyRiskAmount = occupyRiskAmount.add(dwsReinsuTrade.getOccupyRiskAmount());
								insuredOccupyRiskAmount.put(insuredAddupRiskCodeKey, occupyRiskAmount);
							}else {//不累计风险保额，按方案配置的进行分保
								dwsReinsuTrade.setOccupyRiskAmount(BigDecimal.ZERO);
								if(CedeoutEnums.分出方式_溢额.getValue() == dwsReinsuTrade.getCedeoutWay()) {//溢额分保
									dwsReinsuTrade.setSelfAmount(dwsReinsuTrade.getInitRiskAmount().min(dwsReinsuTrade.getProgrammeSelfAmount()));
								}else if(CedeoutEnums.分出方式_成数.getValue() == dwsReinsuTrade.getCedeoutWay()) {//成数分保
									dwsReinsuTrade.setSelfAmount(dwsReinsuTrade.getInitRiskAmount().multiply(dwsReinsuTrade.getProgrammeSelfScale()));
								}else {//混合分保
									//1、先计算成数自留比例保额
									BigDecimal selfScaleAmount = dwsReinsuTrade.getInitRiskAmount().multiply(dwsReinsuTrade.getProgrammeSelfScale());
									//2、min(自留比例保额, 溢额分保的自留额)两者取小做为自留额
									dwsReinsuTrade.setSelfAmount(selfScaleAmount.min(dwsReinsuTrade.getProgrammeSelfAmount()));
								}
								dwsReinsuTrade.setCedeoutAmount(dwsReinsuTrade.getInitRiskAmount().subtract(dwsReinsuTrade.getSelfAmount()));
								dwsReinsuTrade.setCedeoutScale(CedeoutUtils.getCedeoutScale(dwsReinsuTrade));
								dwsReinsuTrade.setSelfScale(CedeoutUtils.getSelfScale(dwsReinsuTrade));
							}
							if(dwsReinsuTrade.getCedeoutAmount() != null && dwsReinsuTrade.getCedeoutAmount().floatValue() > 0) {
								dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
								//计算基础再保费、次标再保费、分保佣金
								dwsReinsuTrade.setCedeoutPremium(CedeoutUtils.getCedeoutPremium(dwsReinsuTrade));
								dwsReinsuTrade.setCedeoutAddPremium(CedeoutUtils.getCedeoutAddPremium(dwsReinsuTrade));
								dwsReinsuTrade.setCedeoutTotalPremium(CedeoutUtils.getCedeoutTotalPremium(dwsReinsuTrade));
								dwsReinsuTrade.setCedeoutCommission(CedeoutUtils.getCedeoutCommission(dwsReinsuTrade));
							}else {
								dwsReinsuTrade.setSelfScale(BigDecimal.ONE);
								dwsReinsuTrade.setCedeoutScale(BigDecimal.ZERO);
								dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_忽略.getValue());
							}
						}else {//毛保费分保
							dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
							dwsReinsuTrade.setSelfScale(dwsReinsuTrade.getProgrammeSelfScale());
							dwsReinsuTrade.setCedeoutScale(BigDecimal.ONE.subtract(dwsReinsuTrade.getSelfScale()));
							dwsReinsuTrade.setCedeoutPremium(CedeoutUtils.getCedeoutPremium(dwsReinsuTrade));
							dwsReinsuTrade.setCedeoutAddPremium(CedeoutUtils.getCedeoutAddPremium(dwsReinsuTrade));
							dwsReinsuTrade.setCedeoutTotalPremium(CedeoutUtils.getCedeoutTotalPremium(dwsReinsuTrade));
							dwsReinsuTrade.setCedeoutCommission(CedeoutUtils.getCedeoutCommission(dwsReinsuTrade));
						}
						//计算增值税
						dwsReinsuTrade.setAddedTax(CedeoutUtils.getAddedTax(dwsReinsuTrade));
						dwsReinsuTrade.setUpdateBy(jobParam.getExecutor());
						dwsReinsuTrade.setUpdateTime(DateUtils.getNowDate());
						log.info("再保计算待分出保单任务进行中, 原始分出记录计算完成, id:{}", dwsReinsuTrade.getId());
						passCount++;
					}catch(Exception e) {
						failCount++;
						dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
						dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_系统异常.getValue());
						log.error("再保计算待分出保单任务进行中, 原始分出记录计算出错, id:{}", dwsReinsuTrade.getId(), e);
					}
				}
				int result = dwsReinsuTradeService.updateBatchDwsReinsuTrade(dwsReinsuTradeList);
				if(result > 0 && cedeoutBatchLogDTO != null) {
					cedeoutBatchLogDTO.setPassCount(passCount);
		        	cedeoutBatchLogDTO.setFailCount(failCount);
		        	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLogDTO);
				}
				if(dwsReinsuTradeList.size() < limit) {//已处理完成
					break;
				}
			}
			
			dwsReinsuTradeService.updateCopyDwsReinsuTradeBySrcDwsReinsuTrade();
			
			//处理复制数据
			while(true) {//循环处理，查询到的数据小于limit时跳出循环
				int passCount = 0;
				int failCount = 0;
				List<DwsReinsuTradeDTO> copyDwsReinsuTradeList = dwsReinsuTradeService.selectWaitCedeoutDwsReinsuTrade(jobParam, CedeoutEnums.数据_复制.getValue(), limit);
				if(CollUtil.isEmpty(copyDwsReinsuTradeList)) {
					log.info("再保计算待分出保单任务结束, 未查询到需要计算的分出保单");
					return;
				}
				for(DwsReinsuTradeDTO copyDwsReinsuTrade : copyDwsReinsuTradeList) {
					try {
						boolean calcReCost = !ignoreRateGetDutyCodeMap.containsKey(copyDwsReinsuTrade.getGetDutyCodes());
						if(StringUtils.isNotBlank(copyDwsReinsuTrade.getComRateCode()) && copyDwsReinsuTrade.getContYear() == BigDecimal.ONE.intValue()) {//第一个保单年度才计算佣金
							CedeoutRateDataDTO comRateData = cedeoutRateInfoService.selectCedeoutRateData(CedeoutEnums.费率维护_佣金率.getValue(), copyDwsReinsuTrade);
							if(comRateData == null) {//
								failCount++;
								log.error("再保计算待分出保单任务进行中, 未查询到分保佣金率, id:{}", copyDwsReinsuTrade.getId());
								copyDwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
								copyDwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少佣金率.getValue());
								continue;
							}
							copyDwsReinsuTrade.setComRateDataId(comRateData.getId());
							copyDwsReinsuTrade.setComRateDataValue(comRateData.getRateValue());
						}
						
						if(CedeoutEnums.分出模式_净保费.getValue() == copyDwsReinsuTrade.getCedeoutMode()) {//净保费分保
							if(calcReCost) {//需要匹配费率
								CedeoutRateDataDTO rateData = cedeoutRateInfoService.selectCedeoutRateData(CedeoutEnums.费率维护_费率.getValue(), copyDwsReinsuTrade);
								if(rateData == null) {//
									failCount++;
									log.error("再保计算待分出保单任务进行中, 未查询到分保费率, id:{}", copyDwsReinsuTrade.getId());
									copyDwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
									copyDwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少费率.getValue());
									continue;
								}
								copyDwsReinsuTrade.setRateDataId(rateData.getId());
								copyDwsReinsuTrade.setRateDataUnit(rateData.getRateUnit());
								copyDwsReinsuTrade.setRateDataValue(rateData.getRateValue());
								copyDwsReinsuTrade.setCedeoutRateDataValue(rateData.getRateValue());

								if(StringUtils.isNotBlank(copyDwsReinsuTrade.getDisRateCode())) {//折扣费率
									CedeoutRateDataDTO disRateData = cedeoutRateInfoService.selectCedeoutRateData(CedeoutEnums.费率维护_折扣率.getValue(), copyDwsReinsuTrade);
									if(disRateData == null) {//
										failCount++;
										log.error("再保计算待分出保单任务进行中, 未查询到折扣率, id:{}", copyDwsReinsuTrade.getId());
										copyDwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
										copyDwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少折扣率.getValue());
										continue;
									}
									copyDwsReinsuTrade.setDisRateDataId(disRateData.getId());
									copyDwsReinsuTrade.setDisRateDataValue(disRateData.getRateValue());
									copyDwsReinsuTrade.setCedeoutRateDataValue(copyDwsReinsuTrade.getRateDataValue().multiply(copyDwsReinsuTrade.getDisRateDataValue()).setScale(4, RoundingMode.HALF_UP));
								}
							}
							
							if(copyDwsReinsuTrade.getCedeoutAmount() != null && copyDwsReinsuTrade.getCedeoutAmount().floatValue() > 0) {
								copyDwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
							}else {
								copyDwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_忽略.getValue());
							}
						}else {
							copyDwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
						}
						//计算基础再保费、次标再保费、分保佣金
						copyDwsReinsuTrade.setCedeoutPremium(CedeoutUtils.getCedeoutPremium(copyDwsReinsuTrade));
						copyDwsReinsuTrade.setCedeoutAddPremium(CedeoutUtils.getCedeoutAddPremium(copyDwsReinsuTrade));
						copyDwsReinsuTrade.setCedeoutTotalPremium(CedeoutUtils.getCedeoutTotalPremium(copyDwsReinsuTrade));
						copyDwsReinsuTrade.setCedeoutCommission(CedeoutUtils.getCedeoutCommission(copyDwsReinsuTrade));
						//计算增值税
						copyDwsReinsuTrade.setAddedTax(CedeoutUtils.getAddedTax(copyDwsReinsuTrade));
						passCount++;
					}catch(Exception e) {
						failCount++;
						copyDwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
						copyDwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_系统异常.getValue());
						log.error("再保计算待分出保单任务进行中, 复制分出记录计算出错, id:{}", copyDwsReinsuTrade.getId(), e);
					}
				}
				int result = dwsReinsuTradeService.updateBatchDwsReinsuTrade(copyDwsReinsuTradeList);
				if(result > 0 && cedeoutBatchLogDTO != null) {
					cedeoutBatchLogDTO.setPassCount(passCount);
		        	cedeoutBatchLogDTO.setFailCount(failCount);
		        	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLogDTO);
				}
				if(copyDwsReinsuTradeList.size() < limit) {//已处理完成
					break;
				}
			}
			log.info("再保计算待分出保单任务完成, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam));
		}catch(Exception e) {
			log.error("再保计算待分出保单任务出错, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam), e);
		}
	}
	
}
