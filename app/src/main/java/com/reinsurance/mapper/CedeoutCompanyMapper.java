package com.reinsurance.mapper;

import java.util.List;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.reinsurance.domain.CedeoutCompanyEntity;
import com.reinsurance.query.CedeoutCompanyQuery;

/**
 * 再保公司Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
@DataSource(DataSourceType.MASTER)
public interface CedeoutCompanyMapper 
{
    /**
     * 查询再保公司
     * 
     * @param id 再保公司主键
     * @return 再保公司
     */
    CedeoutCompanyEntity selectCedeoutCompanyById(Long id);
    /**
     * 查询再保公司列表
     * 
     * @param cedeoutCompanyQuery 再保公司
     * @return 再保公司集合
     */
    List<CedeoutCompanyEntity> selectCedeoutCompanyList(CedeoutCompanyQuery cedeoutCompanyQuery);

    /**
     * 新增再保公司
     * 
     * @param cedeoutCompany 再保公司
     * @return 结果
     */
    int insertCedeoutCompany(CedeoutCompanyEntity cedeoutCompany);

    CedeoutCompanyEntity selectCedeoutCompanyByCode(String companyCode);
    /**
     * 修改再保公司
     * 
     * @param cedeoutCompany 再保公司
     * @return 结果
     */
    int updateCedeoutCompany(CedeoutCompanyEntity cedeoutCompany);

    /**
     * 删除再保公司
     * 
     * @param id 再保公司主键
     * @return 结果
     */
    int deleteCedeoutCompanyById(Long id);

    /**
     * 批量删除再保公司
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyByIds(Long[] ids);
}
