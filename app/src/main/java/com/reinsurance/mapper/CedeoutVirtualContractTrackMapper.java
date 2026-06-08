package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutVirtualContractTrackEntity;
import com.reinsurance.query.CedeoutVirtualContractTrackQuery;

/**
 * 虚拟合同轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutVirtualContractTrackMapper 
{
    /**
     * 查询虚拟合同轨迹
     * 
     * @param trackId 虚拟合同轨迹主键
     * @return 虚拟合同轨迹
     */
    public CedeoutVirtualContractTrackEntity selectCedeoutVirtualContractTrackByTrackId(Long trackId);

    /**
     * 查询虚拟合同轨迹列表
     * 
     * @param cedeoutVirtualContractTrackQuery 虚拟合同轨迹
     * @return 虚拟合同轨迹集合
     */
    public List<CedeoutVirtualContractTrackEntity> selectCedeoutVirtualContractTrackList(CedeoutVirtualContractTrackQuery cedeoutVirtualContractTrackQuery);

    /**
     * 新增虚拟合同轨迹
     * 
     * @param cedeoutVirtualContractTrack 虚拟合同轨迹
     * @return 结果
     */
    public int insertCedeoutVirtualContractTrack(CedeoutVirtualContractTrackEntity cedeoutVirtualContractTrack);

    /**
     * 修改虚拟合同轨迹
     * 
     * @param cedeoutVirtualContractTrack 虚拟合同轨迹
     * @return 结果
     */
    public int updateCedeoutVirtualContractTrack(CedeoutVirtualContractTrackEntity cedeoutVirtualContractTrack);

    /**
     * 删除虚拟合同轨迹
     * 
     * @param trackId 虚拟合同轨迹主键
     * @return 结果
     */
    public int deleteCedeoutVirtualContractTrackByTrackId(Long trackId);

    /**
     * 批量删除虚拟合同轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutVirtualContractTrackByTrackIds(Long[] trackIds);
}
