package com.reinsurance.service.impl;

import com.reinsurance.mapper.DwsPolicyMapper;
import com.reinsurance.domain.DwsPolicyEntity;
import com.reinsurance.service.IDwsPolicyService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;

@Service
@DataSource(DataSourceType.SLAVE)
public class DwsPolicyServiceImpl implements IDwsPolicyService {

	@Autowired
	private DwsPolicyMapper dwsPolicyMapper;
	
	@Override
	public List<DwsPolicyEntity> selectDwsPolicyList(DwsPolicyEntity dwsPolicyEntity) {
		return dwsPolicyMapper.selectDwsPolicyList(dwsPolicyEntity);
	}
	
}
