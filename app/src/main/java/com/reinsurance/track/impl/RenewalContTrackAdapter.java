package com.reinsurance.track.impl;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.query.DwsReinsuTradeQuery;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.track.ContTrackAdapter;
import com.reinsurance.utils.ReinsuJsonUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RenewalContTrackAdapter extends ContTrackAdapter {

	@Autowired
	private IDwsReinsuTradeService dwsReinsuTradeService;
	
	public Integer getBusiType() {
		return CedeoutEnums.业务类型_续期.getValue();
	}

	@Override
	public R<Map<String, Integer>> processor(String batchNo, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory, List<DwsContHistoryEntity> edorContReLiabilitys)throws Exception {
		try {
			this.previousReleaseRiskAmount(contHistory);//释放上一年度的风险保额，将摊回状态改为已终止
			return super.cedeoutProcessor(batchNo, cedeoutConfigMap, contHistory);
		}catch(Exception e) {
			throw e;
		}
	}
	
	private void previousReleaseRiskAmount(DwsContHistoryEntity contHistory) {
		DwsReinsuTradeQuery dwsReinsuTradeQuery = new DwsReinsuTradeQuery();
		dwsReinsuTradeQuery.setContNo(contHistory.getContNo());
		dwsReinsuTradeQuery.setPolNo(contHistory.getPolNo());
		dwsReinsuTradeQuery.setInsuredNo(contHistory.getInsuredNo());
		dwsReinsuTradeQuery.setUpdateTime(DateUtils.getNowDate());
        dwsReinsuTradeQuery.setUpdateBy(RsConstant.defaultOperator);
        dwsReinsuTradeQuery.setRsPayIntv(CedeoutEnums.缴费频率_年交.getValue());
        dwsReinsuTradeQuery.setDataType(CedeoutEnums.数据类型_分出.getValue());
        dwsReinsuTradeQuery.setBackTrackData(DataTrackType.回溯数据.getCode());
        dwsReinsuTradeQuery.setReturnStatus(CedeoutEnums.摊回状态_未摊回.getValue());
        dwsReinsuTradeQuery.getParams().put(RsConstant.paramsEndDate, contHistory.getContAnniversary());
        dwsReinsuTradeQuery.getParams().put("calcStatus", Arrays.asList(CedeoutEnums.计算状态_成功.getValue(), CedeoutEnums.计算状态_忽略.getValue()));
        int updateRows = dwsReinsuTradeService.updateReleasePreviousDwsReinsuTrade(dwsReinsuTradeQuery);
        log.info("再保回溯方案分出(释放上一年风险保额), id:{}, updateRows:{}, dwsReinsuTradeQuery:{}", contHistory.getId(), updateRows, ReinsuJsonUtil.toJsonString(dwsReinsuTradeQuery));
	}
}
