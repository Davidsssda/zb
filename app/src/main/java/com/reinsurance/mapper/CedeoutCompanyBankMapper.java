package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutCompanyBankEntity;
import com.reinsurance.query.CedeoutCompanyBankQuery;

/**
 * 再保公司银行信息Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
public interface CedeoutCompanyBankMapper 
{
    /**
     * 查询再保公司银行信息
     * 
     * @param id 再保公司银行信息主键
     * @return 再保公司银行信息
     */
    CedeoutCompanyBankEntity selectCedeoutCompanyBankById(Long id);
    CedeoutCompanyBankEntity selectCedeoutCompanyBankByCompanyCode(String companyCode);
    /**
     * 查询再保公司银行信息列表
     * 
     * @param cedeoutCompanyBankQuery 再保公司银行信息
     * @return 再保公司银行信息集合
     */
    List<CedeoutCompanyBankEntity> selectCedeoutCompanyBankList(CedeoutCompanyBankQuery cedeoutCompanyBankQuery);

    List<CedeoutCompanyBankEntity> selectCedeoutCompanyBankListByCompanyCode(String companyCode);
    /**
     * 新增再保公司银行信息
     * 
     * @param tCedeoutCompanyBank 再保公司银行信息
     * @return 结果
     */
    int insertCedeoutCompanyBank(CedeoutCompanyBankEntity tCedeoutCompanyBank);

    /**
     * 修改再保公司银行信息
     * 
     * @param tCedeoutCompanyBank 再保公司银行信息
     * @return 结果
     */
    int updateCedeoutCompanyBank(CedeoutCompanyBankEntity tCedeoutCompanyBank);

    /**
     * 删除再保公司银行信息
     * 
     * @param id 再保公司银行信息主键
     * @return 结果
     */
    int deleteCedeoutCompanyBankById(Long id);

    /**
     * 批量删除再保公司银行信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyBankByIds(Long[] ids);
}
