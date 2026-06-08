package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.DwsClaimEntity;

/**
 * 理赔物化视图Mapper接口
 * 
 * @author admin
 * @date 2024-04-19
 */
public interface DwsClaimMapper
{
    /**
     * 理赔列表
     * 
     * @param dwsClaimEntity 理赔
     * @return 理赔列表集合
     */
    public List<DwsClaimEntity> selectDwsClaimList(DwsClaimEntity dwsClaimEntity);
    
    /**
     * 查询某个险种、给付责任已经理赔过的次数
     * @param dwsClaimEntity
     * @return
     */
    public int getAlreadyClamCount(DwsClaimEntity dwsClaimEntity);

}