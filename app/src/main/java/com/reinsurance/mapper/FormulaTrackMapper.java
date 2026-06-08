package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.FormulaTrackEntity;
import com.reinsurance.query.FormulaTrackQuery;

/**
 * 计算公式轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface FormulaTrackMapper 
{
    /**
     * 查询计算公式轨迹
     * 
     * @param trackId 计算公式轨迹主键
     * @return 计算公式轨迹
     */
    public FormulaTrackEntity selectFormulaTrackByTrackId(Long trackId);

    /**
     * 查询计算公式轨迹列表
     * 
     * @param formulaTrackQuery 计算公式轨迹
     * @return 计算公式轨迹集合
     */
    public List<FormulaTrackEntity> selectFormulaTrackList(FormulaTrackQuery formulaTrackQuery);

    /**
     * 新增计算公式轨迹
     * 
     * @param formulaTrack 计算公式轨迹
     * @return 结果
     */
    public int insertFormulaTrack(FormulaTrackEntity formulaTrack);

    /**
     * 修改计算公式轨迹
     * 
     * @param formulaTrack 计算公式轨迹
     * @return 结果
     */
    public int updateFormulaTrack(FormulaTrackEntity formulaTrack);

    /**
     * 删除计算公式轨迹
     * 
     * @param trackId 计算公式轨迹主键
     * @return 结果
     */
    public int deleteFormulaTrackByTrackId(Long trackId);

    /**
     * 批量删除计算公式轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFormulaTrackByTrackIds(Long[] trackIds);
}
