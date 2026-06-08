package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutProgrammeLiabilityTrackEntity;
import com.reinsurance.query.CedeoutProgrammeLiabilityTrackQuery;

/**
 * 再保分出方案责任轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutProgrammeLiabilityTrackMapper 
{
    /**
     * 查询再保分出方案责任轨迹
     * 
     * @param trackId 再保分出方案责任轨迹主键
     * @return 再保分出方案责任轨迹
     */
    public CedeoutProgrammeLiabilityTrackEntity selectCedeoutProgrammeLiabilityTrackByTrackId(Long trackId);

    /**
     * 查询再保分出方案责任轨迹列表
     * 
     * @param cedeoutProgrammeLiabilityTrackQuery 再保分出方案责任轨迹
     * @return 再保分出方案责任轨迹集合
     */
    public List<CedeoutProgrammeLiabilityTrackEntity> selectCedeoutProgrammeLiabilityTrackList(CedeoutProgrammeLiabilityTrackQuery cedeoutProgrammeLiabilityTrackQuery);

    /**
     * 新增再保分出方案责任轨迹
     * 
     * @param cedeoutProgrammeLiabilityTrack 再保分出方案责任轨迹
     * @return 结果
     */
    public int insertCedeoutProgrammeLiabilityTrack(CedeoutProgrammeLiabilityTrackEntity cedeoutProgrammeLiabilityTrack);

    /**
     * 修改再保分出方案责任轨迹
     * 
     * @param cedeoutProgrammeLiabilityTrack 再保分出方案责任轨迹
     * @return 结果
     */
    public int updateCedeoutProgrammeLiabilityTrack(CedeoutProgrammeLiabilityTrackEntity cedeoutProgrammeLiabilityTrack);

    /**
     * 删除再保分出方案责任轨迹
     * 
     * @param trackId 再保分出方案责任轨迹主键
     * @return 结果
     */
    public int deleteCedeoutProgrammeLiabilityTrackByTrackId(Long trackId);

    /**
     * 批量删除再保分出方案责任轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutProgrammeLiabilityTrackByTrackIds(Long[] trackIds);
}
