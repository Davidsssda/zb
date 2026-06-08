package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutContractLiabilityApplyEntity;
import com.reinsurance.query.CedeoutContractLiabilityApplyQuery;

/**
 * 再保合同责任申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
public interface CedeoutContractLiabilityApplyMapper 
{
    /**
     * 查询再保合同责任申请
     * 
     * @param id 再保合同责任申请主键
     * @return 再保合同责任申请
     */
    public CedeoutContractLiabilityApplyEntity selectCedeoutContractLiabilityApplyById(Long id);

    /**
     * 查询再保合同责任申请列表
     * 
     * @param cedeoutContractLiabilityApplyQuery 再保合同责任申请
     * @return 再保合同责任申请集合
     */
    public List<CedeoutContractLiabilityApplyEntity> selectCedeoutContractLiabilityApplyList(CedeoutContractLiabilityApplyQuery cedeoutContractLiabilityApplyQuery);

    /**
     * 新增再保合同责任申请
     * 
     * @param cedeoutContractLiabilityApply 再保合同责任申请
     * @return 结果
     */
    public int insertCedeoutContractLiabilityApply(CedeoutContractLiabilityApplyEntity cedeoutContractLiabilityApply);

    /**
     * 修改再保合同责任申请
     * 
     * @param cedeoutContractLiabilityApply 再保合同责任申请
     * @return 结果
     */
    public int updateCedeoutContractLiabilityApply(CedeoutContractLiabilityApplyEntity cedeoutContractLiabilityApply);

    /**
     * 删除再保合同责任申请
     * 
     * @param id 再保合同责任申请主键
     * @return 结果
     */
    public int deleteCedeoutContractLiabilityApplyById(Long id);

    /**
     * 批量删除再保合同责任申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutContractLiabilityApplyByIds(Long[] ids);
}
