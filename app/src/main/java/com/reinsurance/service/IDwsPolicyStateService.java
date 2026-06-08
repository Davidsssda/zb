package com.reinsurance.service;

import java.util.List;

import com.reinsurance.domain.DwsPolicyStateEntity;


public interface IDwsPolicyStateService {

	/**
     * 保单状态轨迹列表
     * 
     * @param dwsPolicyStateEntity 保单状态轨迹
     * @return 保单状态轨迹集合
     */
    public List<DwsPolicyStateEntity> selectDwsPolicyStateList(DwsPolicyStateEntity dwsPolicyStateEntity);
}
