package com.reinsurance.service.impl;

import com.reinsurance.domain.DwsPolicyStateEntity;
import com.reinsurance.mapper.DwsPolicyStateMapper;
import com.reinsurance.service.IDwsPolicyStateService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;

@Service
@DataSource(DataSourceType.SLAVE)
public class DwsPolicyStateServiceImpl implements IDwsPolicyStateService {

	@Autowired
	private DwsPolicyStateMapper dwsPolicyStateMapper;

	@Override
	public List<DwsPolicyStateEntity> selectDwsPolicyStateList(DwsPolicyStateEntity dwsPolicyStateEntity) {
		return dwsPolicyStateMapper.selectDwsPolicyStateList(dwsPolicyStateEntity);
	}

}
