package com.reinsurance.service.impl;

import com.reinsurance.domain.DwsClaimEntity;
import com.reinsurance.mapper.DwsClaimMapper;
import com.reinsurance.service.IDwsClaimService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;

@Service
@DataSource(DataSourceType.SLAVE)
public class DwsClaimServiceImpl implements IDwsClaimService {
	
	@Autowired
	private DwsClaimMapper dwsClaimMapper;

	/**
	 * 理赔列表
	 *
	 * @param dwsClaimEntity 理赔
	 * @return 理赔列表集合
	 */
	public List<DwsClaimEntity> selectDwsClaimList(DwsClaimEntity dwsClaimEntity) {
		return dwsClaimMapper.selectDwsClaimList(dwsClaimEntity);
	}
	
	public int getAlreadyClamCount(DwsClaimEntity dwsClaimEntity) {
		return dwsClaimMapper.getAlreadyClamCount(dwsClaimEntity);
	}

}
