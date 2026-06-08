package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.DwsPolicyStateEntity;

/**
 * 保单状态轨迹物化视图Mapper接口
 * 
 * @author admin
 * @date 2024-04-18
 */
public interface DwsPolicyStateMapper
{
    /**
     * 保单状态轨迹列表
     *
     * @param dwsPolicyStateEntity 保单状态轨迹
     * @return 保单状态轨迹集合
     */
    public List<DwsPolicyStateEntity> selectDwsPolicyStateList(DwsPolicyStateEntity dwsPolicyStateEntity);

}