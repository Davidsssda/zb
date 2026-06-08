package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutVirtualCompanyTrackEntity;
import com.reinsurance.query.CedeoutVirtualCompanyTrackQuery;

/**
 * 虚拟合同再保公司关系轨迹Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutVirtualCompanyTrackMapper 
{
    /**
     * 查询虚拟合同再保公司关系轨迹
     * 
     * @param trackId 虚拟合同再保公司关系轨迹主键
     * @return 虚拟合同再保公司关系轨迹
     */
    public CedeoutVirtualCompanyTrackEntity selectCedeoutVirtualCompanyTrackByTrackId(Long trackId);

    /**
     * 查询虚拟合同再保公司关系轨迹列表
     * 
     * @param cedeoutVirtualCompanyTrackQuery 虚拟合同再保公司关系轨迹
     * @return 虚拟合同再保公司关系轨迹集合
     */
    public List<CedeoutVirtualCompanyTrackEntity> selectCedeoutVirtualCompanyTrackList(CedeoutVirtualCompanyTrackQuery cedeoutVirtualCompanyTrackQuery);

    /**
     * 新增虚拟合同再保公司关系轨迹
     * 
     * @param cedeoutVirtualCompanyTrack 虚拟合同再保公司关系轨迹
     * @return 结果
     */
    public int insertCedeoutVirtualCompanyTrack(CedeoutVirtualCompanyTrackEntity cedeoutVirtualCompanyTrack);

    /**
     * 修改虚拟合同再保公司关系轨迹
     * 
     * @param cedeoutVirtualCompanyTrack 虚拟合同再保公司关系轨迹
     * @return 结果
     */
    public int updateCedeoutVirtualCompanyTrack(CedeoutVirtualCompanyTrackEntity cedeoutVirtualCompanyTrack);

    /**
     * 删除虚拟合同再保公司关系轨迹
     * 
     * @param trackId 虚拟合同再保公司关系轨迹主键
     * @return 结果
     */
    public int deleteCedeoutVirtualCompanyTrackByTrackId(Long trackId);

    /**
     * 批量删除虚拟合同再保公司关系轨迹
     * 
     * @param trackIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutVirtualCompanyTrackByTrackIds(Long[] trackIds);
}
