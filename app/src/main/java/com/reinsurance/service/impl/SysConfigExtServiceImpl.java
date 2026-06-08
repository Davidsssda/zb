package com.reinsurance.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.system.domain.SysConfig;
import com.jd.lightning.system.mapper.SysConfigMapper;
import com.reinsurance.service.ISysConfigExtService;

@Service
@DataSource(DataSourceType.MASTER)
public class SysConfigExtServiceImpl implements ISysConfigExtService {
	
	
	@Autowired
    private SysConfigMapper sysConfigMapper;
	
	@Override
	public String selectConfigByKey(String configKey) {
		SysConfig query = new SysConfig();
		query.setConfigKey(configKey);
	    SysConfig config = sysConfigMapper.selectConfig(query);
	    return config != null ? config.getConfigValue() : "";
	}
	
}
