package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutVirtualCompanyApplyEntity;
import com.reinsurance.query.CedeoutVirtualCompanyApplyQuery;

/**
 * 虚拟合同再保公司关系申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutVirtualCompanyApplyMapper 
{
    /**
     * 查询虚拟合同再保公司关系申请
     * 
     * @param id 虚拟合同再保公司关系申请主键
     * @return 虚拟合同再保公司关系申请
     */
    public CedeoutVirtualCompanyApplyEntity selectCedeoutVirtualCompanyApplyById(Long id);

    /**
     * 查询虚拟合同再保公司关系申请列表
     * 
     * @param cedeoutVirtualCompanyApplyQuery 虚拟合同再保公司关系申请
     * @return 虚拟合同再保公司关系申请集合
     */
    public List<CedeoutVirtualCompanyApplyEntity> selectCedeoutVirtualCompanyApplyList(CedeoutVirtualCompanyApplyQuery cedeoutVirtualCompanyApplyQuery);

    /**
     * 新增虚拟合同再保公司关系申请
     * 
     * @param cedeoutVirtualCompanyApply 虚拟合同再保公司关系申请
     * @return 结果
     */
    public int insertCedeoutVirtualCompanyApply(CedeoutVirtualCompanyApplyEntity cedeoutVirtualCompanyApply);

    /**
     * 修改虚拟合同再保公司关系申请
     * 
     * @param cedeoutVirtualCompanyApply 虚拟合同再保公司关系申请
     * @return 结果
     */
    public int updateCedeoutVirtualCompanyApply(CedeoutVirtualCompanyApplyEntity cedeoutVirtualCompanyApply);

    /**
     * 删除虚拟合同再保公司关系申请
     * 
     * @param id 虚拟合同再保公司关系申请主键
     * @return 结果
     */
    public int deleteCedeoutVirtualCompanyApplyById(Long id);

    /**
     * 批量删除虚拟合同再保公司关系申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutVirtualCompanyApplyByIds(Long[] ids);
}
