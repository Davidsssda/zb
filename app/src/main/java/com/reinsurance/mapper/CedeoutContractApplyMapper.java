package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutContractApplyEntity;
import com.reinsurance.query.CedeoutContractApplyQuery;

/**
 * 再保合同申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
public interface CedeoutContractApplyMapper 
{
    /**
     * 查询再保合同申请
     * 
     * @param id 再保合同申请主键
     * @return 再保合同申请
     */
    public CedeoutContractApplyEntity selectCedeoutContractApplyById(Long id);

    /**
     * 查询再保合同申请列表
     * 
     * @param cedeoutContractApplyQuery 再保合同申请
     * @return 再保合同申请集合
     */
    public List<CedeoutContractApplyEntity> selectCedeoutContractApplyList(CedeoutContractApplyQuery cedeoutContractApplyQuery);

    /**
     * 新增再保合同申请
     * 
     * @param cedeoutContractApply 再保合同申请
     * @return 结果
     */
    public int insertCedeoutContractApply(CedeoutContractApplyEntity tCedeoutContractApply);

    /**
     * 修改再保合同申请
     * 
     * @param cedeoutContractApply 再保合同申请
     * @return 结果
     */
    public int updateCedeoutContractApply(CedeoutContractApplyEntity tCedeoutContractApply);

    /**
     * 删除再保合同申请
     * 
     * @param id 再保合同申请主键
     * @return 结果
     */
    public int deleteCedeoutContractApplyById(Long id);

    /**
     * 批量删除再保合同申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutContractApplyByIds(Long[] ids);
}
