package com.reinsurance.service;

import java.util.List;

import com.reinsurance.domain.DwsPolicyEntity;


public interface IDwsPolicyService {

	/**
     * 保单列表
     * 
     * @param dwsPolicyEntity 保单
     * @return 保单列表集合
     */
	List<DwsPolicyEntity> selectDwsPolicyList(DwsPolicyEntity dwsPolicyEntity);
}
