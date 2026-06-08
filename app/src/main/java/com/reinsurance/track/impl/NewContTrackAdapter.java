package com.reinsurance.track.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.jd.lightning.common.core.domain.R;
import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.track.ContTrackAdapter;

@Component
public class NewContTrackAdapter extends ContTrackAdapter {
	
	public Integer getBusiType() {
		return CedeoutEnums.业务类型_新单.getValue();
	}

	@Override
	public R<Map<String, Integer>> processor(String batchNo, Map<String, Object> cedeoutConfigMap, DwsContHistoryEntity contHistory, List<DwsContHistoryEntity> edorContReLiabilitys)throws Exception {
		try {
			return super.cedeoutProcessor(batchNo, cedeoutConfigMap, contHistory);
		}catch(Exception e) {
			throw e;
		}
	}
	
}
