package com.reinsurance.track;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.common.collect.ImmutableMap;
import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.dto.CedeoutLiabilityContractRelDTO;
import com.reinsurance.dto.CedeoutProgrammeDTO;
import com.reinsurance.dto.CedeoutProgrammeLiabilityDTO;
import com.reinsurance.dto.CedeoutProgrammeRateDTO;
import com.reinsurance.dto.CedeoutRateDataDTO;
import com.reinsurance.dto.CedeoutVirtualCompanyDTO;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.ReservesFactorDTO;
import com.reinsurance.dto.RiskLiabilityDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.enums.BasicDataEnums.FormulaType;
import com.reinsurance.query.DwsReinsuTradeQuery;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.service.ITrackBaseConfigService;
import com.reinsurance.utils.CedeoutUtils;
import com.reinsurance.utils.ReinsuObjectUtil;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public abstract class ContTrackAdapter {
	
	@Autowired
	private IDwsReinsuTradeService dwsReinsuTradeService;
	
	@Autowired
	private ITrackBaseConfigService trackBaseConfigService;
	
	/**
	 * 获取业务类型
	 * @return
	 */
	public Integer getBusiType() {
		return BigDecimal.ONE.negate().intValue();
	}
	
	/**
	 * 快照数据处理器
	 * @param batchNo	批次号
	 * @param cedeoutConfigMap	分出配置信息
	 * @param contHistory	保单快照信息
	 * @param edorContReLiabilitys	保全(需要分出)生效后的最新保单再保责任信息
	 * @return	插入到t_dws_reinsu_trade表中的计算成功/失败的行数
	 * @throws Exception
	 */
	public abstract R<Map<String, Integer>> processor(String batchNo, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory, List<DwsContHistoryEntity> edorContReLiabilitys)throws Exception;
	
	/**
	 * 分出逻辑
	 * @param batchNo	批次号
	 * @param cedeoutConfigMap	分出的所有配置信息
	 * @param contHistory		保单快照数据
	 */
	@SuppressWarnings({"unchecked" })
	protected R<Map<String, Integer>> cedeoutProcessor(String batchNo, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory)throws Exception {
		int passCount = 0;
		int failCount = 0;
		try {
			if(CedeoutEnums.业务类型_保全.getValue() == contHistory.getBusiType()) {
				Map<String, CedeoutProgrammeDTO> programmeMap = (Map<String, CedeoutProgrammeDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案信息.getValue());
				List<CedeoutProgrammeLiabilityDTO> liabilityList = (List<CedeoutProgrammeLiabilityDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案责任.getValue());
				for(CedeoutProgrammeLiabilityDTO liability : liabilityList) {
					CedeoutProgrammeDTO programme = programmeMap.get(liability.getProgrammeCode());
					if (this.isCedeout(contHistory, programme, liability)) {//匹配上一个方案
						List<DwsReinsuTradeDTO> insertReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
						this.setReinsuTradeFieldsByEdor(batchNo, liability.getProgrammeCode(), cedeoutConfigMap, contHistory, insertReinsuTradeList);
						if(CollUtil.isEmpty(insertReinsuTradeList)) {
							log.info("再保回溯方案分出逻辑失败(匹配到方案未产生分出), busiType:{}, programmeCode:{}, id:{}", contHistory.getBusiType(), liability.getProgrammeCode(), contHistory.getIds());
							continue;
						}
						int insertRows = dwsReinsuTradeService.insertBatchDwsReinsuTradeByPool(insertReinsuTradeList);
						if(insertRows > 0) {
							passCount += Math.toIntExact(insertReinsuTradeList.stream().filter(t -> CedeoutEnums.计算状态_失败.getValue() != t.getCalcStatus()).count());
							failCount += Math.toIntExact(insertReinsuTradeList.stream().filter(t -> CedeoutEnums.计算状态_失败.getValue() == t.getCalcStatus()).count());
						}
						log.info("再保回溯方案分出逻辑一笔完成, insertRows:{}, busiType:{}, programmeCode:{}, id:{}", insertRows, contHistory.getBusiType(), liability.getProgrammeCode(), contHistory.getIds());
					}
				}
				if(passCount == 0 && failCount == 0) {
					return R.fail(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount), "匹配到方案未产生分出");
				}
			} else if(CedeoutEnums.业务类型_新单.getValue() == contHistory.getBusiType() || CedeoutEnums.业务类型_续期.getValue() == contHistory.getBusiType()){//新单/续期
				List<DwsReinsuTradeDTO> insertReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
				this.setReinsuTradeFieldsByCont(batchNo, cedeoutConfigMap, contHistory, insertReinsuTradeList);
				if(CollUtil.isEmpty(insertReinsuTradeList)) {
					log.info("再保回溯方案分出逻辑失败(匹配到方案未产生分出), busiType:{}, programmeCode:{}, id:{}", contHistory.getBusiType(), contHistory.getProgrammeCode(), contHistory.getId());
					return R.fail(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount), "匹配到方案未产生分出");
				}
				int insertRows = dwsReinsuTradeService.insertBatchDwsReinsuTradeByPool(insertReinsuTradeList);
				if(insertRows > 0) {
					passCount += Math.toIntExact(insertReinsuTradeList.stream().filter(t -> CedeoutEnums.计算状态_失败.getValue() != t.getCalcStatus()).count());
					failCount += Math.toIntExact(insertReinsuTradeList.stream().filter(t -> CedeoutEnums.计算状态_失败.getValue() == t.getCalcStatus()).count());
				}
				log.info("再保回溯方案分出逻辑一笔完成, insertRows:{}, busiType:{}, programmeCode:{}, id:{}", insertRows, contHistory.getBusiType(), contHistory.getProgrammeCode(), contHistory.getId());
			}
			return R.ok(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount));
		}catch(Exception e) {
			throw e;
		}
	}
	
	/**
     * 查询分出记录
     * @param returnStatus 	包含的摊回状态
     * @param contHistory 保单轨迹信息
     * @return 分出记录
     */
	protected List<DwsReinsuTradeDTO> getLastCedeoutTradeByParams(List<Integer> returnStatus, DwsContHistoryEntity contHistory) {
        DwsReinsuTradeQuery dwsReinsuTradeQuery = new DwsReinsuTradeQuery();
        dwsReinsuTradeQuery.setContNo(contHistory.getContNo());
        dwsReinsuTradeQuery.setLiabilityCode(contHistory.getLiabilityCode());
        dwsReinsuTradeQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        dwsReinsuTradeQuery.setDataType(CedeoutEnums.数据类型_分出.getValue());
        dwsReinsuTradeQuery.setRsPayIntv(CedeoutEnums.缴费频率_年交.getValue());
        dwsReinsuTradeQuery.setBackTrackData(DataTrackType.回溯数据.getCode());
        dwsReinsuTradeQuery.getParams().put("returnStatus", returnStatus);
        if(contHistory.getBusiType() != CedeoutEnums.业务类型_理赔.getValue()) {
        	dwsReinsuTradeQuery.setBusiOccurDate(contHistory.getBusiOccurDate());
        }
        if (StrUtil.isNotBlank(contHistory.getPolNo()) && !RsConstant.ALL_POLNO.equals(contHistory.getPolNo())) {//险种号
        	dwsReinsuTradeQuery.setPolNo(contHistory.getPolNo());
        }
        if (StrUtil.isNotBlank(contHistory.getInsuredNo()) && !RsConstant.ALL_POLNO.equals(contHistory.getInsuredNo())) {//被保险人号
        	dwsReinsuTradeQuery.setInsuredNo(contHistory.getInsuredNo());
        }
        dwsReinsuTradeQuery.getParams().put("calcStatus", Arrays.asList(CedeoutEnums.计算状态_成功.getValue(), CedeoutEnums.计算状态_忽略.getValue()));
        return dwsReinsuTradeService.selectWaitReturnOnCedeoutReinsuTrade(dwsReinsuTradeQuery);
    }
	
	/**
	 * 判断该保单的再保责任是否以对应方案进行分出
	 * @param contHistory
	 * @param programme	再保方案
	 * @param liability	方案责任
	 * @return
	 */
	private boolean isCedeout(DwsContHistoryEntity contHistory, CedeoutProgrammeDTO programme, CedeoutProgrammeLiabilityDTO liability) {
		return (contHistory.getRiskCode().equals(liability.getRiskCode())
				&& contHistory.getLiabilityCode().equals(liability.getLiabilityCode())
				&& DateUtil.isIn(contHistory.getRiskValiDate(), liability.getStartDate(), liability.getEndDate())
				&& DateUtil.isIn(contHistory.getBusiOccurDate(), programme.getStartBusiOccurDate(), programme.getEndBusiOccurDate()));
	}
	
	
	/**
	 * 根据再保方案保单责任对象(适用于新单/续期)
	 * @param batchNo
	 * @param cedeoutConfigMap
	 * @param contHistory
	 * @param insertReinsuTradeList
	 */
	@SuppressWarnings("unchecked")
	private void setReinsuTradeFieldsByCont(String batchNo, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory, List<DwsReinsuTradeDTO> insertReinsuTradeList) {
		Map<String, String> interestAmountRiskMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.保额复利险种.getValue());
		Map<String, String> unpayPremiumRiskCodeMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.未来应缴保费险种.getValue());
		Map<String, RiskLiabilityDTO> riskLiabilityMap = (Map<String, RiskLiabilityDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保责任基本配置.getValue());
		Map<String, CedeoutProgrammeDTO> programmeMap = (Map<String, CedeoutProgrammeDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案信息.getValue());
		Map<String, List<CedeoutProgrammeRateDTO>> programmeRateMap = (Map<String, List<CedeoutProgrammeRateDTO>>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_费率信息.getValue());
		Map<String, List<CedeoutVirtualCompanyDTO>> virtualCompanyMap = (Map<String, List<CedeoutVirtualCompanyDTO>>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_再保公司.getValue());
		Map<String, CedeoutLiabilityContractRelDTO> liabilityContractMap = (Map<String, CedeoutLiabilityContractRelDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_合同信息.getValue());
		
		CedeoutProgrammeDTO programme = programmeMap.get(contHistory.getProgrammeCode());
		List<CedeoutVirtualCompanyDTO> virtualCompanys = virtualCompanyMap.get(programme.getVirtualCode());
		List<CedeoutProgrammeRateDTO> programmeRates = programmeRateMap.get(contHistory.getProgrammeCode());
		RiskLiabilityDTO riskLiability = riskLiabilityMap.get(contHistory.getRiskCode() + RsConstant.splicing + contHistory.getLiabilityCode());
		
		DwsReinsuTradeDTO cedeoutReinsuTrade = ReinsuObjectUtil.convertModel(contHistory, DwsReinsuTradeDTO.class);
		cedeoutReinsuTrade.setTaxRate(riskLiability == null ? BigDecimal.ZERO : riskLiability.getTaxRate());
        cedeoutReinsuTrade.setReservesType(riskLiability == null ? null : riskLiability.getReserveType());
        
        cedeoutReinsuTrade.setBatchNo(batchNo);
        cedeoutReinsuTrade.setGetDate(DateUtils.getNowDate());
        cedeoutReinsuTrade.setGetTime(DateUtils.getTime().substring(11));
        cedeoutReinsuTrade.setAccountDate(cedeoutReinsuTrade.getGetDate());
        cedeoutReinsuTrade.setAccountPeriod(Integer.valueOf(DateUtils.dateTime().substring(0, 6)));
        cedeoutReinsuTrade.setDataType(CedeoutEnums.数据类型_分出.getValue());
        cedeoutReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
        cedeoutReinsuTrade.setBackTrackData(DataTrackType.回溯数据.getCode());
        cedeoutReinsuTrade.setCedeoutCount(BigDecimal.ONE.intValue());
        cedeoutReinsuTrade.setProgrammeCode(programme.getProgrammeCode());
        cedeoutReinsuTrade.setProgrammeName(programme.getProgrammeName());
        cedeoutReinsuTrade.setCompanyCode(virtualCompanys.get(0).getCompanyCode());
        cedeoutReinsuTrade.setCompanyName(virtualCompanys.get(0).getCompanyName());
        cedeoutReinsuTrade.setDataGroupNo(CedeoutUtils.getGroupNo(cedeoutReinsuTrade.getBusiType(), cedeoutReinsuTrade.getPolNo(), cedeoutReinsuTrade.getLiabilityCode()));
        cedeoutReinsuTrade.setTotalPremium(CedeoutUtils.getTotalPremium(cedeoutReinsuTrade));
        cedeoutReinsuTrade.setPayPeriods(CedeoutUtils.getPayPeriods(cedeoutReinsuTrade));
        cedeoutReinsuTrade.setUnPayPeriods(CedeoutUtils.getUnPayPeriods(cedeoutReinsuTrade));
        cedeoutReinsuTrade.setInPayPeriods(cedeoutReinsuTrade.getPayPeriods() - cedeoutReinsuTrade.getUnPayPeriods());
        cedeoutReinsuTrade.setUnPayPremium(CedeoutUtils.getUnPayPremium(cedeoutReinsuTrade));
        if(cedeoutReinsuTrade.getBusiType() == CedeoutEnums.业务类型_续期.getValue()){//增额险种进行复利计算
        	String interestRateValue = interestAmountRiskMap.get(cedeoutReinsuTrade.getRiskCode());
        	if(StringUtils.isNotBlank(interestRateValue)){
        		cedeoutReinsuTrade.setAvailableAmount(CedeoutUtils.getAvailableAmount(interestRateValue, cedeoutReinsuTrade));
        	}
        }
        cedeoutReinsuTrade.setSumPayMoney(cedeoutReinsuTrade.getTotalPremium().multiply(BigDecimal.valueOf(cedeoutReinsuTrade.getInPayPeriods())).setScale(2, RoundingMode.HALF_UP));
        try {
    		if(unpayPremiumRiskCodeMap.containsKey(cedeoutReinsuTrade.getRiskCode())) {//计算未来应交保费特殊处理
    			DwsReinsuTradeQuery mainPolReinsuTradeQuery = new DwsReinsuTradeQuery();
    			mainPolReinsuTradeQuery.setPolNo(cedeoutReinsuTrade.getMainPolNo());
    			mainPolReinsuTradeQuery.setBusiType(cedeoutReinsuTrade.getBusiType());
    			mainPolReinsuTradeQuery.setContYear(cedeoutReinsuTrade.getContYear());
    			mainPolReinsuTradeQuery.setContMonth(cedeoutReinsuTrade.getContMonth());
    			mainPolReinsuTradeQuery.setBackTrackData(DataTrackType.回溯数据.getCode());
    			DwsReinsuTradeDTO mainPolCedeoutTrade = dwsReinsuTradeService.selectOneVirtualReinsuTrade(mainPolReinsuTradeQuery);
        		if(mainPolCedeoutTrade == null) {
        			log.info("再保回溯批处理计算附加险未来应交保费未查询到主险信息, historyId:{}, riskCode:{}, polNo:{}", contHistory.getId(), contHistory.getRiskCode(), contHistory.getPolNo());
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
    		log.error("再保回溯批处理计算附加险未来应交保费出错, historyId:{}, riskCode:{}, polNo:{}, 错误原因:", contHistory.getId(), contHistory.getRiskCode(), contHistory.getPolNo(), e);
    	}
        cedeoutReinsuTrade.setRsPayIntv(programme.getPayIntv());
        cedeoutReinsuTrade.setCedeoutWay(programme.getCedeoutWay());
        cedeoutReinsuTrade.setCedeoutMode(programme.getCedeoutMode());
        cedeoutReinsuTrade.setCedeoutType(programme.getCedeoutType());
        cedeoutReinsuTrade.setCalcType(CedeoutEnums.执行方式_自动.getValue());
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

        String liabilityContractKey = CedeoutUtils.getLiabilityContractKey(cedeoutReinsuTrade);
        if(liabilityContractMap.containsKey(liabilityContractKey)){
        	CedeoutLiabilityContractRelDTO liabilityContract = liabilityContractMap.get(liabilityContractKey);
        	cedeoutReinsuTrade.setContractCode(liabilityContract.getContractCode());
        	cedeoutReinsuTrade.setContractName(liabilityContract.getContractName());
        	cedeoutReinsuTrade.setMainContractCode(liabilityContract.getMainContractCode());
        	cedeoutReinsuTrade.setMainContractName(liabilityContract.getMainContractName());
        }
        insertReinsuTradeList.add(cedeoutReinsuTrade);
        this.calcReinsuTradeFields(cedeoutConfigMap, insertReinsuTradeList);
        
        if(virtualCompanys.size()>1) {//根据虚拟合同的再保公司数进行分出保单复制
        	List<DwsReinsuTradeDTO> copyCedeoutReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
        	for(int compnayIndex=1; compnayIndex<virtualCompanys.size(); compnayIndex++){
                DwsReinsuTradeDTO copyCedeoutReinsuTrade = new DwsReinsuTradeDTO();
                BeanUtils.copyProperties(cedeoutReinsuTrade, copyCedeoutReinsuTrade, RsConstant.src_cedeout_copy_ignore_fields);
                CedeoutVirtualCompanyDTO virtualCompany = virtualCompanys.get(compnayIndex);
                copyCedeoutReinsuTrade.setDataCopy(CedeoutEnums.数据_复制.getValue());
                copyCedeoutReinsuTrade.setCompanyCode(virtualCompany.getCompanyCode());
                copyCedeoutReinsuTrade.setCompanyName(virtualCompany.getCompanyName());
                copyCedeoutReinsuTrade.setAcceptCopies(virtualCompany.getCedeoutScale());
            	CedeoutProgrammeRateDTO copyProgrammeRate = programmeRates.stream().filter(rate -> rate.getCompanyCode().equals(copyCedeoutReinsuTrade.getCompanyCode())).collect(Collectors.toList()).get(0);
            	copyCedeoutReinsuTrade.setDisRateCode(copyProgrammeRate.getDisRateCode());
            	copyCedeoutReinsuTrade.setRateCode(copyProgrammeRate.getCedeoutRateCode());
            	copyCedeoutReinsuTrade.setComRateCode(copyProgrammeRate.getCommissionRateCode());

            	liabilityContractKey = CedeoutUtils.getLiabilityContractKey(copyCedeoutReinsuTrade);
                if(liabilityContractMap.containsKey(liabilityContractKey)){
                	CedeoutLiabilityContractRelDTO liabilityContract = liabilityContractMap.get(liabilityContractKey);
                	copyCedeoutReinsuTrade.setContractCode(liabilityContract.getContractCode());
                	copyCedeoutReinsuTrade.setContractName(liabilityContract.getContractName());
                	copyCedeoutReinsuTrade.setMainContractCode(liabilityContract.getMainContractCode());
                	copyCedeoutReinsuTrade.setMainContractName(liabilityContract.getMainContractName());
                }
                copyCedeoutReinsuTradeList.add(copyCedeoutReinsuTrade);
            }
        	this.calcReinsuTradeFields(cedeoutConfigMap, copyCedeoutReinsuTradeList);
        	insertReinsuTradeList.addAll(copyCedeoutReinsuTradeList);
        }
        
	}
	
	/**
	 * 根据快照信息分出对象赋值(适用于保全)
	 * @param batchNo	批次号
	 * @param programmeCode	方案编码
	 * @param cedeoutConfigMap	分出的所有配置信息
	 * @param contHistory	保单快照信息
	 * @param insertReinsuTradeList	分出集合
	 */
	@SuppressWarnings("unchecked")
	private void setReinsuTradeFieldsByEdor(String batchNo, String programmeCode, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory, List<DwsReinsuTradeDTO> insertReinsuTradeList) {
		Map<String, String> interestAmountRiskMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.保额复利险种.getValue());
		Map<String, String> unpayPremiumRiskCodeMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.未来应缴保费险种.getValue());
		Map<String, RiskLiabilityDTO> riskLiabilityMap = (Map<String, RiskLiabilityDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保责任基本配置.getValue());
		Map<String, CedeoutProgrammeDTO> programmeMap = (Map<String, CedeoutProgrammeDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案信息.getValue());
		Map<String, List<CedeoutProgrammeRateDTO>> programmeRateMap = (Map<String, List<CedeoutProgrammeRateDTO>>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_费率信息.getValue());
		Map<String, List<CedeoutVirtualCompanyDTO>> virtualCompanyMap = (Map<String, List<CedeoutVirtualCompanyDTO>>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_再保公司.getValue());
		Map<String, CedeoutLiabilityContractRelDTO> liabilityContractMap = (Map<String, CedeoutLiabilityContractRelDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_合同信息.getValue());
		
		List<CedeoutVirtualCompanyDTO> virtualCompanys = null;
		CedeoutProgrammeDTO programme = programmeMap.get(programmeCode);
		if(programme != null) {
			virtualCompanys = virtualCompanyMap.get(programme.getVirtualCode());
		}
		List<CedeoutProgrammeRateDTO> programmeRates = programmeRateMap.get(programmeCode);
		if(programme == null || CollUtil.isEmpty(programmeRates) || CollUtil.isEmpty(virtualCompanys)) {
        	log.info("再保回溯方案分出逻辑失败(未匹配到再保方案/费率/再保公司), id:{}, programmeCode:{}, riskCode:{}, liabilityCode:{}", contHistory.getId(), programmeCode, contHistory.getRiskCode(), contHistory.getLiabilityCode());
        	return;
        }
		DwsReinsuTradeDTO cedeoutReinsuTrade = ReinsuObjectUtil.convertModel(contHistory, DwsReinsuTradeDTO.class);
		
		RiskLiabilityDTO riskLiability = riskLiabilityMap.get(cedeoutReinsuTrade.getRiskCode() + RsConstant.splicing + cedeoutReinsuTrade.getLiabilityCode());
		
		cedeoutReinsuTrade.setTaxRate(riskLiability == null ? BigDecimal.ZERO : riskLiability.getTaxRate());
        cedeoutReinsuTrade.setReservesType(riskLiability == null ? null : riskLiability.getReserveType());
        
        cedeoutReinsuTrade.setBatchNo(batchNo);
        cedeoutReinsuTrade.setContMonth(BigDecimal.ZERO.intValue());
        cedeoutReinsuTrade.setCedeoutCount(BigDecimal.ONE.intValue());
        cedeoutReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
        cedeoutReinsuTrade.setDataType(CedeoutEnums.数据类型_分出.getValue());
        cedeoutReinsuTrade.setBackTrackData(DataTrackType.回溯数据.getCode());
        cedeoutReinsuTrade.setProgrammeCode(programme.getProgrammeCode());
        cedeoutReinsuTrade.setProgrammeName(programme.getProgrammeName());
        cedeoutReinsuTrade.setCompanyCode(virtualCompanys.get(0).getCompanyCode());
        cedeoutReinsuTrade.setCompanyName(virtualCompanys.get(0).getCompanyName());
        
        cedeoutReinsuTrade.setTotalPremium(CedeoutUtils.getTotalPremium(cedeoutReinsuTrade));
        cedeoutReinsuTrade.setPayPeriods(CedeoutUtils.getPayPeriods(cedeoutReinsuTrade));
        cedeoutReinsuTrade.setUnPayPeriods(CedeoutUtils.getUnPayPeriods(cedeoutReinsuTrade));
        cedeoutReinsuTrade.setInPayPeriods(cedeoutReinsuTrade.getPayPeriods() - cedeoutReinsuTrade.getUnPayPeriods());
        cedeoutReinsuTrade.setUnPayPremium(CedeoutUtils.getUnPayPremium(cedeoutReinsuTrade));
        cedeoutReinsuTrade.setAvailableAmount(cedeoutReinsuTrade.getAmount());
		cedeoutReinsuTrade.setSumPayMoney(cedeoutReinsuTrade.getTotalPremium().multiply(BigDecimal.valueOf(cedeoutReinsuTrade.getInPayPeriods())).setScale(2, RoundingMode.HALF_UP));
		cedeoutReinsuTrade.setDataGroupNo(CedeoutUtils.getGroupNo(cedeoutReinsuTrade.getBusiType(), cedeoutReinsuTrade.getPolNo(), cedeoutReinsuTrade.getLiabilityCode()));
		
		String interestRateValue = interestAmountRiskMap.get(cedeoutReinsuTrade.getRiskCode());
        if(cedeoutReinsuTrade.getContYear() > 1 && StringUtils.isNotBlank(interestRateValue)){//增额险种进行复利计算
			cedeoutReinsuTrade.setAvailableAmount(CedeoutUtils.getAvailableAmount(interestRateValue, cedeoutReinsuTrade));
        }
        try {
    		if(unpayPremiumRiskCodeMap.containsKey(cedeoutReinsuTrade.getRiskCode())) {//计算未来应交保费特殊处理
    			DwsReinsuTradeQuery mainPolReinsuTradeQuery = new DwsReinsuTradeQuery();
    			mainPolReinsuTradeQuery.setPolNo(cedeoutReinsuTrade.getMainPolNo());
    			mainPolReinsuTradeQuery.setBusiType(cedeoutReinsuTrade.getBusiType());
    			mainPolReinsuTradeQuery.setContYear(cedeoutReinsuTrade.getContYear());
    			mainPolReinsuTradeQuery.getParams().put("uniqueKey", contHistory.getUniqueKey());
    			DwsReinsuTradeDTO mainPolCedeoutTrade = dwsReinsuTradeService.selectOneVirtualReinsuTrade(mainPolReinsuTradeQuery);
        		if(mainPolCedeoutTrade == null) {
        			log.info("再保回溯批处理计算附加险未来应交保费未查询到主险信息, historyId:{}, riskCode:{}, polNo:{},", contHistory.getIds(), cedeoutReinsuTrade.getRiskCode(), cedeoutReinsuTrade.getPolNo());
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
    		log.error("再保回溯批处理计算附加险未来应交保费出错, historyId:{}, riskCode:{}, polNo:{}, 错误原因:", contHistory.getIds(), cedeoutReinsuTrade.getRiskCode(), cedeoutReinsuTrade.getPolNo(), e);
    	}
		cedeoutReinsuTrade.setRsPayIntv(programme.getPayIntv());
        cedeoutReinsuTrade.setCedeoutWay(programme.getCedeoutWay());
        cedeoutReinsuTrade.setCedeoutType(programme.getCedeoutType());
        cedeoutReinsuTrade.setCedeoutMode(programme.getCedeoutMode());
        cedeoutReinsuTrade.setProgrammeSelfScale(programme.getSelfScale());
        cedeoutReinsuTrade.setAddupRiskCode(programme.getAddupRiskCode());
        cedeoutReinsuTrade.setAddupRiskName(programme.getAddupRiskName());
        cedeoutReinsuTrade.setAddupAmountType(programme.getAddupAmountType());
        cedeoutReinsuTrade.setCalcType(CedeoutEnums.执行方式_自动.getValue());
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
        CedeoutProgrammeRateDTO programmeRate = programmeRates.stream().filter(rate -> rate.getCompanyCode().equals(cedeoutReinsuTrade.getCompanyCode())).collect(Collectors.toList()).get(0);
        cedeoutReinsuTrade.setDisRateCode(programmeRate.getDisRateCode());
        cedeoutReinsuTrade.setRateCode(programmeRate.getCedeoutRateCode());
        cedeoutReinsuTrade.setComRateCode(programmeRate.getCommissionRateCode());

        String liabilityContractKey = CedeoutUtils.getLiabilityContractKey(cedeoutReinsuTrade);
        if(liabilityContractMap.containsKey(liabilityContractKey)){
        	CedeoutLiabilityContractRelDTO liabilityContract = liabilityContractMap.get(liabilityContractKey);
        	cedeoutReinsuTrade.setContractCode(liabilityContract.getContractCode());
        	cedeoutReinsuTrade.setContractName(liabilityContract.getContractName());
        	cedeoutReinsuTrade.setMainContractCode(liabilityContract.getMainContractCode());
        	cedeoutReinsuTrade.setMainContractName(liabilityContract.getMainContractName());
        }
        insertReinsuTradeList.add(cedeoutReinsuTrade);
        this.calcReinsuTradeFields(cedeoutConfigMap, insertReinsuTradeList);
        
        if(virtualCompanys.size() > 1) {//根据虚拟合同的再保公司数进行分出保单复制
        	List<DwsReinsuTradeDTO> copyCedeoutReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
        	for(int compnayIndex=1; compnayIndex<virtualCompanys.size(); compnayIndex++){
                DwsReinsuTradeDTO copyCedeoutReinsuTrade = new DwsReinsuTradeDTO();
                BeanUtils.copyProperties(cedeoutReinsuTrade, copyCedeoutReinsuTrade, RsConstant.src_cedeout_copy_ignore_fields);
                CedeoutVirtualCompanyDTO virtualCompany = virtualCompanys.get(compnayIndex);
                copyCedeoutReinsuTrade.setDataCopy(CedeoutEnums.数据_复制.getValue());
                copyCedeoutReinsuTrade.setCompanyCode(virtualCompany.getCompanyCode());
                copyCedeoutReinsuTrade.setCompanyName(virtualCompany.getCompanyName());
                copyCedeoutReinsuTrade.setAcceptCopies(virtualCompany.getCedeoutScale());
            	CedeoutProgrammeRateDTO copyProgrammeRate = programmeRates.stream().filter(rate -> rate.getCompanyCode().equals(copyCedeoutReinsuTrade.getCompanyCode())).collect(Collectors.toList()).get(0);
            	copyCedeoutReinsuTrade.setDisRateCode(copyProgrammeRate.getDisRateCode());
            	copyCedeoutReinsuTrade.setRateCode(copyProgrammeRate.getCedeoutRateCode());
            	copyCedeoutReinsuTrade.setComRateCode(copyProgrammeRate.getCommissionRateCode());

            	liabilityContractKey = CedeoutUtils.getLiabilityContractKey(copyCedeoutReinsuTrade);
                if(liabilityContractMap.containsKey(liabilityContractKey)){
                	CedeoutLiabilityContractRelDTO liabilityContract = liabilityContractMap.get(liabilityContractKey);
                	copyCedeoutReinsuTrade.setContractCode(liabilityContract.getContractCode());
                	copyCedeoutReinsuTrade.setContractName(liabilityContract.getContractName());
                	copyCedeoutReinsuTrade.setMainContractCode(liabilityContract.getMainContractCode());
                	copyCedeoutReinsuTrade.setMainContractName(liabilityContract.getMainContractName());
                }
                copyCedeoutReinsuTradeList.add(copyCedeoutReinsuTrade);
            }
        	this.calcReinsuTradeFields(cedeoutConfigMap, copyCedeoutReinsuTradeList);
            insertReinsuTradeList.addAll(copyCedeoutReinsuTradeList);
        }
	}
	 
	/**
	 * 计算准备金、费率、风险保额、分出保额、分出保费、分保佣金、占用风险保额
	 * @param cedeoutConfigMap
	 * @param insertReinsuTradeList
	 */
	@SuppressWarnings("unchecked")
	private void calcReinsuTradeFields(Map<String, Object> cedeoutConfigMap, List<DwsReinsuTradeDTO> insertReinsuTradeList) {
		Map<String, String> mustHaveReservesRiskMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.匹配准备金险种.getValue());
		Map<String, String> ignoreRateGetDutyCodeMap = (Map<String, String>)cedeoutConfigMap.get(CedeoutStrEnums.不匹配再保费率给付责任.getValue());
		for(DwsReinsuTradeDTO dwsReinsuTrade : insertReinsuTradeList) {
			if(CedeoutEnums.数据_原始.getValue() == dwsReinsuTrade.getDataCopy()) {
				try {
					boolean calcReCost = !ignoreRateGetDutyCodeMap.containsKey(dwsReinsuTrade.getGetDutyCodes());
					if(StringUtils.isNotBlank(dwsReinsuTrade.getComRateCode()) && dwsReinsuTrade.getContYear() == BigDecimal.ONE.intValue()) {//第一个保单年度才计算佣金
						CedeoutRateDataDTO comRateData = trackBaseConfigService.selectCedeoutRateData(CedeoutEnums.费率维护_佣金率.getValue(), dwsReinsuTrade);
						if(comRateData == null) {//
							log.error("再保回溯方案分出逻辑进行中(原始分出未查询到佣金率), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
							dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
							dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少佣金率.getValue());
							continue;
						}
						dwsReinsuTrade.setComRateDataId(comRateData.getId());
						dwsReinsuTrade.setComRateDataValue(comRateData.getRateValue());
					}
					
					if(CedeoutEnums.分出模式_净保费.getValue() == dwsReinsuTrade.getCedeoutMode()) {//净保费分保
						if(mustHaveReservesRiskMap.containsKey(dwsReinsuTrade.getRiskCode())){
							ReservesFactorDTO reservesFactor = trackBaseConfigService.selectReservesFactor(dwsReinsuTrade);
							if(reservesFactor == null) {//获取准备金
								log.error("再保回溯方案分出逻辑进行中(原始分出未查询到准备金), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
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
							CedeoutRateDataDTO rateData = trackBaseConfigService.selectCedeoutRateData(CedeoutEnums.费率维护_费率.getValue(), dwsReinsuTrade);
							if(rateData == null) {//获取费率
								log.error("再保回溯方案分出逻辑进行中(原始分出未查询到费率), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
								dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
								dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少费率.getValue());
								continue;
							}
							dwsReinsuTrade.setRateDataId(rateData.getId());
							dwsReinsuTrade.setRateDataUnit(rateData.getRateUnit());
							dwsReinsuTrade.setRateDataValue(rateData.getRateValue());
							dwsReinsuTrade.setCedeoutRateDataValue(rateData.getRateValue());
							if(StringUtils.isNotBlank(dwsReinsuTrade.getDisRateCode())) {//折扣费率
								CedeoutRateDataDTO disRateData = trackBaseConfigService.selectCedeoutRateData(CedeoutEnums.费率维护_折扣率.getValue(), dwsReinsuTrade);
								if(disRateData == null) {//
									log.error("再保回溯方案分出逻辑进行中(原始分出未查询到折扣率), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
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
						R<BigDecimal> formulaCalcResult = trackBaseConfigService.getFormulaCalcResultValue(CedeoutEnums.计算大类_风险保额.getValue(), FormulaType.风险保额.getCode(), dwsReinsuTrade);
						if(formulaCalcResult.getCode() != R.SUCCESS) {
							log.error("再保回溯方案分出逻辑进行中(计算风险保额失败), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
							dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
							dwsReinsuTrade.setCalcFailCode(Integer.valueOf(formulaCalcResult.getMsg()));
							continue;
						}
						dwsReinsuTrade.setInitRiskAmount(formulaCalcResult.getData());
						
						if(CedeoutEnums.累计风险保额方式_责任层累计.getValue() == dwsReinsuTrade.getAddupAmountType()) {//累计风险保额
							//计算分出保额、自留额、占用风险保额
							DwsReinsuTradeQuery occupyRiskAmountQuery = new DwsReinsuTradeQuery();
							occupyRiskAmountQuery.setStatus(CedeoutEnums.状态_有效.getValue());
							occupyRiskAmountQuery.setInsuredNo(dwsReinsuTrade.getInsuredNo());
							occupyRiskAmountQuery.setAddupRiskCode(dwsReinsuTrade.getAddupRiskCode());
							occupyRiskAmountQuery.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
							occupyRiskAmountQuery.getParams().put("calcStatus", CedeoutEnums.计算状态_忽略.getValue());
							BigDecimal occupyRiskAmount = dwsReinsuTradeService.selectOccupyRiskAmountByInsuredNo(occupyRiskAmountQuery);
	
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
					log.info("再保回溯方案分出逻辑进行中(原始分出计算完成), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
				}catch(Exception e) {
					dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
					dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_系统异常.getValue());
					log.error("再保回溯方案分出逻辑进行中(原始分出计算出错), dataGroupNo:{}, 原因:", dwsReinsuTrade.getDataGroupNo(), e);
				}
			}else {
				try {
					boolean calcReCost = !ignoreRateGetDutyCodeMap.containsKey(dwsReinsuTrade.getGetDutyCodes());
					if(StringUtils.isNotBlank(dwsReinsuTrade.getComRateCode()) && dwsReinsuTrade.getContYear() == BigDecimal.ONE.intValue()) {//第一个保单年度才计算佣金
						CedeoutRateDataDTO comRateData = trackBaseConfigService.selectCedeoutRateData(CedeoutEnums.费率维护_佣金率.getValue(), dwsReinsuTrade);
						if(comRateData == null) {//
							log.error("再保回溯方案分出逻辑进行中(复制分出未查询到佣金率), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
							dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
							dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少佣金率.getValue());
							continue;
						}
						dwsReinsuTrade.setComRateDataId(comRateData.getId());
						dwsReinsuTrade.setComRateDataValue(comRateData.getRateValue());
					}
					
					if(CedeoutEnums.分出模式_净保费.getValue() == dwsReinsuTrade.getCedeoutMode()) {//净保费分保
						if(calcReCost) {//需要匹配费率
							CedeoutRateDataDTO rateData = trackBaseConfigService.selectCedeoutRateData(CedeoutEnums.费率维护_费率.getValue(), dwsReinsuTrade);
							if(rateData == null) {//
								log.error("再保回溯方案分出逻辑进行中(复制分出未查询到费率), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
								dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
								dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少费率.getValue());
								continue;
							}
							dwsReinsuTrade.setRateDataId(rateData.getId());
							dwsReinsuTrade.setRateDataUnit(rateData.getRateUnit());
							dwsReinsuTrade.setRateDataValue(rateData.getRateValue());
							dwsReinsuTrade.setCedeoutRateDataValue(rateData.getRateValue());

							if(StringUtils.isNotBlank(dwsReinsuTrade.getDisRateCode())) {//折扣费率
								CedeoutRateDataDTO disRateData = trackBaseConfigService.selectCedeoutRateData(CedeoutEnums.费率维护_折扣率.getValue(), dwsReinsuTrade);
								if(disRateData == null) {//
									log.error("再保回溯方案分出逻辑进行中(复制分出未查询到折扣率), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo());
									dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
									dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_缺少折扣率.getValue());
									continue;
								}
								dwsReinsuTrade.setDisRateDataId(disRateData.getId());
								dwsReinsuTrade.setDisRateDataValue(disRateData.getRateValue());
								dwsReinsuTrade.setCedeoutRateDataValue(dwsReinsuTrade.getRateDataValue().multiply(dwsReinsuTrade.getDisRateDataValue()).setScale(4, RoundingMode.HALF_UP));
							}
						}
						
						if(dwsReinsuTrade.getCedeoutAmount() != null && dwsReinsuTrade.getCedeoutAmount().floatValue() > 0) {
							dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
						}else {
							dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_忽略.getValue());
						}
					}else {
						dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
					}
					//计算基础再保费、次标再保费、分保佣金
					dwsReinsuTrade.setCedeoutPremium(CedeoutUtils.getCedeoutPremium(dwsReinsuTrade));
					dwsReinsuTrade.setCedeoutAddPremium(CedeoutUtils.getCedeoutAddPremium(dwsReinsuTrade));
					dwsReinsuTrade.setCedeoutTotalPremium(CedeoutUtils.getCedeoutTotalPremium(dwsReinsuTrade));
					dwsReinsuTrade.setCedeoutCommission(CedeoutUtils.getCedeoutCommission(dwsReinsuTrade));
					//计算增值税
					dwsReinsuTrade.setAddedTax(CedeoutUtils.getAddedTax(dwsReinsuTrade));
				}catch(Exception e) {
					dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
					dwsReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_系统异常.getValue());
					log.error("再保回溯方案分出逻辑进行中(复制分出计算出错), dataGroupNo:{}", dwsReinsuTrade.getDataGroupNo(), e);
				}
			}
		}
	} 
	
}
