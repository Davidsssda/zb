package com.reinsurance.service;

import java.util.List;

import com.reinsurance.domain.DwsClaimEntity;


public interface IDwsClaimService {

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
