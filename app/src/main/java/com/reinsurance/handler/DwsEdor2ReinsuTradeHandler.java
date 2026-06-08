package com.reinsurance.handler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.jd.lightning.system.service.ISysConfigService;
import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.enums.BasicDataEnums.HandleStatus;
import com.reinsurance.enums.BasicDataEnums.InvalidStateReason;
import com.reinsurance.enums.BasicDataEnums.InvalidStateType;
import com.reinsurance.query.*;
import com.reinsurance.utils.CedeoutUtils;
import com.reinsurance.utils.ReinsuJsonUtil;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.dto.RiskLiabilityDTO;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.CedeoutLiabilityContractRelDTO;
import com.reinsurance.dto.CedeoutProgrammeDTO;
import com.reinsurance.dto.CedeoutProgrammeLiabilityDTO;
import com.reinsurance.dto.CedeoutProgrammeRateDTO;
import com.reinsurance.dto.CedeoutVirtualCompanyDTO;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.service.ICedeoutProgrammeService;
import com.reinsurance.service.IDwsContHistoryService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 获取保全数据转换为摊回、分保数据<br/>
 * 1、获取所有未处理的保全记录<br/>
 * 2、获取保全记录最后的分出记录<br/>
 * 3、根据分出记录产生摊回记录<br/>
 * 4、判断保全项目是否需要产生新的分保记录<br/>
 * 5、根据险种编码、再保责任、保单生效日匹配再保方案<br/>
 * 6、产生新的分保记录<br/>
 * 7、根据虚拟合同的分出公司进行数据复制<br/>
 * 8、逐一保全插入分出摊回记录表(包括计算风险保额)
 * 
 * @author wzcking
 * @version 1.1
 * @date 2025-01-13 21:12:08
 */

@Slf4j
@Component("dwsEdor2ReinsuTradeHandler")
public class DwsEdor2ReinsuTradeHandler {
	
	@Autowired
	private ISysConfigService sysConfigService;
	
	@Autowired
	private IDwsContHistoryService dwsContHistoryService;
    
	@Autowired
	private IDwsReinsuTradeService dwsReinsuTradeService;
    
	@Autowired
    private ICedeoutProgrammeService cedeoutProgrammeService;
    
    @Autowired
    private CalculateReinsuTradeHandler calculateReinsuTradeHandler;

	public void handler(String batchNo, JobParamDTO jobParam, CedeoutBatchLogDTO cedeoutBatchLog) {
		log.error("再保保全批处理开始, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam));
		try {
			String mysqlBaseName = sysConfigService.selectConfigByKey(RsConstant.mysqlBaseName);
			int limit = Integer.valueOf(sysConfigService.selectConfigByKey(RsConstant.jobOnceMaxRows));
			Map<String, Object> cedeoutConfigMap = cedeoutProgrammeService.getCedeoutConfigByParams(CedeoutEnums.缴费频率_年交.getValue(), DataTrackType.常规数据.getCode());
			while(true) {//循环处理，查询到的数据小于limit时跳出循环
				List<DwsContHistoryEntity> edorHistoryList = dwsContHistoryService.selectHistoryListByBusiType(null, CedeoutEnums.业务类型_保全.getValue(), HandleStatus.未处理.getCode(), jobParam.getEndDate(), limit);
				if(CollUtil.isEmpty(edorHistoryList)) {
					log.info("再保保全批处理执行中, 未查询待处理的保全, batchNo:{}", batchNo);
                    break;
				}
				List<Map<String, Object>> updateHistoryList = new ArrayList<Map<String, Object>>();
				Map<String, List<DwsContHistoryEntity>> edorContLiabilityMap = dwsContHistoryService.selectEdorContReLiabilityByUniqueKeys(mysqlBaseName, edorHistoryList);
				for(DwsContHistoryEntity edorHistory : edorHistoryList) {
					List<DwsContHistoryEntity> contLiabilityList = edorContLiabilityMap.get(edorHistory.getUniqueKey());
					Map<String, Object> edorResultMap = this.handlerEdor(jobParam, cedeoutBatchLog, edorHistory, contLiabilityList, cedeoutConfigMap);
					updateHistoryList.add(edorResultMap);
				}
				dwsContHistoryService.updateBatchHistoryHandleStatus(updateHistoryList);
				if(edorHistoryList.size() < limit) {//已处理完成
					break;
				}
			}
			log.error("再保保全批处理完成, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam));
		} catch (Exception e) {
			log.error("再保保全批处理出错, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam), e);
		}
	}
	
	/**
	 * 处理保全逻辑（摊回/分出）
	 * @param jobParam
	 * @param cedeoutBatchLog
	 * @param edorHistory
	 * @param contLiabilityList
	 * @param cedeoutConfigMap
	 * @return
	 */
	private Map<String, Object> handlerEdor(JobParamDTO jobParam, CedeoutBatchLogDTO cedeoutBatchLog, DwsContHistoryEntity edorHistory, List<DwsContHistoryEntity> contLiabilityList, Map<String, Object> cedeoutConfigMap){
		String handleErrorMsg = null;
		int handleStatus = HandleStatus.处理成功.getCode();
		Map<String, Object> edorResultMap = MapUtil.newHashMap();
		edorResultMap.put("busi_type", edorHistory.getBusiType());
		edorResultMap.put("unique_key", edorHistory.getUniqueKey());
		try {
			List<DwsReinsuTradeDTO> cedeoutReinsuTradeList = this.getLastCedeoutReinsuTradeList(edorHistory.getContNo(), edorHistory.getBusiOccurDate());
			if (CedeoutStrEnums.保全_犹退.getValue().equals(edorHistory.getEdorType())
					|| CedeoutStrEnums.保全_退保.getValue().equals(edorHistory.getEdorType())
					|| CedeoutStrEnums.保全_协退.getValue().equals(edorHistory.getEdorType())
					|| CedeoutStrEnums.保全_加保.getValue().equals(edorHistory.getEdorType())
					|| CedeoutStrEnums.保全_新增险种.getValue().equals(edorHistory.getEdorType())) {//需要产生摊回记录

				if (CedeoutStrEnums.保全_犹退.getValue().equals(edorHistory.getEdorType())
						|| CedeoutStrEnums.保全_退保.getValue().equals(edorHistory.getEdorType())
						|| CedeoutStrEnums.保全_协退.getValue().equals(edorHistory.getEdorType())){
					if(CollUtil.isEmpty(cedeoutReinsuTradeList)) {
						edorResultMap.put("handle_date", DateUtils.getNowDate());
						edorResultMap.put("handle_status", HandleStatus.处理失败.getCode());
						edorResultMap.put("handle_error_msg", "未查询到分出记录, 无法产生摊回记录");
						edorResultMap.put("handle_error_num", edorHistory.getHandleErrorNum() + 1);
						return edorResultMap;
					}
				}
				this.createReturnReinsuTradeList(cedeoutBatchLog, edorHistory, cedeoutReinsuTradeList);
			}
			if (CedeoutStrEnums.保全_加保.getValue().equals(edorHistory.getEdorType())
					|| CedeoutStrEnums.保全_新增险种.getValue().equals(edorHistory.getEdorType())
					|| CedeoutStrEnums.保全_复效.getValue().equals(edorHistory.getEdorType())
					|| CedeoutStrEnums.保全_回退.getValue().equals(edorHistory.getEdorType())) {//需要产生分记录
				if(MapUtil.isEmpty(cedeoutConfigMap)) {
					handleStatus = HandleStatus.无需处理.getCode();
					handleErrorMsg = "未查询到方案信息, 无法产生新的分出";
					log.info("再保保全批处理执行中, " + handleErrorMsg + ", edorHistory:{}", ReinsuJsonUtil.toJsonString(edorHistory));
				}else {
					if(CollUtil.isEmpty(contLiabilityList)) {//获取原保保单责任
						handleStatus = HandleStatus.处理失败.getCode();
						handleErrorMsg = "未查询保单信息, 无法产生新的分出";
						log.info("再保保全批处理执行中, 未找到有效保单, edorHistory:{}", ReinsuJsonUtil.toJsonString(edorHistory));
					}else {
						R<List<DwsReinsuTradeDTO>> result = this.createCedeoutReinsuTradeList(cedeoutBatchLog, edorHistory, contLiabilityList, cedeoutConfigMap);
						if(R.FAIL == result.getCode()){//失败
							handleErrorMsg = result.getMsg();
							handleStatus = HandleStatus.处理失败.getCode();
						}else {
							List<DwsReinsuTradeDTO> insertReinsuTradeList = result.getData();
							int insertRows = dwsReinsuTradeService.insertBatchDwsReinsuTradeByPool(insertReinsuTradeList);
							if(insertRows != insertReinsuTradeList.size()) {
								handleErrorMsg = "保存分出记录出错";
								handleStatus = HandleStatus.处理失败.getCode();
							}else {
								log.info("再保保全批处理执行中, 生成分出记录, edorHistory:{}, 分出条数:{}", ReinsuJsonUtil.toJsonString(edorHistory), insertRows);
								calculateReinsuTradeHandler.handler(cedeoutBatchLog.getBatchNo(), jobParam, cedeoutBatchLog);
							}
						}
					}
				}
			}
		}catch(Exception e) {
			handleErrorMsg = "系统异常" + e.getMessage();
			handleStatus = HandleStatus.处理失败.getCode();
			log.error("再保保全批处理执行中, edorHistory:{}, 错误原因：", ReinsuJsonUtil.toJsonString(edorHistory), e);
		}
		edorResultMap.put("handle_status", handleStatus);
		edorResultMap.put("handle_error_msg", handleErrorMsg);
		edorResultMap.put("handle_date", DateUtils.getNowDate());
		if(HandleStatus.处理失败.getCode() == handleStatus) {
			edorResultMap.put("handle_error_num", edorHistory.getHandleErrorNum() + 1);
		}else {
			edorResultMap.put("handle_error_num", 0);
		}
		return edorResultMap;
	}
	
	/**
	 * 查询保单的最后一次分出
	 * @param contNo
	 * @param busiOccurDate
	 * @return
	 */
	private List<DwsReinsuTradeDTO> getLastCedeoutReinsuTradeList(String contNo, Date busiOccurDate){
		DwsReinsuTradeQuery dwsReinsuTradeQuery = new DwsReinsuTradeQuery();
		dwsReinsuTradeQuery.setContNo(contNo);
		dwsReinsuTradeQuery.setBusiOccurDate(busiOccurDate);
        dwsReinsuTradeQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        dwsReinsuTradeQuery.setDataType(CedeoutEnums.数据类型_分出.getValue());
        dwsReinsuTradeQuery.getParams().put("returnStatus", Arrays.asList(CedeoutEnums.摊回状态_未摊回.getValue()));
        dwsReinsuTradeQuery.getParams().put("calcStatus", Arrays.asList(CedeoutEnums.计算状态_成功.getValue(), CedeoutEnums.计算状态_忽略.getValue()));
        return dwsReinsuTradeService.selectWaitReturnOnCedeoutReinsuTrade(dwsReinsuTradeQuery);
	}
	
	/**
	 * 生成摊回记录
	 * @param cedeoutBatchLog
	 * @param edorHistory
	 * @param cedeoutReinsuTradeList
	 */
	private void createReturnReinsuTradeList(CedeoutBatchLogDTO cedeoutBatchLog, DwsContHistoryEntity edorHistory, List<DwsReinsuTradeDTO> cedeoutReinsuTradeList)throws Exception {
		try {
			if(CollUtil.isEmpty(cedeoutReinsuTradeList)) {
				return;
			}
			List<DwsReinsuTradeDTO> returnReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
			for(DwsReinsuTradeDTO cedeoutReinsuTrade : cedeoutReinsuTradeList) {
				//月缴 ： 加保、新增：复效 回退 当月不需要处理
				if(cedeoutReinsuTrade.getRsPayIntv() == CedeoutEnums.缴费频率_月交.getValue()){
					if(CedeoutStrEnums.保全_加保.getValue().equals(edorHistory.getEdorType())
							|| CedeoutStrEnums.保全_新增险种.getValue().equals(edorHistory.getEdorType())
							|| CedeoutStrEnums.保全_复效.getValue().equals(edorHistory.getEdorType())
							|| CedeoutStrEnums.保全_回退.getValue().equals(edorHistory.getEdorType())) {
						return;
					}
					//月缴 ： 协议退保、退保：释放风险保额（修改分出记录的风险保额），不产生摊回。
					if(CedeoutStrEnums.保全_协退.getValue().equals(edorHistory.getEdorType())
							|| CedeoutStrEnums.保全_退保.getValue().equals(edorHistory.getEdorType())) {
						if(cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
							cedeoutReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//释放占用的风险保额
						}
						cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
						cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
						cedeoutReinsuTrade.setReturnReason("保全摊回(未达溢额线)月缴,保全Id:" + edorHistory.getId());
						continue;
					}
				}
				if(CedeoutEnums.计算状态_忽略.getValue() == cedeoutReinsuTrade.getCalcStatus()) {//未达溢额线的分出记录，在原记录上释放风险保额
            		if(cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
            			cedeoutReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//有可能之前续期已释放，不能重复释放；只有未摊回状态才释放
                	}
            		cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
            		cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
            		cedeoutReinsuTrade.setReturnReason("保全摊回(未达溢额线),保全Id:" + edorHistory.getId());
            		continue;
            	}
				DwsReinsuTradeDTO returnReinsuTrade = new DwsReinsuTradeDTO();
				BeanUtils.copyProperties(edorHistory, returnReinsuTrade);
				BeanUtils.copyProperties(cedeoutReinsuTrade, returnReinsuTrade, RsConstant.return_copy_cedeout_ignore_fields);
				
				if (CedeoutStrEnums.保全_犹退.getValue().equals(edorHistory.getEdorType())
						|| CedeoutStrEnums.保全_退保.getValue().equals(edorHistory.getEdorType())
						|| CedeoutStrEnums.保全_协退.getValue().equals(edorHistory.getEdorType())){
					returnReinsuTrade.setContAppFlag(CedeoutEnums.保单状态_失效.getValue());
					returnReinsuTrade.setRiskAppFlag(CedeoutEnums.保单状态_失效.getValue());
					returnReinsuTrade.setInvalidStartDate(edorHistory.getBusiOccurDate());
					if(CedeoutStrEnums.保全_犹退.getValue().equals(edorHistory.getEdorType())) {
						returnReinsuTrade.setInvalidStateReason(InvalidStateReason.犹退终止.getSuffix());
					}else if (CedeoutStrEnums.保全_退保.getValue().equals(edorHistory.getEdorType())) {
						returnReinsuTrade.setInvalidStateReason(InvalidStateReason.退保终止.getSuffix());
					}else{
						returnReinsuTrade.setInvalidStateReason(InvalidStateReason.协退终止.getSuffix());
					}
					returnReinsuTrade.setInvalidStateType(InvalidStateType.终止.getCode());
				}
				returnReinsuTrade.setBatchNo(cedeoutBatchLog.getBatchNo());
				returnReinsuTrade.setCalcType(cedeoutBatchLog.getCalcType());
				returnReinsuTrade.setCreateBy(cedeoutBatchLog.getExecutor());
				returnReinsuTrade.setCreateTime(DateUtils.getNowDate());
				returnReinsuTrade.setAdjustStatus(CedeoutEnums.否.getValue());
				returnReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
				returnReinsuTrade.setDataType(CedeoutEnums.数据类型_摊回.getValue());
				returnReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
				returnReinsuTrade.setBackTrackData(DataTrackType.常规数据.getCode());
				returnReinsuTrade.setSrcOutTradeId(cedeoutReinsuTrade.getId());
				if(cedeoutReinsuTrade.getReturnStatus() == CedeoutEnums.摊回状态_未摊回.getValue() && cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
					returnReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//释放占用的风险保额
				}
				/**计算退还佣金、摊回分保费*/
				if(CedeoutStrEnums.保全_犹退.getValue().equals(edorHistory.getEdorType())) {
					returnReinsuTrade.setReturnCommission(cedeoutReinsuTrade.getCedeoutCommission());
					returnReinsuTrade.setReturnPremium(cedeoutReinsuTrade.getCedeoutPremium());
					returnReinsuTrade.setReturnCbPremium(cedeoutReinsuTrade.getCedeoutAddPremium());
					returnReinsuTrade.setReturnTotalPremium(cedeoutReinsuTrade.getCedeoutTotalPremium());
				}else {
					returnReinsuTrade.setReturnCommission(BigDecimal.ZERO);
					returnReinsuTrade.setReturnPremium(CedeoutUtils.getReturnPremium(returnReinsuTrade.getBusiOccurDate(), cedeoutReinsuTrade));
					returnReinsuTrade.setReturnCbPremium(CedeoutUtils.getReturnCbPremium(returnReinsuTrade.getBusiOccurDate(), cedeoutReinsuTrade));
					returnReinsuTrade.setReturnTotalPremium(CedeoutUtils.getReturnTotalPremium(returnReinsuTrade));
				}
				returnReinsuTrade.setAddedTax(CedeoutUtils.getReturnAddedTax(returnReinsuTrade));
				returnReinsuTradeList.add(returnReinsuTrade);
				
        		cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
        		cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
        		cedeoutReinsuTrade.setReturnReason("保全摊回,保全Id:" + edorHistory.getId());
			}
			int updateRows = 0;
			int insertRows = 0;
			if(CollUtil.isNotEmpty(cedeoutReinsuTradeList)){
				updateRows = dwsReinsuTradeService.updateBatchDwsReinsuTrade(cedeoutReinsuTradeList);
			}
			if(CollUtil.isNotEmpty(returnReinsuTradeList)){
				insertRows = dwsReinsuTradeService.insertBatchDwsReinsuTrade(returnReinsuTradeList);
			}
			log.info("再保保全批处理执行中, 生成摊回记录, edorHistory:{}, updateRows:{}, insertRows:{}", ReinsuJsonUtil.toJsonString(edorHistory), updateRows, insertRows);
		}catch(Exception e) {
			throw e;
		}
	}
	
	/**
	 * 生成分出对象（未入库）
	 * @param cedeoutBatchLog
	 * @param edorHistory
	 * @param contLiabilityList
	 * @param cedeoutConfigMap
	 * @return
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	private R<List<DwsReinsuTradeDTO>> createCedeoutReinsuTradeList(CedeoutBatchLogDTO cedeoutBatchLog, DwsContHistoryEntity edorHistory, List<DwsContHistoryEntity> contLiabilityList, Map<String, Object> cedeoutConfigMap)throws Exception{
		try {
			List<DwsReinsuTradeDTO> insertReinsuTradeList = new ArrayList<>();
			Map<String, String> interestAmountRiskMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.保额复利险种.getValue());
			Map<String, String> unpayPremiumRiskCodeMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.未来应缴保费险种.getValue());
			Map<String, RiskLiabilityDTO> riskLiabilityHash = (Map<String, RiskLiabilityDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保责任基本配置.getValue());
			Map<String, CedeoutProgrammeDTO> programmeHash = (Map<String, CedeoutProgrammeDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案信息.getValue());
			List<CedeoutProgrammeLiabilityDTO> programmeLiabilityList = (List<CedeoutProgrammeLiabilityDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案责任.getValue());
			Map<String, List<CedeoutProgrammeRateDTO>> programmeRateHash = (Map<String, List<CedeoutProgrammeRateDTO>>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_费率信息.getValue());
			Map<String, List<CedeoutVirtualCompanyDTO>> virtualCompanyHash = (Map<String, List<CedeoutVirtualCompanyDTO>>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_再保公司.getValue());
			Map<String, CedeoutLiabilityContractRelDTO> liabilityContractHash = (Map<String, CedeoutLiabilityContractRelDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_合同信息.getValue());
			
			/**匹配再保方案责任、再保方案、虚拟合同、费率信息*/
			for(CedeoutProgrammeLiabilityDTO programmeLiability : programmeLiabilityList) {
				CedeoutProgrammeDTO programme = programmeHash.get(programmeLiability.getProgrammeCode());
				List<CedeoutProgrammeRateDTO> programmeRates = programmeRateHash.get(programmeLiability.getProgrammeCode());
				
				List<CedeoutVirtualCompanyDTO> virtualCompanys = null;
				if(programme != null) {
					virtualCompanys = virtualCompanyHash.get(programme.getVirtualCode());
				}
				if(programme == null || CollUtil.isEmpty(programmeRates) || CollUtil.isEmpty(virtualCompanys)) {
	            	log.info("再保保全批处理执行中, 未匹配到再保方案/费率/再保公司, programmeCode:{}, riskCode:{}, liabilityCode:{}", programmeLiability.getProgrammeCode(), programmeLiability.getRiskCode(), programmeLiability.getLiabilityCode());
	            	continue;
	            }
				
				/**根据险种编码、再保责任、生效日匹配对应的再保方案责任，再保数据*/
	        	for(DwsContHistoryEntity contLiability : contLiabilityList) {
					if (contLiability.getRiskCode().equals(programmeLiability.getRiskCode()) && 
						contLiability.getLiabilityCode().equals(programmeLiability.getLiabilityCode()) && 
						DateUtil.isIn(contLiability.getRiskValiDate(), programmeLiability.getStartDate(), programmeLiability.getEndDate())) {
						
						DwsReinsuTradeDTO cedeoutReinsuTrade = ReinsuObjectUtil.convertModel(contLiability, DwsReinsuTradeDTO.class);
						CedeoutUtils.copyProperties(edorHistory, cedeoutReinsuTrade, RsConstant.edor_copy_cedeout_fields);
						
						RiskLiabilityDTO riskLiability = riskLiabilityHash.get(cedeoutReinsuTrade.getRiskCode() + RsConstant.splicing + cedeoutReinsuTrade.getLiabilityCode());
	                    cedeoutReinsuTrade.setTaxRate(riskLiability == null ? BigDecimal.ZERO : riskLiability.getTaxRate());
	                    cedeoutReinsuTrade.setReservesType(riskLiability == null ? null : riskLiability.getReserveType());
	                    
	                    cedeoutReinsuTrade.setBatchNo(cedeoutBatchLog.getBatchNo());
	                    cedeoutReinsuTrade.setCedeoutCount(BigDecimal.ONE.intValue());
	                    cedeoutReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
	                    cedeoutReinsuTrade.setDataType(CedeoutEnums.数据类型_分出.getValue());
						cedeoutReinsuTrade.setBackTrackData(DataTrackType.常规数据.getCode());
	                    cedeoutReinsuTrade.setProgrammeCode(programme.getProgrammeCode());
	                    cedeoutReinsuTrade.setProgrammeName(programme.getProgrammeName());
	                    cedeoutReinsuTrade.setCompanyCode(virtualCompanys.get(0).getCompanyCode());
	                    cedeoutReinsuTrade.setCompanyName(virtualCompanys.get(0).getCompanyName());
	                    
	                    cedeoutReinsuTrade.setDataGroupNo(CedeoutUtils.getGroupNo(cedeoutReinsuTrade.getBusiType(), cedeoutReinsuTrade.getPolNo(), cedeoutReinsuTrade.getLiabilityCode()));
	                    cedeoutReinsuTrade.setGetDutyCodes(contLiability.getGetDutyCodes());
	                    cedeoutReinsuTrade.setGetDutyNames(contLiability.getGetDutyNames());
	                    cedeoutReinsuTrade.setTotalPremium(CedeoutUtils.getTotalPremium(cedeoutReinsuTrade));
	                    cedeoutReinsuTrade.setPayPeriods(CedeoutUtils.getPayPeriods(cedeoutReinsuTrade));
	                    cedeoutReinsuTrade.setUnPayPeriods(CedeoutUtils.getUnPayPeriods(cedeoutReinsuTrade));
	                    cedeoutReinsuTrade.setInPayPeriods(cedeoutReinsuTrade.getPayPeriods() - cedeoutReinsuTrade.getUnPayPeriods());
	                    cedeoutReinsuTrade.setUnPayPremium(CedeoutUtils.getUnPayPremium(cedeoutReinsuTrade));
	                    cedeoutReinsuTrade.setAvailableAmount(cedeoutReinsuTrade.getAmount());
						cedeoutReinsuTrade.setSumPayMoney(cedeoutReinsuTrade.getTotalPremium().multiply(BigDecimal.valueOf(cedeoutReinsuTrade.getInPayPeriods())).setScale(2, RoundingMode.HALF_UP));

						String interestRateValue = interestAmountRiskMap.get(cedeoutReinsuTrade.getRiskCode());
	                    if(cedeoutReinsuTrade.getContYear() > 1 && StringUtils.isNotBlank(interestRateValue)){//增额险种进行复利计算
							cedeoutReinsuTrade.setAvailableAmount(CedeoutUtils.getAvailableAmount(interestRateValue, cedeoutReinsuTrade));
	                    }
                    	try {
                    		if(unpayPremiumRiskCodeMap.containsKey(cedeoutReinsuTrade.getRiskCode())) {//计算未来应交保费特殊处理
                    			DwsReinsuTradeDTO mainPolCedeoutTrade = null;
	                    		List<DwsContHistoryEntity> mailContHistoryList = contLiabilityList.stream().filter(l -> l.getPolNo().equals(cedeoutReinsuTrade.getMainPolNo())).collect(Collectors.toList());
	                    		if(CollUtil.isNotEmpty(mailContHistoryList)) {
	                    			mainPolCedeoutTrade = ReinsuObjectUtil.convertModel(mailContHistoryList.get(0), DwsReinsuTradeDTO.class);
	                    		}else {//保全镜保单信息像表查一条数据
	                    			DwsReinsuTradeQuery mainPolReinsuTradeQuery = new DwsReinsuTradeQuery();
	                    			mainPolReinsuTradeQuery.setPolNo(cedeoutReinsuTrade.getMainPolNo());
	                    			mainPolReinsuTradeQuery.setBusiType(cedeoutReinsuTrade.getBusiType());
	                    			mainPolReinsuTradeQuery.setContYear(cedeoutReinsuTrade.getContYear());
	                    			mainPolReinsuTradeQuery.getParams().put("uniqueKey", contLiability.getUniqueKey());
	                    			mainPolCedeoutTrade = dwsReinsuTradeService.selectOneVirtualReinsuTrade(mainPolReinsuTradeQuery);
	                    		}
	                    		if(mainPolCedeoutTrade == null) {
	                    			log.info("再保保全批处理计算附加险未来应交保费未查询到主险信息, historyId:{}, riskCode:{}, polNo:{}", edorHistory.getId(), cedeoutReinsuTrade.getRiskCode(), cedeoutReinsuTrade.getPolNo());
	                    		}else {
	                    			mainPolCedeoutTrade.setTotalPremium(CedeoutUtils.getTotalPremium(mainPolCedeoutTrade));
	                    			mainPolCedeoutTrade.setPayPeriods(CedeoutUtils.getPayPeriods(mainPolCedeoutTrade));
	                    			mainPolCedeoutTrade.setUnPayPeriods(CedeoutUtils.getUnPayPeriods(mainPolCedeoutTrade));
	                    			mainPolCedeoutTrade.setInPayPeriods(mainPolCedeoutTrade.getPayPeriods() - mainPolCedeoutTrade.getUnPayPeriods());
	                    			mainPolCedeoutTrade.setUnPayPremium(CedeoutUtils.getUnPayPremium(mainPolCedeoutTrade));
	                    			cedeoutReinsuTrade.setUnPayPremium(cedeoutReinsuTrade.getUnPayPremium().add(mainPolCedeoutTrade.getUnPayPremium()));
	                    		}
                    		}
                    	}catch(Exception e) {
                    		log.error("再保保全批处理计算附加险未来应交保费出错, historyId:{}, riskCode:{}, polNo:{}, 错误原因:", edorHistory.getId(), cedeoutReinsuTrade.getRiskCode(), cedeoutReinsuTrade.getPolNo(), e);
                    	}
						cedeoutReinsuTrade.setRsPayIntv(programme.getPayIntv());
	                    cedeoutReinsuTrade.setCalcType(cedeoutBatchLog.getCalcType());
	                    cedeoutReinsuTrade.setCedeoutMode(programme.getCedeoutMode());
	                    cedeoutReinsuTrade.setCedeoutWay(programme.getCedeoutWay());
	                    cedeoutReinsuTrade.setCedeoutType(programme.getCedeoutType());
	                	cedeoutReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_未计算.getValue());
	                	cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_未摊回.getValue());
	                	cedeoutReinsuTrade.setAcceptCopies(virtualCompanys.get(0).getCedeoutScale());
	                	if(CedeoutEnums.溢额类型_自留额.getValue() == programme.getFirstExcessType()) {
	                		cedeoutReinsuTrade.setProgrammeSelfAmount(programme.getFirstExcessValue());
	                	}else if(CedeoutEnums.溢额类型_自留额.getValue() == programme.getSecondExcessType()){
	                		cedeoutReinsuTrade.setProgrammeSelfAmount(programme.getSecondExcessValue());
	                	}else {
	                		cedeoutReinsuTrade.setProgrammeSelfAmount(cedeoutReinsuTrade.getAmount());
	                	}
	                	cedeoutReinsuTrade.setProgrammeSelfScale(programme.getSelfScale());
	                    cedeoutReinsuTrade.setAddupRiskCode(programme.getAddupRiskCode());
	                    cedeoutReinsuTrade.setAddupRiskName(programme.getAddupRiskName());
	                    cedeoutReinsuTrade.setAddupAmountType(programme.getAddupAmountType());
	                    CedeoutProgrammeRateDTO programmeRate = programmeRates.stream().filter(rate -> rate.getCompanyCode().equals(cedeoutReinsuTrade.getCompanyCode())).collect(Collectors.toList()).get(0);
	                    cedeoutReinsuTrade.setRateCode(programmeRate.getCedeoutRateCode());
	                    cedeoutReinsuTrade.setComRateCode(programmeRate.getCommissionRateCode());
	                    cedeoutReinsuTrade.setDisRateCode(programmeRate.getDisRateCode());
	                    cedeoutReinsuTrade.setCreateTime(DateUtils.getNowDate());
	                    cedeoutReinsuTrade.setCreateBy(cedeoutBatchLog.getExecutor());

	                    String liabilityContractKey = CedeoutUtils.getLiabilityContractKey(cedeoutReinsuTrade);
	                    if(liabilityContractHash.containsKey(liabilityContractKey)){
	                    	CedeoutLiabilityContractRelDTO liabilityContract = liabilityContractHash.get(liabilityContractKey);
	                    	cedeoutReinsuTrade.setContractCode(liabilityContract.getContractCode());
	                    	cedeoutReinsuTrade.setContractName(liabilityContract.getContractName());
	                    	cedeoutReinsuTrade.setMainContractCode(liabilityContract.getMainContractCode());
	                    	cedeoutReinsuTrade.setMainContractName(liabilityContract.getMainContractName());
	                    }

	                    insertReinsuTradeList.add(cedeoutReinsuTrade);
	                    
	                    /**根据虚拟合同的再保公司数进行分出保单复制*/
	                    for(int compnayIndex=1; compnayIndex<virtualCompanys.size(); compnayIndex++){
	                        DwsReinsuTradeDTO copycedeoutReinsuTrade = new DwsReinsuTradeDTO();
	                        BeanUtils.copyProperties(cedeoutReinsuTrade, copycedeoutReinsuTrade);
	                        CedeoutVirtualCompanyDTO virtualCompany = virtualCompanys.get(compnayIndex);
	                        copycedeoutReinsuTrade.setDataCopy(CedeoutEnums.数据_复制.getValue());
	                        copycedeoutReinsuTrade.setCompanyCode(virtualCompany.getCompanyCode());
	                    	copycedeoutReinsuTrade.setCompanyName(virtualCompany.getCompanyName());
	                    	copycedeoutReinsuTrade.setAcceptCopies(virtualCompany.getCedeoutScale());
	                    	CedeoutProgrammeRateDTO copyProgrammeRate = programmeRates.stream().filter(rate -> rate.getCompanyCode().equals(copycedeoutReinsuTrade.getCompanyCode())).collect(Collectors.toList()).get(0);
	                    	copycedeoutReinsuTrade.setRateCode(copyProgrammeRate.getCedeoutRateCode());
	                    	copycedeoutReinsuTrade.setComRateCode(copyProgrammeRate.getCommissionRateCode());
	                    	copycedeoutReinsuTrade.setDisRateCode(copyProgrammeRate.getDisRateCode());

	                    	liabilityContractKey = CedeoutUtils.getLiabilityContractKey(copycedeoutReinsuTrade);
	                        if(liabilityContractHash.containsKey(liabilityContractKey)){
	                        	CedeoutLiabilityContractRelDTO liabilityContract = liabilityContractHash.get(liabilityContractKey);
	                        	copycedeoutReinsuTrade.setContractCode(liabilityContract.getContractCode());
	                        	copycedeoutReinsuTrade.setContractName(liabilityContract.getContractName());
	                        	copycedeoutReinsuTrade.setMainContractCode(liabilityContract.getMainContractCode());
	                        	copycedeoutReinsuTrade.setMainContractName(liabilityContract.getMainContractName());
	                        }
	                    	insertReinsuTradeList.add(copycedeoutReinsuTrade);
	                    }
	                    log.info("再保保全批处理执行中, 合并复制分出记录完毕, batchNo:{}, contNo:{}, programmeCode:{}", cedeoutBatchLog.getBatchNo(), cedeoutReinsuTrade.getContNo(), programme.getProgrammeCode());
					}
	        	}
	        }
			return CollUtil.isEmpty(insertReinsuTradeList) ? R.fail("未生成分出数据") : R.ok(insertReinsuTradeList);
		}catch(Exception e) {
			throw e;
		}
	}

}
