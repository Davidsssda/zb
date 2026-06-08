package com.reinsurance.track.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.common.collect.ImmutableMap;
import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.enums.BasicDataEnums.InvalidStateReason;
import com.reinsurance.enums.BasicDataEnums.InvalidStateType;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.track.ContTrackAdapter;
import com.reinsurance.utils.CedeoutUtils;
import com.reinsurance.utils.ReinsuObjectUtil;

import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class EdorContTrackAdapter extends ContTrackAdapter {
	
	@Autowired
	private IDwsReinsuTradeService dwsReinsuTradeService;
	
	public Integer getBusiType() {
		return CedeoutEnums.业务类型_保全.getValue();
	}
	
	@Override
	public R<Map<String, Integer>> processor(String batchNo, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory, List<DwsContHistoryEntity> edorContReLiabilitys)throws Exception {
		try {
			int failTotal = 0;
			StringBuffer failMsg = new StringBuffer();
			R<Map<String, Integer>> returnResultMap = this.returnProcessor(batchNo, contHistory);//产生摊回记录
			int passCount = returnResultMap.getData().get(RsConstant.passCount);
			int failCount = returnResultMap.getData().get(RsConstant.failCount);
			if(CedeoutUtils.edorIsCedeout(contHistory.getEdorType()) && CollUtil.isNotEmpty(edorContReLiabilitys)) {
				for(DwsContHistoryEntity edorContHistory : edorContReLiabilitys) {//保全生效后的最新保单信息重新分出
					R<Map<String, Integer>> cedeoutResultMap = super.cedeoutProcessor(batchNo, cedeoutConfigMap, edorContHistory);
					if(R.FAIL == cedeoutResultMap.getCode()) {
						failTotal++;
						failMsg.append(edorContHistory.getIds() + cedeoutResultMap.getMsg() + ";");
						continue;
					}
					passCount += cedeoutResultMap.getData().get(RsConstant.passCount);
					failCount += cedeoutResultMap.getData().get(RsConstant.failCount);
				}
			}
			if(failTotal > 0 && failMsg.length() > 0) {
				return R.fail(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount), failMsg.toString());
			}
			return R.ok(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount));
		}catch(Exception e) {
			throw e;
		}
	}
	
	private R<Map<String, Integer>> returnProcessor(String batchNo, DwsContHistoryEntity contHistory)throws Exception {
		int passCount = 0;
		int failCount = 0;
		try {
			DwsContHistoryEntity cloneContHistoryEntity = ReinsuObjectUtil.convertModel(contHistory, DwsContHistoryEntity.class);
			cloneContHistoryEntity.setPolNo(null);
			cloneContHistoryEntity.setInsuredNo(null);
			List<DwsReinsuTradeDTO> cedeoutReinsuTradeList = super.getLastCedeoutTradeByParams(Arrays.asList(CedeoutEnums.摊回状态_未摊回.getValue()), cloneContHistoryEntity);
			if(CollUtil.isEmpty(cedeoutReinsuTradeList)) {
				log.info("再保回溯方案保全摊回逻辑失败(未匹配到分出记录), busiType:{}, id:{}", contHistory.getBusiType(), contHistory.getId());
				return R.fail(ImmutableMap.of(RsConstant.passCount, passCount, RsConstant.failCount, failCount), "未匹配到分出记录");
			}
			List<DwsReinsuTradeDTO> returnReinsuTradeList = new ArrayList<DwsReinsuTradeDTO>();
			for(DwsReinsuTradeDTO cedeoutReinsuTrade : cedeoutReinsuTradeList) {
				if(CedeoutEnums.计算状态_忽略.getValue() == cedeoutReinsuTrade.getCalcStatus()) {//未达溢额线的分出记录，在原记录上释放风险保额
					if(cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
	        			cedeoutReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//有可能之前续期已释放，不能重复释放；只有未摊回状态才释放
	            	}
	        		cedeoutReinsuTrade.setReturnDate(DateUtils.getNowDate());
	        		cedeoutReinsuTrade.setReturnStatus(CedeoutEnums.摊回状态_已摊回.getValue());
	        		cedeoutReinsuTrade.setReturnReason("保全摊回(未达溢额线),id:" + contHistory.getId());
	        		continue;
	        	}
				DwsReinsuTradeDTO returnReinsuTrade = new DwsReinsuTradeDTO();
				BeanUtils.copyProperties(contHistory, returnReinsuTrade);
				BeanUtils.copyProperties(cedeoutReinsuTrade, returnReinsuTrade, RsConstant.return_copy_cedeout_ignore_fields);
				
				returnReinsuTrade.setBatchNo(batchNo);
				returnReinsuTrade.setSrcOutTradeId(cedeoutReinsuTrade.getId());
				returnReinsuTrade.setAdjustStatus(CedeoutEnums.否.getValue());
				returnReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
				returnReinsuTrade.setCalcType(CedeoutEnums.执行方式_自动.getValue());
				returnReinsuTrade.setDataType(CedeoutEnums.数据类型_摊回.getValue());
				returnReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_成功.getValue());
				returnReinsuTrade.setBackTrackData(DataTrackType.回溯数据.getCode());
				if(cedeoutReinsuTrade.getOccupyRiskAmount() != null) {
					returnReinsuTrade.setReleaseRiskAmount(cedeoutReinsuTrade.getOccupyRiskAmount().negate());//释放占用的风险保额
				}
				if (CedeoutStrEnums.保全_犹退.getValue().equals(contHistory.getEdorType())
						|| CedeoutStrEnums.保全_退保.getValue().equals(contHistory.getEdorType())
						|| CedeoutStrEnums.保全_协退.getValue().equals(contHistory.getEdorType())){
					returnReinsuTrade.setContAppFlag(CedeoutEnums.保单状态_失效.getValue());
					returnReinsuTrade.setRiskAppFlag(CedeoutEnums.保单状态_失效.getValue());
					returnReinsuTrade.setInvalidStartDate(contHistory.getBusiOccurDate());
					if(CedeoutStrEnums.保全_犹退.getValue().equals(contHistory.getEdorType())) {
						returnReinsuTrade.setInvalidStateReason(InvalidStateReason.犹退终止.getSuffix());
					}else if (CedeoutStrEnums.保全_退保.getValue().equals(contHistory.getEdorType())) {
						returnReinsuTrade.setInvalidStateReason(InvalidStateReason.退保终止.getSuffix());
					}else{
						returnReinsuTrade.setInvalidStateReason(InvalidStateReason.协退终止.getSuffix());
					}
					returnReinsuTrade.setInvalidStateType(InvalidStateType.终止.getCode());
				}
				if(CedeoutStrEnums.保全_犹退.getValue().equals(contHistory.getEdorType())) {//计算退还佣金、摊回再保费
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
	    		cedeoutReinsuTrade.setReturnReason("保全摊回,id:" + contHistory.getId());
			}

			int updateRows = 0;
			int insertRows = 0;
			if(CollUtil.isNotEmpty(cedeoutReinsuTradeList)){
				updateRows = dwsReinsuTradeService.updateBatchCedeoutTradeReturnStatus(cedeoutReinsuTradeList);
			}
			if(CollUtil.isNotEmpty(returnReinsuTradeList)){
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
