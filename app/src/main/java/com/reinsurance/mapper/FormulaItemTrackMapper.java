package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.FormulaItemTrackEntity;
import com.reinsurance.query.FormulaItemTrackQuery;

/**
 * 公式项轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface FormulaItemTrackMapper 
{
    /**
     * 查询公式项轨迹
     * 
     * @param trackId 公式项轨迹主键
     * @return 公式项轨迹
     */
    public FormulaItemTrackEntity selectFormulaItemTrackByTrackId(Long trackId);

    /**
     * 查询公式项轨迹列表
     * 
     * @param formulaItemTrackQuery 公式项轨迹
     * @return 公式项轨迹集合
     */
    public List<FormulaItemTrackEntity> selectFormulaItemTrackList(FormulaItemTrackQuery formulaItemTrackQuery);

    /**
     * 新增公式项轨迹
     * 
     * @param formulaItemTrack 公式项轨迹
     * @return 结果
     */
    public int insertFormulaItemTrack(FormulaItemTrackEntity formulaItemTrack);

    /**
     * 修改公式项轨迹
     * 
     * @param formulaItemTrack 公式项轨迹
     * @return 结果
     */
    public int updateFormulaItemTrack(FormulaItemTrackEntity formulaItemTrack);

    /**
     * 删除公式项轨迹
     * 
     * @param trackId 公式项轨迹主键
     * @return 结果
     */
    public int deleteFormulaItemTrackByTrackId(Long trackId);

    /**
     * 批量删除公式项轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFormulaItemTrackByTrackIds(Long[] trackIds);
}
