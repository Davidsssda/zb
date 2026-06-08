package com.reinsurance.track.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.jd.lightning.system.service.ISysConfigService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.common.collect.ImmutableMap;
import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.exception.ServiceException;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.RiskLiabilityDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.enums.BasicDataEnums.FormulaType;
import com.reinsurance.service.IDwsContHistoryService;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.service.ITrackBaseConfigService;
import com.reinsurance.track.ContTrackAdapter;
import com.reinsurance.utils.CedeoutUtils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ClaimContTrackAdapter extends ContTrackAdapter {
	
	@Autowired
	private ITrackBaseConfigService trackBaseConfigService;
	
	@Autowired
    private IDwsContHistoryService dwsContHistoryService;
	
	@Autowired
	private IDwsReinsuTradeService dwsReinsuTradeService;

	@Autowired
	private ISysConfigService sysConfigService;

	public Integer getBusiType() {
		return CedeoutEnums.业务类型_理赔.getValue();
	}

	@Override
	@SuppressWarnings("unchecked")
	public R<Map<String, Integer>> processor(String batchNo, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory, List<DwsContHistoryEntity> edorContReLiabilitys)throws Exception {
		int passCount = 0;
		int failCount = 0;
		try{
			List<Integer> returnStatus = Arrays.asList(CedeoutEnums.摊回状态_未摊回.getValue(), CedeoutEnums.摊回状态_已终止.getValue());
			List<DwsReinsuTradeDTO> cedeoutReinsuTradeList = super.getLastCedeoutTradeByParams(returnStatus, contHistory);
			if(CollUtil.isEmpty(cedeoutReinsuTradeList)) {
				log.info("再保回溯方案理赔摊回逻辑失败(未匹配到分出记录), busiType:{}, id:{}", contHistory.getBusiType(), contHistory.getId());
				return R.fail(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount), "未匹配到分出记录");
			}
			
			List<DwsReinsuTradeDTO> accidentAfterTradeList = null;//事故日期及之后产生的分出，需要返回再保费，返回佣金，增值税
	        List<DwsReinsuTradeDTO> accidentBeforeLastTradeList = null;//事故日期之前产生的分出（最后一次），需要摊回理赔款
	    	List<DwsReinsuTradeDTO> accidentBeforeTradeList = cedeoutReinsuTradeList.stream().filter(trade -> DateUtil.compare(trade.getBusiOccurDate(), contHistory.getClmAccidentDate()) < 0).collect(Collectors.toList());
	    	if(CollUtil.isNotEmpty(accidentBeforeTradeList)) {//事故之前产生了分出
	    		Date maxBusiOccurDate = accidentBeforeTradeList.stream().max(Comparator.comparing(DwsReinsuTradeDTO::getBusiOccurDate)).get().getBusiOccurDate();
	    		accidentBeforeLastTradeList = accidentBeforeTradeList.stream().filter(trade -> DateUtil.compare(trade.getBusiOccurDate(), maxBusiOccurDate) == 0).collect(Collectors.toList());
	    	}
	    	accidentAfterTradeList = cedeoutReinsuTradeList.stream().filter(trade -> DateUtil.compare(trade.getBusiOccurDate(), contHistory.getClmAccidentDate()) >= 0).collect(Collectors.toList());
	        
	    	List<DwsReinsuTradeDTO> returnReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
	    	List<DwsReinsuTradeDTO> updateReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
	        if(CollUtil.isNotEmpty(accidentAfterTradeList)) {//事故日期及之后产生的分出，需要退还再保费，返还佣金，返还增值税
	            for(DwsReinsuTradeDTO cedeoutReinsuTrade : accidentAfterTradeList) {
	            	if(CedeoutEnums.计算状态_忽略.getValue() == cedeoutReinsuTrade.getCalcStatus()) {//未达溢额线的分出记录，在原记录上释放风险保额
	            		if(cedeoutReinsuTrade.getReturnStatus() == CedeoutEnums.摊回状态_未摊回.getValue() && cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
	            			cedeoutReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//有可能之前续期已释放，不能重复释放；只有未摊回状态才释放
	                	}
	            		cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
	            		cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
	            		cedeoutReinsuTrade.setReturnReason("理赔追溯未达溢额线摊回,id:" + contHistory.getId());
	            		updateReinsuTradeList.add(cedeoutReinsuTrade);
	            		continue;
	            	}
	            	DwsReinsuTradeDTO returnReinsuTrade = new DwsReinsuTradeDTO();
	            	BeanUtils.copyProperties(contHistory, returnReinsuTrade);
	                BeanUtils.copyProperties(cedeoutReinsuTrade, returnReinsuTrade, RsConstant.return_copy_cedeout_ignore_fields);
	                
	                if(cedeoutReinsuTrade.getReturnStatus() == CedeoutEnums.摊回状态_未摊回.getValue() && cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
	                	returnReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//有可能之前续期已释放，不能重复释放；只有未摊回状态才释放
	            	}
	                returnReinsuTrade.setBatchNo(batchNo);
	                returnReinsuTrade.setSrcOutTradeId(cedeoutReinsuTrade.getId());
	                returnReinsuTrade.setGetDutyCodes(contHistory.getGetDutyCodes());
	                returnReinsuTrade.setGetDutyNames(contHistory.getGetDutyNames());
	                returnReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
	                returnReinsuTrade.setDataType(CedeoutEnums.数据类型_摊回.getValue());
	                returnReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
	                returnReinsuTrade.setCalcType(CedeoutEnums.执行方式_自动.getValue());
	                returnReinsuTrade.setAdjustStatus(CedeoutEnums.否.getValue());
	    			returnReinsuTrade.setBackTrackData(DataTrackType.回溯数据.getCode());
	            	if(cedeoutReinsuTrade.getCedeoutPremium() != null) {//退还基础再保费
	            		returnReinsuTrade.setReturnPremium(cedeoutReinsuTrade.getCedeoutPremium());
	            	}
	            	if(cedeoutReinsuTrade.getCedeoutAddPremium() != null) {//退还加费分保费
	            		returnReinsuTrade.setReturnCbPremium(cedeoutReinsuTrade.getCedeoutAddPremium());
	            	}
	            	if(cedeoutReinsuTrade.getCedeoutTotalPremium() != null) {//退还总再保费
	            		returnReinsuTrade.setReturnTotalPremium(cedeoutReinsuTrade.getCedeoutTotalPremium());
	            	}
	            	if(cedeoutReinsuTrade.getCedeoutCommission() != null) {//返还分保佣金
	            		returnReinsuTrade.setReturnCommission(cedeoutReinsuTrade.getCedeoutCommission());
	            	}
	            	if(cedeoutReinsuTrade.getAddedTax() != null) {//返还增值税
	            		returnReinsuTrade.setAddedTax(cedeoutReinsuTrade.getAddedTax());
	            	}
	                returnReinsuTradeList.add(returnReinsuTrade);
	                
	                cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
	            	cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
	            	cedeoutReinsuTrade.setReturnReason("理赔追溯摊回再保费,id:" + contHistory.getId());
	            	updateReinsuTradeList.add(cedeoutReinsuTrade);
	            }
	        }
	        
	        if(CollUtil.isNotEmpty(accidentBeforeLastTradeList)) {//事故日期之前产生分出
	        	Map<String, RiskLiabilityDTO> riskLiabilityMap = (Map<String, RiskLiabilityDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保责任基本配置.getValue());
	        	contHistory.getParams().put(RsConstant.paramsEndDate, contHistory.getBusiOccurDate());
	            int alreadyClamCount = dwsContHistoryService.selectContAlreadyClamCountByExpiryDate(contHistory);//查询已发生理赔次数
	            
	            int clmCountLimit = 1;
	            RiskLiabilityDTO riskLiability = riskLiabilityMap.get(contHistory.getRiskCode() + RsConstant.splicing + contHistory.getLiabilityCode());
	            if(riskLiability != null) {
	            	clmCountLimit = riskLiability.getClaimCount();
	            }
	            
	            //事故日期之前产生的分出（最后一次），需要摊回理赔款
	            for (DwsReinsuTradeDTO cedeoutReinsuTrade : accidentBeforeLastTradeList) {
	            	if(CedeoutEnums.计算状态_忽略.getValue() == cedeoutReinsuTrade.getCalcStatus() && alreadyClamCount >= clmCountLimit) {
	        			//未达溢额线的分出记录，在原记录上释放风险保额, 已发生理赔次数是否等于最大理赔次数，原分出记录修改为已摊回
	        			if(cedeoutReinsuTrade.getReturnStatus() == CedeoutEnums.摊回状态_未摊回.getValue() && cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
	            			cedeoutReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//有可能之前续期已释放，不能重复释放；只有未摊回状态才释放
	                	}
	            		cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
	            		cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
	            		cedeoutReinsuTrade.setReturnReason("理赔追溯未达溢额线摊回,id:" + contHistory.getId());
	            		updateReinsuTradeList.add(cedeoutReinsuTrade);
	            		continue;
	            	}
	            	
	                DwsReinsuTradeDTO returnReinsuTrade = new DwsReinsuTradeDTO();
	                BeanUtils.copyProperties(contHistory, returnReinsuTrade);
	                BeanUtils.copyProperties(cedeoutReinsuTrade, returnReinsuTrade, RsConstant.return_copy_cedeout_ignore_fields);
	                
	                returnReinsuTrade.setBatchNo(batchNo);                                   //批次号
	                returnReinsuTrade.setSrcOutTradeId(cedeoutReinsuTrade.getId());
	                returnReinsuTrade.setGetDutyCodes(contHistory.getGetDutyCodes());
	                returnReinsuTrade.setGetDutyNames(contHistory.getGetDutyNames());
	                returnReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
	                returnReinsuTrade.setBusiType(CedeoutEnums.业务类型_理赔.getValue());     //业务类型
	                returnReinsuTrade.setDataType(CedeoutEnums.数据类型_摊回.getValue());     //数据类型
	                returnReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());   //分出计算状态
	                returnReinsuTrade.setCalcType(CedeoutEnums.执行方式_自动.getValue());                   //计算方式
	                returnReinsuTrade.setAdjustStatus(CedeoutEnums.否.getValue());
	    			returnReinsuTrade.setBackTrackData(DataTrackType.回溯数据.getCode());
	    			try {
						if(returnReinsuTrade.getCedeoutMode() == CedeoutEnums.分出模式_毛保费.getValue()){
							returnReinsuTrade.setReturnClaimAmount(CedeoutUtils.getReturnClaimAmount(returnReinsuTrade));
						}else {
							returnReinsuTrade.setK1(CedeoutUtils.queryK(returnReinsuTrade.getInsuredAppAge(), returnReinsuTrade.getContYear(), BigDecimal.ZERO));
							returnReinsuTrade.setK2(CedeoutUtils.queryK(returnReinsuTrade.getInsuredAppAge(), returnReinsuTrade.getContYear(), BigDecimal.ONE));
							R<BigDecimal> formulaCalcResult = trackBaseConfigService.getFormulaCalcResultValue(CedeoutEnums.计算大类_理赔摊回.getValue(), FormulaType.理赔摊回.getCode(), returnReinsuTrade);
							if(formulaCalcResult.getCode() == R.SUCCESS) {
								returnReinsuTrade.setReturnClaimAmount(formulaCalcResult.getData());
							}else {
								boolean flag = Boolean.parseBoolean(sysConfigService.selectConfigByKey(RsConstant.claimReturnFixedFormulaSwitch));
								if(flag){
									returnReinsuTrade.setReturnClaimAmount(CedeoutUtils.getReturnClaimAmountNet(cedeoutReinsuTrade.getReserves(),returnReinsuTrade));
								}else{
									returnReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
									returnReinsuTrade.setCalcFailCode(Integer.valueOf(formulaCalcResult.getMsg()));
								}
							}
						}
                    } catch (ServiceException e) {
                    	returnReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_失败.getValue());
                    	returnReinsuTrade.setCalcFailCode(CedeoutEnums.计算失败原因_系统异常.getValue());
                    }
	                if (alreadyClamCount >= clmCountLimit) {//判断已发生理赔次数是否等于最大理赔次数，原分出记录修改为已摊回
	                    if(cedeoutReinsuTrade.getReturnStatus() == CedeoutEnums.摊回状态_未摊回.getValue() && cedeoutReinsuTrade.getOccupyRiskAmount() != null) {//释放风险保额
	                    	returnReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());
	                    }
	                    cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
	                    cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
	                    cedeoutReinsuTrade.setReturnReason("理赔摊回,id:" + contHistory.getId());
	                    updateReinsuTradeList.add(cedeoutReinsuTrade);
	                }
	                returnReinsuTradeList.add(returnReinsuTrade);
	            }
	        }
	        int updateRows = 0;
	        if(CollUtil.isNotEmpty(updateReinsuTradeList)) {
	        	updateRows = dwsReinsuTradeService.updateBatchCedeoutTradeReturnStatus(updateReinsuTradeList);
	        }
	        int insertRows = 0;
	        if(CollUtil.isNotEmpty(returnReinsuTradeList)) {
	        	insertRows = dwsReinsuTradeService.insertBatchDwsReinsuTradeByPool(returnReinsuTradeList);
	        }
	        log.info("再保回溯方案保全摊回逻辑一笔完成, updateRows:{}, insertRows:{}, busiType:{}, id:{}", updateRows, insertRows, contHistory.getBusiType(), contHistory.getId());
	        if(insertRows > 0) {
				passCount = Math.toIntExact(returnReinsuTradeList.stream().filter(t -> CedeoutEnums.计算状态_成功.getValue() == t.getCalcStatus()).count());
				failCount = insertRows - passCount;
			}
	        return R.ok(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount));
		}catch(Exception e) {
			throw e;
		}
	}

}
