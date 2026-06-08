package com.reinsurance.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.common.utils.sign.Md5Utils;
import com.reinsurance.mapper.DeleteJobTradeDataMapper;
import com.reinsurance.service.IDeleteJobTradeDataService;

@Service
@DataSource(DataSourceType.SLAVE)
public class DeleteJobTradeDataServiceImpl implements IDeleteJobTradeDataService {
	
	@Autowired
    private DeleteJobTradeDataMapper deleteJobTradeDataMapper;
	
	
	@Override
	public int deleteCedeoutBatchLogByBatchNo(String secretKey, String batchNo) {
		if(StringUtils.isEmpty(secretKey) || StringUtils.isEmpty(batchNo)) {
			return -1;
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return -1;
		}
		if(!secretKey.equalsIgnoreCase(Md5Utils.hash(batchNo))){
			return -1;
		}
		return deleteJobTradeDataMapper.deleteCedeoutBatchLogByBatchNo(batchNo);
	}

	@Override
	public int deleteDwsReinsuTradeByBatchNo(String secretKey, String batchNo) {
		if(StringUtils.isEmpty(secretKey) || StringUtils.isEmpty(batchNo)) {
			return -1;
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return -1;
		}
		if(!secretKey.equalsIgnoreCase(Md5Utils.hash(batchNo))){
			return -1;
		}
		return deleteJobTradeDataMapper.deleteDwsReinsuTradeByBatchNo(batchNo);
	}

	@Override
	public int deleteDwsReinsuPolicyLiabilityByBatchNo(String secretKey, String batchNo) {
		if(StringUtils.isEmpty(secretKey) || StringUtils.isEmpty(batchNo)) {
			return -1;
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return -1;
		}
		if(!secretKey.equalsIgnoreCase(Md5Utils.hash(batchNo))){
			return -1;
		}
		return deleteJobTradeDataMapper.deleteDwsReinsuPolicyLiabilityByBatchNo(batchNo);
	}

}
