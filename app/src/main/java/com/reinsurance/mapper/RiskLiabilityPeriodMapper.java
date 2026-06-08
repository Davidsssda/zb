package com.reinsurance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.reinsurance.domain.RiskLiabilityPeriodEntity;
import com.reinsurance.query.RiskLiabilityPeriodQuery;

/**
 * 险种责任保险期间关系Mapper接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface RiskLiabilityPeriodMapper {
    /**
     * 查询险种责任保险期间关系
     *
     * @param id 险种责任保险期间关系主键
     * @return 险种责任保险期间关系
     */
    RiskLiabilityPeriodEntity selectRiskLiabilityPeriodById(Long id);

    /**
     * 查询险种责任保险期间关系列表
     *
     * @param riskLiabilityPeriodQuery 险种责任保险期间关系
     * @return 险种责任保险期间关系集合
     */
    List<RiskLiabilityPeriodEntity> selectRiskLiabilityPeriodList(RiskLiabilityPeriodQuery riskLiabilityPeriodQuery);

    /**
     * 新增险种责任保险期间关系
     *
     * @param riskLiabilityPeriodEntity 险种责任保险期间关系
     * @return 结果
     */
    int insertRiskLiabilityPeriod(RiskLiabilityPeriodEntity riskLiabilityPeriodEntity);
    
    /**
     * 批量插入险种责任保险期间关系
     * @param riskLiabilityPeriodList
     * @return
     */
    int batchInsertRiskLiabilityPeriod(List<RiskLiabilityPeriodEntity> riskLiabilityPeriodList);

    /**
     * 修改险种责任保险期间关系
     *
     * @param riskLiabilityPeriodEntity 险种责任保险期间关系
     * @return 结果
     */
    int updateRiskLiabilityPeriod(RiskLiabilityPeriodEntity riskLiabilityPeriodEntity);

    /**
     * 删除险种责任保险期间关系
     *
     * @param id 险种责任保险期间关系主键
     * @return 结果
     */
    int deleteRiskLiabilityPeriodById(Long id);

    /**
     * 批量删除险种责任保险期间关系
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteRiskLiabilityPeriodByIds(Long[] ids);
    
    /**
     * 批量删除险种责任保险期间关系
     *
     * @param riskCode 险种编码
     * @param liabilityCode	再保责任编码
     * @return 结果
     */
    int deleteRiskLiabilityPeriods(@Param("riskCode")String riskCode, @Param("liabilityCode")String liabilityCode);
}
