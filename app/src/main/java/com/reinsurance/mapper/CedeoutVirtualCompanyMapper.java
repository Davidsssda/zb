package com.reinsurance.mapper;

import com.reinsurance.domain.CedeoutVirtualCompanyEntity;
import com.reinsurance.dto.CedeoutVirtualCompanyDTO;
import com.reinsurance.query.CedeoutVirtualCompanyQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * 虚拟合同再保公司关系Mapper接口
 *
 * @author ruoyi
 * @date 2024-04-10
 */
public interface CedeoutVirtualCompanyMapper
{
    /**
     * 查询虚拟合同再保公司关系
     *
     * @param id 虚拟合同再保公司关系主键
     * @return 虚拟合同再保公司关系
     */
    CedeoutVirtualCompanyEntity selectCedeoutVirtualCompanyById(Long id);

    /**
     * 查询虚拟合同再保公司关系列表
     *
     * @param cedeoutVirtualCompanyQuery 虚拟合同再保公司关系
     * @return 虚拟合同再保公司关系集合
     */
    List<CedeoutVirtualCompanyEntity> selectCedeoutVirtualCompanyList(CedeoutVirtualCompanyQuery cedeoutVirtualCompanyQuery);

    List<CedeoutVirtualCompanyDTO> selectCedeoutVirtualCompanyListByVirtualId(Long virtualId);
    /**
     * 新增虚拟合同再保公司关系
     *
     * @param cedeoutVirtualCompanyQuery 虚拟合同再保公司关系
     * @return 结果
     */
    int insertCedeoutVirtualCompany(CedeoutVirtualCompanyEntity cedeoutVirtualCompanyQuery);

    int insertCedeoutVirtualCompanyBatch(@Param("entities") List<CedeoutVirtualCompanyEntity> entities);
    /**
     * 修改虚拟合同再保公司关系
     *
     * @param tCedeoutVirtualCompany 虚拟合同再保公司关系
     * @return 结果
     */
    int updateCedeoutVirtualCompany(CedeoutVirtualCompanyEntity tCedeoutVirtualCompany);

    /**
     * 删除虚拟合同再保公司关系
     *
     * @param id 虚拟合同再保公司关系主键
     * @return 结果
     */
    int deleteCedeoutVirtualCompanyById(Long id);

    /**
     * 批量删除虚拟合同再保公司关系
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutVirtualCompanyByIds(Long[] ids);

    int deleteCedeoutVirtualCompanyByVirtualId(Long virtualId);
}
