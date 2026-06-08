package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.RiskLiabilityApplyEntity;
import com.reinsurance.query.RiskLiabilityApplyQuery;

/**
 * 险种责任申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface RiskLiabilityApplyMapper 
{
    /**
     * 查询险种责任申请
     * 
     * @param id 险种责任申请主键
     * @return 险种责任申请
     */
    public RiskLiabilityApplyEntity selectRiskLiabilityApplyById(Long id);

    /**
     * 查询险种责任申请列表
     * 
     * @param riskLiabilityApplyQuery 险种责任申请
     * @return 险种责任申请集合
     */
    public List<RiskLiabilityApplyEntity> selectRiskLiabilityApplyList(RiskLiabilityApplyQuery riskLiabilityApplyQuery);

    /**
     * 新增险种责任申请
     * 
     * @param riskLiabilityApply 险种责任申请
     * @return 结果
     */
    public int insertRiskLiabilityApply(RiskLiabilityApplyEntity riskLiabilityApply);

    /**
     * 修改险种责任申请
     * 
     * @param riskLiabilityApply 险种责任申请
     * @return 结果
     */
    public int updateRiskLiabilityApply(RiskLiabilityApplyEntity riskLiabilityApply);

    /**
     * 删除险种责任申请
     * 
     * @param id 险种责任申请主键
     * @return 结果
     */
    public int deleteRiskLiabilityApplyById(Long id);

    /**
     * 批量删除险种责任申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRiskLiabilityApplyByIds(Long[] ids);
}
