package com.reinsurance.service;

import java.util.List;
import java.util.Map;

import com.reinsurance.dto.CedeoutLiabilityApplyDTO;
import com.reinsurance.dto.CedeoutLiabilityDTO;
import com.reinsurance.dto.CedeoutLiabilityTrackDTO;
import com.reinsurance.query.CedeoutLiabilityApplyQuery;
import com.reinsurance.query.CedeoutLiabilityQuery;
import com.reinsurance.query.CedeoutLiabilityTrackQuery;

/**
 * 分保责任Service接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface ICedeoutLiabilityService 
{
	/**
     * 查询分保责任
     * 
     * @param id 分保责任主键
     * @return 分保责任
     */
    public CedeoutLiabilityDTO selectCedeoutLiabilityById(Long id);

    /**
     * 查询分保责任列表
     * 
     * @param cedeoutLiabilityQuery 分保责任
     * @return 分保责任集合
     */
    public List<CedeoutLiabilityDTO> selectCedeoutLiabilityList(CedeoutLiabilityQuery cedeoutLiabilityQuery);
    
    
    /**
     * 查询分保责任列表
     * 
     * @param cedeoutLiabilityQuery 分保责任
     * @return 分保责任集合
     */
    public Map<String, CedeoutLiabilityDTO> selectCedeoutLiabilityHash();

    /**
     * 新增分保责任
     * 
     * @param cedeoutLiabilityDTO 分保责任
     * @return 结果
     */
    public int insertCedeoutLiability(CedeoutLiabilityDTO cedeoutLiabilityDTO);

    /**
     * 修改分保责任
     * 
     * @param cedeoutLiabilityDTO 分保责任
     * @return 结果
     */
    public int updateCedeoutLiability(CedeoutLiabilityDTO cedeoutLiabilityDTO);

    /**
     * 批量删除分保责任
     * 
     * @param ids 需要删除的分保责任主键集合
     * @return 结果
     */
    public int deleteCedeoutLiabilityByIds(Long[] ids);

    /**
     * 删除分保责任信息
     * 
     * @param id 分保责任主键
     * @return 结果
     */
    public int deleteCedeoutLiabilityById(Long id);
    
    /**
     * 查询分保责任申请
     * 
     * @param id 分保责任申请主键
     * @return 分保责任申请
     */
    public CedeoutLiabilityApplyDTO selectCedeoutLiabilityApplyById(Long id);

    /**
     * 查询分保责任申请列表
     * 
     * @param cedeoutLiabilityApplyQuery 分保责任申请
     * @return 分保责任申请集合
     */
    public List<CedeoutLiabilityApplyDTO> selectCedeoutLiabilityApplyList(CedeoutLiabilityApplyQuery cedeoutLiabilityApplyQuery);

    /**
     * 新增分保责任申请
     * 
     * @param cedeoutLiabilityApplyDTO 分保责任申请
     * @return 结果
     */
    public int insertCedeoutLiabilityApply(CedeoutLiabilityApplyDTO cedeoutLiabilityApplyDTO);

    /**
     * 修改分保责任申请
     * 
     * @param cedeoutLiabilityApplyDTO 分保责任申请
     * @return 结果
     */
    public int updateCedeoutLiabilityApply(CedeoutLiabilityApplyDTO cedeoutLiabilityApplyDTO);

    /**
     * 批量删除分保责任申请
     * 
     * @param ids 需要删除的分保责任申请主键集合
     * @return 结果
     */
    public int deleteCedeoutLiabilityApplyByIds(Long[] ids);

    /**
     * 删除分保责任申请信息
     * 
     * @param id 分保责任申请主键
     * @return 结果
     */
    public int deleteCedeoutLiabilityApplyById(Long id);
    
    /**
     * 查询分保责任轨迹
     * 
     * @param trackId 分保责任轨迹主键
     * @return 分保责任轨迹
     */
    public CedeoutLiabilityTrackDTO selectCedeoutLiabilityTrackByTrackId(Long trackId);

    /**
     * 查询分保责任轨迹列表
     * 
     * @param cedeoutLiabilityTrackQuery 分保责任轨迹
     * @return 分保责任轨迹集合
     */
    public List<CedeoutLiabilityTrackDTO> selectCedeoutLiabilityTrackList(CedeoutLiabilityTrackQuery cedeoutLiabilityTrackQuery);

    /**
     * 新增分保责任轨迹
     * 
     * @param cedeoutLiabilityTrackDTO 分保责任轨迹
     * @return 结果
     */
    public int insertCedeoutLiabilityTrack(CedeoutLiabilityTrackDTO cedeoutLiabilityTrackDTO);

    /**
     * 修改分保责任轨迹
     * 
     * @param cedeoutLiabilityTrackDTO 分保责任轨迹
     * @return 结果
     */
    public int updateCedeoutLiabilityTrack(CedeoutLiabilityTrackDTO cedeoutLiabilityTrackDTO);

    /**
     * 批量删除分保责任轨迹
     * 
     * @param trackIds 需要删除的分保责任轨迹主键集合
     * @return 结果
     */
    public int deleteCedeoutLiabilityTrackByTrackIds(Long[] trackIds);

    /**
     * 删除分保责任轨迹信息
     * 
     * @param trackId 分保责任轨迹主键
     * @return 结果
     */
    public int deleteCedeoutLiabilityTrackByTrackId(Long trackId);
}
