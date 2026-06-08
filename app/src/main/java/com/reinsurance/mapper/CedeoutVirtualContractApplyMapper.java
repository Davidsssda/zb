package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutVirtualContractApplyEntity;
import com.reinsurance.query.CedeoutVirtualContractApplyQuery;

/**
 * 虚拟合同申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutVirtualContractApplyMapper 
{
    /**
     * 查询虚拟合同申请
     * 
     * @param id 虚拟合同申请主键
     * @return 虚拟合同申请
     */
    public CedeoutVirtualContractApplyEntity selectCedeoutVirtualContractApplyById(Long id);

    /**
     * 查询虚拟合同申请列表
     * 
     * @param cedeoutVirtualContractApplyQuery 虚拟合同申请
     * @return 虚拟合同申请集合
     */
    public List<CedeoutVirtualContractApplyEntity> selectCedeoutVirtualContractApplyList(CedeoutVirtualContractApplyQuery cedeoutVirtualContractApplyQuery);

    /**
     * 新增虚拟合同申请
     * 
     * @param cedeoutVirtualContractApply 虚拟合同申请
     * @return 结果
     */
    public int insertCedeoutVirtualContractApply(CedeoutVirtualContractApplyEntity cedeoutVirtualContractApply);

    /**
     * 修改虚拟合同申请
     * 
     * @param cedeoutVirtualContractApply 虚拟合同申请
     * @return 结果
     */
    public int updateCedeoutVirtualContractApply(CedeoutVirtualContractApplyEntity cedeoutVirtualContractApply);

    /**
     * 删除虚拟合同申请
     * 
     * @param id 虚拟合同申请主键
     * @return 结果
     */
    public int deleteCedeoutVirtualContractApplyById(Long id);

    /**
     * 批量删除虚拟合同申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutVirtualContractApplyByIds(Long[] ids);
}
