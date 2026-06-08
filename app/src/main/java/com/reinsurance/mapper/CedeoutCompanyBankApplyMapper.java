package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutCompanyBankApplyEntity;
import com.reinsurance.query.CedeoutCompanyBankApplyQuery;

/**
 * 再保公司银行信息申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
public interface CedeoutCompanyBankApplyMapper 
{
    /**
     * 查询再保公司银行信息申请
     * 
     * @param id 再保公司银行信息申请主键
     * @return 再保公司银行信息申请
     */
    public CedeoutCompanyBankApplyEntity selectCedeoutCompanyBankApplyById(Long id);

    /**
     * 查询再保公司银行信息申请列表
     * 
     * @param cedeoutCompanyBankApplyQuery 再保公司银行信息申请
     * @return 再保公司银行信息申请集合
     */
    public List<CedeoutCompanyBankApplyEntity> selectCedeoutCompanyBankApplyList(CedeoutCompanyBankApplyQuery cedeoutCompanyBankApplyQuery);

    /**
     * 新增再保公司银行信息申请
     * 
     * @param cedeoutCompanyBankApply 再保公司银行信息申请
     * @return 结果
     */
    public int insertCedeoutCompanyBankApply(CedeoutCompanyBankApplyEntity cedeoutCompanyBankApply);

    /**
     * 修改再保公司银行信息申请
     * 
     * @param cedeoutCompanyBankApply 再保公司银行信息申请
     * @return 结果
     */
    public int updateCedeoutCompanyBankApply(CedeoutCompanyBankApplyEntity cedeoutCompanyBankApply);

    /**
     * 删除再保公司银行信息申请
     * 
     * @param id 再保公司银行信息申请主键
     * @return 结果
     */
    public int deleteCedeoutCompanyBankApplyById(Long id);

    /**
     * 批量删除再保公司银行信息申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutCompanyBankApplyByIds(Long[] ids);
}
