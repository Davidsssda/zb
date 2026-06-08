package com.reinsurance.service;

import java.util.List;
import java.util.Map;

import com.reinsurance.domain.DwsReinsuPolicyLiabilityEntity;

/**
 * 再保方案保单责任对象Service接口
 *
 * @author admin
 * @date 2024-08-26
 */
public interface IDwsReinsuPolicyLiabilityService {

	/**
     * 查询待处理的再保方案保单责任对象列表
     * @param dwsReinsuPolicyLiabilityQuery 再保方案保单责任对象
     * @return 再保方案保单责任对象集合
     */
    List<DwsReinsuPolicyLiabilityEntity> selectWaitReinsuPolicyLiabilityList(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityQuery);
    
    /**
     * 查询一条再保方案保单责任对象
     * @param polNo
     * @param busiType
     * @param contYear
     * @param contMonth
     * @return
     */
    DwsReinsuPolicyLiabilityEntity selectOneReinsuPolicyLiability(String polNo, int busiType, int contYear, int contMonth);
    
    /**
     * 批量新增再保方案保单责任对象新单数据
     *
     * @param dwsReinsuPolicyLiabilityEntity
     * @return 结果
     */
    int insertBatchDwsReinsuPolicyLiabilityNew(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityEntity);

    /**
     * 批量新增再保方案保单责任对象续期数据
     *
     * @param dwsReinsuPolicyLiabilityEntity
     * @return 结果
     */
    int insertBatchDwsReinsuPolicyLiabilityRenewal(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityEntity);

    /**
     * 批量插入回溯方案产生的再保方案保单责任（数据来源t_dws_cont_history）
     * @param dwsReinsuPolicyLiabilityEntity
     * @return
     */
    int insertBatchReinsuPolicyLiabilityFromHistory(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityEntity);

    /**
     * 批量更新再保方案保单责任对象数据的处理状态
     * @param handleStatus 处理状态
     * @param handleErrorMsg 错误原因
     * @param dwsReinsuPolicyLiabilityList 再保分出摊回明细
     * @return 结果
     */
    boolean updateBatchhDwsReinsuPolicyLiability(Integer handleStatus, String handleErrorMsg, List<DwsReinsuPolicyLiabilityEntity> dwsReinsuPolicyLiabilityList);
    
    /**
     * 批量更新再保方案保单责任对象数据的处理状态
     * @param updatePolicyLiabilityList
     * @return
     */
    boolean updateBatchhDwsReinsuPolicyLiability(List<Map<String, Object>> updatePolicyLiabilityList);
}
