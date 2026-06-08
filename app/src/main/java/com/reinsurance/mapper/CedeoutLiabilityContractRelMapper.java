package com.reinsurance.mapper;

import java.util.List;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.reinsurance.domain.CedeoutLiabilityContractRelEntity;
import com.reinsurance.query.CedeoutLiabilityContractRelQuery;

/**
 * 再保责任与合同关联关系Mapper接口
 *
 * @author admin
 * @date 2024-09-23
 */
@DataSource(DataSourceType.MASTER)
public interface CedeoutLiabilityContractRelMapper {
    /**
     * 查询再保责任与合同关联关系
     *
     * @param id 再保责任与合同关联关系主键
     * @return 再保责任与合同关联关系
     */
    CedeoutLiabilityContractRelEntity selectCedeoutLiabilityContractRelById(Long id);

    /**
     * 查询再保责任与合同关联关系列表
     *
     * @param cedeoutLiabilityContractRelQuery 再保责任与合同关联关系
     * @return 再保责任与合同关联关系集合
     */
    List<CedeoutLiabilityContractRelEntity> selectCedeoutLiabilityContractRelList(CedeoutLiabilityContractRelQuery cedeoutLiabilityContractRelQuery);

    /**
     * 新增再保责任与合同关联关系
     *
     * @param cedeoutLiabilityContractRelEntity 再保责任与合同关联关系
     * @return 结果
     */
    int insertCedeoutLiabilityContractRel(CedeoutLiabilityContractRelEntity cedeoutLiabilityContractRelEntity);

    /**
     * 修改再保责任与合同关联关系
     *
     * @param cedeoutLiabilityContractRelEntity 再保责任与合同关联关系
     * @return 结果
     */
    int updateCedeoutLiabilityContractRel(CedeoutLiabilityContractRelEntity cedeoutLiabilityContractRelEntity);

    /**
     * 删除再保责任与合同关联关系
     *
     * @param id 再保责任与合同关联关系主键
     * @return 结果
     */
    int deleteCedeoutLiabilityContractRelById(Long id);

    /**
     * 批量删除再保责任与合同关联关系
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutLiabilityContractRelByIds(Long[] ids);

    /**
     * 删除再保责任与合同关联关系
     *
     * @param programmeCode 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutLiabilityContractRelByProgrammeCode(String programmeCode);
}
