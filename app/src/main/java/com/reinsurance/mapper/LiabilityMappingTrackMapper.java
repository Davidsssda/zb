package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.LiabilityMappingTrackEntity;
import com.reinsurance.query.LiabilityMappingTrackQuery;

/**
 * 再保责任映射轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface LiabilityMappingTrackMapper 
{
    /**
     * 查询再保责任映射轨迹
     * 
     * @param trackId 再保责任映射轨迹主键
     * @return 再保责任映射轨迹
     */
    public LiabilityMappingTrackEntity selectLiabilityMappingTrackByTrackId(Long trackId);

    /**
     * 查询再保责任映射轨迹列表
     * 
     * @param liabilityMappingTrackQuery 再保责任映射轨迹
     * @return 再保责任映射轨迹集合
     */
    public List<LiabilityMappingTrackEntity> selectLiabilityMappingTrackList(LiabilityMappingTrackQuery liabilityMappingTrackQuery);

    /**
     * 新增再保责任映射轨迹
     * 
     * @param liabilityMappingTrack 再保责任映射轨迹
     * @return 结果
     */
    public int insertLiabilityMappingTrack(LiabilityMappingTrackEntity liabilityMappingTrack);

    /**
     * 修改再保责任映射轨迹
     * 
     * @param liabilityMappingTrack 再保责任映射轨迹
     * @return 结果
     */
    public int updateLiabilityMappingTrack(LiabilityMappingTrackEntity liabilityMappingTrack);

    /**
     * 删除再保责任映射轨迹
     * 
     * @param trackId 再保责任映射轨迹主键
     * @return 结果
     */
    public int deleteLiabilityMappingTrackByTrackId(Long trackId);

    /**
     * 批量删除再保责任映射轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteLiabilityMappingTrackByTrackIds(Long[] trackIds);
}
