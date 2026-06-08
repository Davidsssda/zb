package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutContractTrackEntity;
import com.reinsurance.query.CedeoutContractTrackQuery;

/**
 * 再保合同轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
public interface CedeoutContractTrackMapper 
{
    /**
     * 查询再保合同轨迹
     * 
     * @param trackId 再保合同轨迹主键
     * @return 再保合同轨迹
     */
    public CedeoutContractTrackEntity selectCedeoutContractTrackByTrackId(Long trackId);

    /**
     * 查询再保合同轨迹列表
     * 
     * @param cedeoutContractTrackQuery 再保合同轨迹
     * @return 再保合同轨迹集合
     */
    public List<CedeoutContractTrackEntity> selectCedeoutContractTrackList(CedeoutContractTrackQuery cedeoutContractTrackQuery);

    /**
     * 新增再保合同轨迹
     * 
     * @param cedeoutContractTrack 再保合同轨迹
     * @return 结果
     */
    public int insertCedeoutContractTrack(CedeoutContractTrackEntity tCedeoutContractTrack);

    /**
     * 修改再保合同轨迹
     * 
     * @param cedeoutContractTrack 再保合同轨迹
     * @return 结果
     */
    public int updateCedeoutContractTrack(CedeoutContractTrackEntity tCedeoutContractTrack);

    /**
     * 删除再保合同轨迹
     * 
     * @param trackId 再保合同轨迹主键
     * @return 结果
     */
    public int deleteCedeoutContractTrackByTrackId(Long trackId);

    /**
     * 批量删除再保合同轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutContractTrackByTrackIds(Long[] trackIds);
}
