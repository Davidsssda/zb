package com.reinsurance.mapper;

import java.util.List;

import cn.hutool.core.collection.CollectionUtil;
import com.reinsurance.domain.RiskLiabilityEntity;
import com.reinsurance.query.RiskLiabilityQuery;
import org.apache.ibatis.annotations.Param;

/**
 * 险种责任Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface RiskLiabilityMapper 
{
    /**
     * 查询险种责任
     * 
     * @param id 险种责任主键
     * @return 险种责任
     */
    public RiskLiabilityEntity selectRiskLiabilityById(Long id);

    /**
     * 查询险种责任
     *
     * @param ids 险种责任主键
     * @return 险种责任
     */
    public List<RiskLiabilityEntity> selectRiskLiabilityByIds(@Param("ids") List<Long> ids);

    /**
     * 查询险种责任列表
     * 
     * @param riskLiabilityQuery 险种责任
     * @return 险种责任集合
     */
    public List<RiskLiabilityEntity> selectRiskLiabilityList(RiskLiabilityQuery riskLiabilityQuery);

    /**
     * 新增险种责任
     * 
     * @param riskLiability 险种责任
     * @return 结果
     */
    public int insertRiskLiability(RiskLiabilityEntity riskLiability);

    /**
     * 修改险种责任
     * 
     * @param riskLiability 险种责任
     * @return 结果
     */
    public int updateRiskLiability(RiskLiabilityEntity riskLiability);

    /**
     * 删除险种责任
     * 
     * @param id 险种责任主键
     * @return 结果
     */
    public int deleteRiskLiabilityById(Long id);

    /**
     * 批量删除险种责任
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRiskLiabilityByIds(Long[] ids);

    /**
     * 根据编码查询险种责任
     * @param riskCodes 险种责任编码
     * @return 险种责任集合
     */
    List<RiskLiabilityEntity> selectRiskLiabilityByRiskCodes(@Param("riskCodes") List<String> riskCodes);

    /**
     * 查询险种的准备金类型
     * @return key：险种编码，value：准备金类型
     */
    List<RiskLiabilityEntity> selectRiskLiabilityReserveType();

    /**
     * 根据编码查询险种责任
     * @param riskCode 险种责任编码
     * @return 险种责任集合
     */
    default RiskLiabilityEntity selectRiskLiabilityByRiskCode(String riskCode) {
        RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
        riskLiabilityQuery.setRiskCode(riskCode);
        List<RiskLiabilityEntity> riskLiabilityEntities = selectRiskLiabilityList(riskLiabilityQuery);
        return CollectionUtil.isEmpty(riskLiabilityEntities) ? null : riskLiabilityEntities.get(0);
    }

}
