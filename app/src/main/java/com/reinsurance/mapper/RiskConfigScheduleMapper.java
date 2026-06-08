package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.RiskConfigScheduleEntity;
import com.reinsurance.query.RiskConfigScheduleQuery;

/**
 * 险种配置进度Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
public interface RiskConfigScheduleMapper 
{
    /**
     * 查询险种配置进度
     * 
     * @param id 险种配置进度主键
     * @return 险种配置进度
     */
    public RiskConfigScheduleEntity selectRiskConfigScheduleById(Long id);

    /**
     * 查询险种配置进度列表
     * 
     * @param riskConfigScheduleQuery 险种配置进度
     * @return 险种配置进度集合
     */
    public List<RiskConfigScheduleEntity> selectRiskConfigScheduleList(RiskConfigScheduleQuery riskConfigScheduleQuery);

    /**
     * 新增险种配置进度
     * 
     * @param riskConfigSchedule 险种配置进度
     * @return 结果
     */
    public int insertRiskConfigSchedule(RiskConfigScheduleEntity riskConfigSchedule);

    /**
     * 修改险种配置进度
     * 
     * @param riskConfigSchedule 险种配置进度
     * @return 结果
     */
    public int updateRiskConfigSchedule(RiskConfigScheduleEntity riskConfigSchedule);

    /**
     * 删除险种配置进度
     * 
     * @param id 险种配置进度主键
     * @return 结果
     */
    public int deleteRiskConfigScheduleById(Long id);

    /**
     * 批量删除险种配置进度
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRiskConfigScheduleByIds(Long[] ids);
}
