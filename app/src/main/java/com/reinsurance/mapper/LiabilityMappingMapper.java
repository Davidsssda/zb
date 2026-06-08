package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.LiabilityMappingEntity;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.query.LiabilityMappingQuery;

/**
 * 再保责任映射Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface LiabilityMappingMapper 
{
    /**
     * 查询再保责任映射
     * 
     * @param id 再保责任映射主键
     * @return 再保责任映射
     */
    public LiabilityMappingEntity selectLiabilityMappingById(Long id);

    /**
     * 查询再保责任映射列表
     * 
     * @param liabilityMappingQuery 再保责任映射
     * @return 再保责任映射集合
     */
    List<LiabilityMappingEntity> selectLiabilityMappingList(LiabilityMappingQuery liabilityMappingQuery);

    /**
     * 新增再保责任映射
     * 
     * @param liabilityMapping 再保责任映射
     * @return 结果
     */
    public int insertLiabilityMapping(LiabilityMappingEntity liabilityMapping);

    /**
     * 修改再保责任映射
     * 
     * @param liabilityMapping 再保责任映射
     * @return 结果
     */
    public int updateLiabilityMapping(LiabilityMappingEntity liabilityMapping);

    /**
     * 删除再保责任映射
     * 
     * @param id 再保责任映射主键
     * @return 结果
     */
    public int deleteLiabilityMappingById(Long id);

    /**
     * 批量删除再保责任映射
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteLiabilityMappingByIds(Long[] ids);

    /**
     * 查询再保责任映射列表
     *
     * @param riskCode 险种编码
     * @return 再保责任映射集合
     */
    default List<LiabilityMappingEntity> selectLiabilityMappingByRiskCodeAndRsLiabilityCode(String riskCode, String rsLiabilityCode) {
        LiabilityMappingQuery liabilityMappingQuery = new LiabilityMappingQuery();
        liabilityMappingQuery.setRiskCode(riskCode);
        liabilityMappingQuery.setRsLiabilityCode(rsLiabilityCode);
        liabilityMappingQuery.setStatus(BasicDataEnums.Status.STATUS_0.getCode());
        return selectLiabilityMappingList(liabilityMappingQuery);
    }

}
