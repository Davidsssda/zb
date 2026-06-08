package com.reinsurance.service;

import java.util.List;

import com.reinsurance.dto.RiskConfigScheduleDTO;
import com.reinsurance.query.RiskConfigScheduleQuery;

/**
 * 险种配置进度Service接口
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
public interface IRiskConfigScheduleService 
{
    /**
     * 查询险种配置进度
     * 
     * @param id 险种配置进度主键
     * @return 险种配置进度
     */
    public RiskConfigScheduleDTO selectRiskConfigScheduleById(Long id);

    /**
     * 查询险种配置进度列表
     * 
     * @param riskConfigScheduleQuery 险种配置进度
     * @return 险种配置进度集合
     */
    public List<RiskConfigScheduleDTO> selectRiskConfigScheduleList(RiskConfigScheduleQuery riskConfigScheduleQuery);

    /**
     * 新增险种配置进度
     * 
     * @param riskConfigScheduleDTO 险种配置进度
     * @return 结果
     */
    public int insertRiskConfigSchedule(RiskConfigScheduleDTO riskConfigScheduleDTO);

    /**
     * 修改险种配置进度
     * 
     * @param riskConfigScheduleDTO 险种配置进度
     * @return 结果
     */
    public int updateRiskConfigSchedule(RiskConfigScheduleDTO riskConfigScheduleDTO);

    /**
     * 批量删除险种配置进度
     * 
     * @param ids 需要删除的险种配置进度主键集合
     * @return 结果
     */
    public int deleteRiskConfigScheduleByIds(Long[] ids);

    /**
     * 删除险种配置进度信息
     * 
     * @param id 险种配置进度主键
     * @return 结果
     */
    public int deleteRiskConfigScheduleById(Long id);
}
