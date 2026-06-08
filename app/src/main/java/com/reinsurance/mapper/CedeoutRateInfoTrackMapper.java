package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.CedeoutRateInfoTrackEntity;
import com.reinsurance.query.CedeoutRateInfoTrackQuery;

/**
 * 费率信息轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface CedeoutRateInfoTrackMapper 
{
    /**
     * 查询费率信息轨迹
     * 
     * @param trackId 费率信息轨迹主键
     * @return 费率信息轨迹
     */
    public CedeoutRateInfoTrackEntity selectCedeoutRateInfoTrackByTrackId(Long trackId);

    /**
     * 查询费率信息轨迹列表
     * 
     * @param cedeoutRateInfoTrackQuery 费率信息轨迹
     * @return 费率信息轨迹集合
     */
    public List<CedeoutRateInfoTrackEntity> selectCedeoutRateInfoTrackList(CedeoutRateInfoTrackQuery cedeoutRateInfoTrackQuery);

    /**
     * 新增费率信息轨迹
     * 
     * @param cedeoutRateInfoTrack 费率信息轨迹
     * @return 结果
     */
    public int insertCedeoutRateInfoTrack(CedeoutRateInfoTrackEntity cedeoutRateInfoTrack);

    /**
     * 修改费率信息轨迹
     * 
     * @param cedeoutRateInfoTrack 费率信息轨迹
     * @return 结果
     */
    public int updateCedeoutRateInfoTrack(CedeoutRateInfoTrackEntity cedeoutRateInfoTrack);

    /**
     * 删除费率信息轨迹
     * 
     * @param trackId 费率信息轨迹主键
     * @return 结果
     */
    public int deleteCedeoutRateInfoTrackByTrackId(Long trackId);

    /**
     * 批量删除费率信息轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutRateInfoTrackByTrackIds(Long[] trackIds);
}
