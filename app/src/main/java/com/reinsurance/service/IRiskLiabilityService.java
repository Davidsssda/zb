package com.reinsurance.service;

import java.util.List;
import java.util.Map;

import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.reinsurance.dto.LiabilityMappingDTO;
import com.reinsurance.dto.LiabilityMappingTrackDTO;
import com.reinsurance.dto.RiskLiabilityDTO;
import com.reinsurance.dto.RiskLiabilityTrackDTO;
import com.reinsurance.dto.LiabilityMappingApplyDTO;
import com.reinsurance.dto.RiskLiabilityApplyDTO;
import com.reinsurance.query.LiabilityMappingApplyQuery;
import com.reinsurance.query.LiabilityMappingQuery;
import com.reinsurance.query.LiabilityMappingTrackQuery;
import com.reinsurance.query.RiskLiabilityApplyQuery;
import com.reinsurance.query.RiskLiabilityQuery;
import com.reinsurance.query.RiskLiabilityTrackQuery;

/**
 * 险种责任Service接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface IRiskLiabilityService 
{

    /**
     * 根据险种查询责任
     * @param riskCode 险种编码
     * @return
     */
    Map<String, List<SysDictData>> getLiabilityByRiskCodes(List<String> riskCode);

    /**
     * 根据险种查询核心
     * @param riskCode 险种编码
     * @return
     */
    Map<String, List<SysDictData>> getCoreLiabilityByRiskCodes(List<String> riskCode);

	/**
     * 查询险种责任
     * 
     * @param id 险种责任主键
     * @return 险种责任
     */
    public RiskLiabilityDTO selectRiskLiabilityById(Long id);

    /**
     * 查询险种责任列表
     * 
     * @param riskLiabilityQuery 险种责任
     * @return 险种责任集合
     */
    public List<RiskLiabilityDTO> selectRiskLiabilityList(RiskLiabilityQuery riskLiabilityQuery);
    
    /**
     * 查询险种责任列表
     * 
     * @param riskLiabilityQuery 险种责任
     * @return 险种责任集合
     */
    public Map<String, RiskLiabilityDTO> selectRiskLiabilityHash();

    /**
     * 新增险种责任
     * 
     * @param riskLiabilityDTO 险种责任
     * @return 结果
     */
    public int insertRiskLiability(RiskLiabilityDTO riskLiabilityDTO);

    /**
     * 修改险种责任
     * 
     * @param riskLiabilityDTO 险种责任
     * @return 结果
     */
    public int updateRiskLiability(RiskLiabilityDTO riskLiabilityDTO);

    /**
     * 批量删除险种责任
     * 
     * @param ids 需要删除的险种责任主键集合
     * @return 结果
     */
    public int deleteRiskLiabilityByIds(Long[] ids);

    /**
     * 删除险种责任信息
     * 
     * @param id 险种责任主键
     * @return 结果
     */
    public int deleteRiskLiabilityById(Long id);
    
    /**
     * 查询险种责任申请
     * 
     * @param id 险种责任申请主键
     * @return 险种责任申请
     */
    public RiskLiabilityApplyDTO selectRiskLiabilityApplyById(Long id);

    /**
     * 查询险种责任申请列表
     * 
     * @param riskLiabilityApplyQuery 险种责任申请
     * @return 险种责任申请集合
     */
    public List<RiskLiabilityApplyDTO> selectRiskLiabilityApplyList(RiskLiabilityApplyQuery riskLiabilityApplyQuery);

    /**
     * 新增险种责任申请
     * 
     * @param riskLiabilityApplyDTO 险种责任申请
     * @return 结果
     */
    public int insertRiskLiabilityApply(RiskLiabilityApplyDTO riskLiabilityApplyDTO);

    /**
     * 修改险种责任申请
     * 
     * @param riskLiabilityApplyDTO 险种责任申请
     * @return 结果
     */
    public int updateRiskLiabilityApply(RiskLiabilityApplyDTO riskLiabilityApplyDTO);

    /**
     * 批量删除险种责任申请
     * 
     * @param ids 需要删除的险种责任申请主键集合
     * @return 结果
     */
    public int deleteRiskLiabilityApplyByIds(Long[] ids);

    /**
     * 删除险种责任申请信息
     * 
     * @param id 险种责任申请主键
     * @return 结果
     */
    public int deleteRiskLiabilityApplyById(Long id);
    
    /**
     * 查询险种责任轨迹
     * 
     * @param trackId 险种责任轨迹主键
     * @return 险种责任轨迹
     */
    public RiskLiabilityTrackDTO selectRiskLiabilityTrackByTrackId(Long trackId);

    /**
     * 查询险种责任轨迹列表
     * 
     * @param riskLiabilityTrackQuery 险种责任轨迹
     * @return 险种责任轨迹集合
     */
    public List<RiskLiabilityTrackDTO> selectRiskLiabilityTrackList(RiskLiabilityTrackQuery riskLiabilityTrackQuery);

    /**
     * 新增险种责任轨迹
     * 
     * @param riskLiabilityTrackDTO 险种责任轨迹
     * @return 结果
     */
    public int insertRiskLiabilityTrack(RiskLiabilityTrackDTO riskLiabilityTrackDTO);

    /**
     * 修改险种责任轨迹
     * 
     * @param riskLiabilityTrackDTO 险种责任轨迹
     * @return 结果
     */
    public int updateRiskLiabilityTrack(RiskLiabilityTrackDTO riskLiabilityTrackDTO);

    /**
     * 批量删除险种责任轨迹
     * 
     * @param trackIds 需要删除的险种责任轨迹主键集合
     * @return 结果
     */
    public int deleteRiskLiabilityTrackByTrackIds(Long[] trackIds);

    /**
     * 删除险种责任轨迹信息
     * 
     * @param trackId 险种责任轨迹主键
     * @return 结果
     */
    public int deleteRiskLiabilityTrackByTrackId(Long trackId);
    
    /**
     * 查询再保责任映射申请
     * 
     * @param id 再保责任映射申请主键
     * @return 再保责任映射申请
     */
    public LiabilityMappingApplyDTO selectLiabilityMappingApplyById(Long id);

    /**
     * 查询再保责任映射申请列表
     * 
     * @param liabilityMappingApplyQuery 再保责任映射申请
     * @return 再保责任映射申请集合
     */
    public List<LiabilityMappingApplyDTO> selectLiabilityMappingApplyList(LiabilityMappingApplyQuery liabilityMappingApplyQuery);

    /**
     * 新增再保责任映射申请
     * 
     * @param liabilityMappingApplyDTO 再保责任映射申请
     * @return 结果
     */
    public int insertLiabilityMappingApply(LiabilityMappingApplyDTO liabilityMappingApplyDTO);

    /**
     * 修改再保责任映射申请
     * 
     * @param liabilityMappingApplyDTO 再保责任映射申请
     * @return 结果
     */
    public int updateLiabilityMappingApply(LiabilityMappingApplyDTO liabilityMappingApplyDTO);

    /**
     * 批量删除再保责任映射申请
     * 
     * @param ids 需要删除的再保责任映射申请主键集合
     * @return 结果
     */
    public int deleteLiabilityMappingApplyByIds(Long[] ids);

    /**
     * 删除再保责任映射申请信息
     * 
     * @param id 再保责任映射申请主键
     * @return 结果
     */
    public int deleteLiabilityMappingApplyById(Long id);
    
    /**
     * 查询再保责任映射
     * 
     * @param id 再保责任映射主键
     * @return 再保责任映射
     */
    public LiabilityMappingDTO selectLiabilityMappingById(Long id);

    /**
     * 查询再保责任映射列表
     * 
     * @param liabilityMappingQuery 再保责任映射
     * @return 再保责任映射集合
     */
    public List<LiabilityMappingDTO> selectLiabilityMappingList(LiabilityMappingQuery liabilityMappingQuery);

    /**
     * 新增再保责任映射
     * 
     * @param liabilityMappingDTO 再保责任映射
     * @return 结果
     */
    public int insertLiabilityMapping(LiabilityMappingDTO liabilityMappingDTO);

    /**
     * 修改再保责任映射
     * 
     * @param liabilityMappingDTO 再保责任映射
     * @return 结果
     */
    public int updateLiabilityMapping(LiabilityMappingDTO liabilityMappingDTO);

    /**
     * 批量删除再保责任映射
     * 
     * @param ids 需要删除的再保责任映射主键集合
     * @return 结果
     */
    public int deleteLiabilityMappingByIds(Long[] ids);

    /**
     * 删除再保责任映射信息
     * 
     * @param id 再保责任映射主键
     * @return 结果
     */
    public int deleteLiabilityMappingById(Long id);
    
    /**
     * 查询再保责任映射轨迹
     * 
     * @param trackId 再保责任映射轨迹主键
     * @return 再保责任映射轨迹
     */
    public LiabilityMappingTrackDTO selectLiabilityMappingTrackByTrackId(Long trackId);

    /**
     * 查询再保责任映射轨迹列表
     * 
     * @param liabilityMappingTrackQuery 再保责任映射轨迹
     * @return 再保责任映射轨迹集合
     */
    public List<LiabilityMappingTrackDTO> selectLiabilityMappingTrackList(LiabilityMappingTrackQuery liabilityMappingTrackQuery);

    /**
     * 新增再保责任映射轨迹
     * 
     * @param liabilityMappingTrackDTO 再保责任映射轨迹
     * @return 结果
     */
    public int insertLiabilityMappingTrack(LiabilityMappingTrackDTO liabilityMappingTrackDTO);

    /**
     * 修改再保责任映射轨迹
     * 
     * @param liabilityMappingTrackDTO 再保责任映射轨迹
     * @return 结果
     */
    public int updateLiabilityMappingTrack(LiabilityMappingTrackDTO liabilityMappingTrackDTO);

    /**
     * 批量删除再保责任映射轨迹
     * 
     * @param trackIds 需要删除的再保责任映射轨迹主键集合
     * @return 结果
     */
    public int deleteLiabilityMappingTrackByTrackIds(Long[] trackIds);

    /**
     * 删除再保责任映射轨迹信息
     * 
     * @param trackId 再保责任映射轨迹主键
     * @return 结果
     */
    public int deleteLiabilityMappingTrackByTrackId(Long trackId);

}
