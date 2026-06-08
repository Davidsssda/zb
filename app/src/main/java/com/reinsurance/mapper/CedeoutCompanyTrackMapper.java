package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutCompanyTrackEntity;
import com.reinsurance.query.CedeoutCompanyTrackQuery;

/**
 * 再保公司轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
public interface CedeoutCompanyTrackMapper 
{
    /**
     * 查询再保公司轨迹
     * 
     * @param trackId 再保公司轨迹主键
     * @return 再保公司轨迹
     */
    public CedeoutCompanyTrackEntity selectCedeoutCompanyTrackByTrackId(Long trackId);

    /**
     * 查询再保公司轨迹列表
     * 
     * @param cedeoutCompanyTrackQuery 再保公司轨迹
     * @return 再保公司轨迹集合
     */
    public List<CedeoutCompanyTrackEntity> selectCedeoutCompanyTrackList(CedeoutCompanyTrackQuery cedeoutCompanyTrackQuery);

    /**
     * 新增再保公司轨迹
     * 
     * @param cedeoutCompanyTrack 再保公司轨迹
     * @return 结果
     */
    public int insertCedeoutCompanyTrack(CedeoutCompanyTrackEntity cedeoutCompanyTrack);

    /**
     * 修改再保公司轨迹
     * 
     * @param cedeoutCompanyTrack 再保公司轨迹
     * @return 结果
     */
    public int updateCedeoutCompanyTrack(CedeoutCompanyTrackEntity cedeoutCompanyTrack);

    /**
     * 删除再保公司轨迹
     * 
     * @param trackId 再保公司轨迹主键
     * @return 结果
     */
    public int deleteCedeoutCompanyTrackByTrackId(Long trackId);

    /**
     * 批量删除再保公司轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutCompanyTrackByTrackIds(Long[] trackIds);
}
