package com.reinsurance.service;

import java.math.BigDecimal;
import java.util.List;

import com.jd.lightning.common.core.domain.R;
import com.reinsurance.dto.*;
import com.reinsurance.query.FormulaApplyQuery;
import com.reinsurance.query.FormulaItemApplyQuery;
import com.reinsurance.query.FormulaItemQuery;
import com.reinsurance.query.FormulaItemTrackQuery;
import com.reinsurance.query.FormulaQuery;
import com.reinsurance.query.FormulaTrackQuery;
import com.reinsurance.query.LiabilityFormulaApplyQuery;
import com.reinsurance.query.LiabilityFormulaQuery;
import com.reinsurance.query.LiabilityFormulaTrackQuery;

/**
 * 计算公式Service接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface IFormulaService 
{
    /**
     * 查询计算公式
     * 
     * @param id 计算公式主键
     * @return 计算公式
     */
    public FormulaDTO selectFormulaById(Long id);

    /**
     * 查询计算公式列表
     * 
     * @param formulaQuery 计算公式
     * @return 计算公式集合
     */
    public List<FormulaDTO> selectFormulaList(FormulaQuery formulaQuery);

    /**
     * 新增计算公式
     * 
     * @param formulaDTO 计算公式
     * @return 结果
     */
    public int insertFormula(FormulaDTO formulaDTO);

    /**
     * 修改计算公式
     * 
     * @param formulaDTO 计算公式
     * @return 结果
     */
    public int updateFormula(FormulaDTO formulaDTO);

    /**
     * 批量删除计算公式
     * 
     * @param ids 需要删除的计算公式主键集合
     * @return 结果
     */
    public int deleteFormulaByIds(Long[] ids);

    /**
     * 删除计算公式信息
     * 
     * @param id 计算公式主键
     * @return 结果
     */
    public int deleteFormulaById(Long id);
    
    /**
     * 查询计算公式申请
     * 
     * @param id 计算公式申请主键
     * @return 计算公式申请
     */
    public FormulaApplyDTO selectFormulaApplyById(Long id);

    /**
     * 查询计算公式申请列表
     * 
     * @param formulaApplyQuery 计算公式申请
     * @return 计算公式申请集合
     */
    public List<FormulaApplyDTO> selectFormulaApplyList(FormulaApplyQuery formulaApplyQuery);

    /**
     * 新增计算公式申请
     * 
     * @param formulaApplyDTO 计算公式申请
     * @return 结果
     */
    public int insertFormulaApply(FormulaApplyDTO formulaApplyDTO);

    /**
     * 修改计算公式申请
     * 
     * @param formulaApplyDTO 计算公式申请
     * @return 结果
     */
    public int updateFormulaApply(FormulaApplyDTO formulaApplyDTO);

    /**
     * 批量删除计算公式申请
     * 
     * @param ids 需要删除的计算公式申请主键集合
     * @return 结果
     */
    public int deleteFormulaApplyByIds(Long[] ids);

    /**
     * 删除计算公式申请信息
     * 
     * @param id 计算公式申请主键
     * @return 结果
     */
    public int deleteFormulaApplyById(Long id);
    
    /**
     * 查询计算公式轨迹
     * 
     * @param trackId 计算公式轨迹主键
     * @return 计算公式轨迹
     */
    public FormulaTrackDTO selectFormulaTrackByTrackId(Long trackId);

    /**
     * 查询计算公式轨迹列表
     * 
     * @param formulaTrackQuery 计算公式轨迹
     * @return 计算公式轨迹集合
     */
    public List<FormulaTrackDTO> selectFormulaTrackList(FormulaTrackQuery formulaTrackQuery);

    /**
     * 新增计算公式轨迹
     * 
     * @param formulaTrackDTO 计算公式轨迹
     * @return 结果
     */
    public int insertFormulaTrack(FormulaTrackDTO formulaTrackDTO);

    /**
     * 修改计算公式轨迹
     * 
     * @param formulaTrackDTO 计算公式轨迹
     * @return 结果
     */
    public int updateFormulaTrack(FormulaTrackDTO formulaTrackDTO);

    /**
     * 批量删除计算公式轨迹
     * 
     * @param trackIds 需要删除的计算公式轨迹主键集合
     * @return 结果
     */
    public int deleteFormulaTrackByTrackIds(Long[] trackIds);

    /**
     * 删除计算公式轨迹信息
     * 
     * @param trackId 计算公式轨迹主键
     * @return 结果
     */
    public int deleteFormulaTrackByTrackId(Long trackId);
    
    /**
     * 查询公式项
     * 
     * @param id 公式项主键
     * @return 公式项
     */
    public FormulaItemDTO selectFormulaItemById(Long id);

    /**
     * 查询公式项列表
     * 
     * @param formulaItemQuery 公式项
     * @return 公式项集合
     */
    public List<FormulaItemDTO> selectFormulaItemList(FormulaItemQuery formulaItemQuery);

    /**
     * 新增公式项
     * 
     * @param formulaItemDTO 公式项
     * @return 结果
     */
    public int insertFormulaItem(FormulaItemDTO formulaItemDTO);

    /**
     * 修改公式项
     * 
     * @param formulaItemDTO 公式项
     * @return 结果
     */
    public int updateFormulaItem(FormulaItemDTO formulaItemDTO);

    /**
     * 批量删除公式项
     * 
     * @param ids 需要删除的公式项主键集合
     * @return 结果
     */
    public int deleteFormulaItemByIds(Long[] ids);

    /**
     * 删除公式项信息
     * 
     * @param id 公式项主键
     * @return 结果
     */
    public int deleteFormulaItemById(Long id);
    
    /**
     * 查询公式项申请
     * 
     * @param id 公式项申请主键
     * @return 公式项申请
     */
    public FormulaItemApplyDTO selectFormulaItemApplyById(Long id);

    /**
     * 查询公式项申请列表
     * 
     * @param formulaItemApplyQuery 公式项申请
     * @return 公式项申请集合
     */
    public List<FormulaItemApplyDTO> selectFormulaItemApplyList(FormulaItemApplyQuery formulaItemApplyQuery);

    /**
     * 新增公式项申请
     * 
     * @param formulaItemApplyDTO 公式项申请
     * @return 结果
     */
    public int insertFormulaItemApply(FormulaItemApplyDTO formulaItemApplyDTO);

    /**
     * 修改公式项申请
     * 
     * @param formulaItemApplyDTO 公式项申请
     * @return 结果
     */
    public int updateFormulaItemApply(FormulaItemApplyDTO formulaItemApplyDTO);

    /**
     * 批量删除公式项申请
     * 
     * @param ids 需要删除的公式项申请主键集合
     * @return 结果
     */
    public int deleteFormulaItemApplyByIds(Long[] ids);

    /**
     * 删除公式项申请信息
     * 
     * @param id 公式项申请主键
     * @return 结果
     */
    public int deleteFormulaItemApplyById(Long id);
    
    /**
     * 查询公式项轨迹
     * 
     * @param trackId 公式项轨迹主键
     * @return 公式项轨迹
     */
    public FormulaItemTrackDTO selectFormulaItemTrackByTrackId(Long trackId);

    /**
     * 查询公式项轨迹列表
     * 
     * @param formulaItemTrackQuery 公式项轨迹
     * @return 公式项轨迹集合
     */
    public List<FormulaItemTrackDTO> selectFormulaItemTrackList(FormulaItemTrackQuery formulaItemTrackQuery);

    /**
     * 新增公式项轨迹
     * 
     * @param formulaItemTrackDTO 公式项轨迹
     * @return 结果
     */
    public int insertFormulaItemTrack(FormulaItemTrackDTO formulaItemTrackDTO);

    /**
     * 修改公式项轨迹
     * 
     * @param formulaItemTrackDTO 公式项轨迹
     * @return 结果
     */
    public int updateFormulaItemTrack(FormulaItemTrackDTO formulaItemTrackDTO);

    /**
     * 批量删除公式项轨迹
     * 
     * @param trackIds 需要删除的公式项轨迹主键集合
     * @return 结果
     */
    public int deleteFormulaItemTrackByTrackIds(Long[] trackIds);

    /**
     * 删除公式项轨迹信息
     * 
     * @param trackId 公式项轨迹主键
     * @return 结果
     */
    public int deleteFormulaItemTrackByTrackId(Long trackId);
    
    /**
     * 查询险种公式
     * 
     * @param id 险种公式主键
     * @return 险种公式
     */
    public LiabilityFormulaDTO selectLiabilityFormulaById(Long id);

    /**
     * 查询险种公式列表
     * 
     * @param liabilityFormulaQuery 险种公式
     * @return 险种公式集合
     */
    public List<LiabilityFormulaDTO> selectLiabilityFormulaList(LiabilityFormulaQuery liabilityFormulaQuery);

    /**
     * 新增险种公式
     * 
     * @param liabilityFormulaDTO 险种公式
     * @return 结果
     */
    public int insertLiabilityFormula(LiabilityFormulaDTO liabilityFormulaDTO);

    /**
     * 修改险种公式
     * 
     * @param liabilityFormulaDTO 险种公式
     * @return 结果
     */
    public int updateLiabilityFormula(LiabilityFormulaDTO liabilityFormulaDTO);

    /**
     * 批量删除险种公式
     * 
     * @param ids 需要删除的险种公式主键集合
     * @return 结果
     */
    public int deleteLiabilityFormulaByIds(Long[] ids);

    /**
     * 删除险种公式信息
     * 
     * @param id 险种公式主键
     * @return 结果
     */
    public int deleteLiabilityFormulaById(Long id);
    
    
    /**
     * 查询险种公式申请
     * 
     * @param id 险种公式申请主键
     * @return 险种公式申请
     */
    public LiabilityFormulaApplyDTO selectLiabilityFormulaApplyById(Long id);

    /**
     * 查询险种公式申请列表
     * 
     * @param liabilityFormulaApplyQuery 险种公式申请
     * @return 险种公式申请集合
     */
    public List<LiabilityFormulaApplyDTO> selectLiabilityFormulaApplyList(LiabilityFormulaApplyQuery liabilityFormulaApplyQuery);

    /**
     * 新增险种公式申请
     * 
     * @param liabilityFormulaApplyDTO 险种公式申请
     * @return 结果
     */
    public int insertLiabilityFormulaApply(LiabilityFormulaApplyDTO liabilityFormulaApplyDTO);

    /**
     * 修改险种公式申请
     * 
     * @param liabilityFormulaApplyDTO 险种公式申请
     * @return 结果
     */
    public int updateLiabilityFormulaApply(LiabilityFormulaApplyDTO liabilityFormulaApplyDTO);

    /**
     * 批量删除险种公式申请
     * 
     * @param ids 需要删除的险种公式申请主键集合
     * @return 结果
     */
    public int deleteLiabilityFormulaApplyByIds(Long[] ids);

    /**
     * 删除险种公式申请信息
     * 
     * @param id 险种公式申请主键
     * @return 结果
     */
    public int deleteLiabilityFormulaApplyById(Long id);
    
    /**
     * 查询险种公式轨迹
     * 
     * @param trackId 险种公式轨迹主键
     * @return 险种公式轨迹
     */
    public LiabilityFormulaTrackDTO selectLiabilityFormulaTrackByTrackId(Long trackId);

    /**
     * 查询险种公式轨迹列表
     * 
     * @param liabilityFormulaTrackQuery 险种公式轨迹
     * @return 险种公式轨迹集合
     */
    public List<LiabilityFormulaTrackDTO> selectLiabilityFormulaTrackList(LiabilityFormulaTrackQuery liabilityFormulaTrackQuery);

    /**
     * 新增险种公式轨迹
     * 
     * @param liabilityFormulaTrackDTO 险种公式轨迹
     * @return 结果
     */
    public int insertLiabilityFormulaTrack(LiabilityFormulaTrackDTO liabilityFormulaTrackDTO);

    /**
     * 修改险种公式轨迹
     * 
     * @param liabilityFormulaTrackDTO 险种公式轨迹
     * @return 结果
     */
    public int updateLiabilityFormulaTrack(LiabilityFormulaTrackDTO liabilityFormulaTrackDTO);

    /**
     * 批量删除险种公式轨迹
     * 
     * @param trackIds 需要删除的险种公式轨迹主键集合
     * @return 结果
     */
    public int deleteLiabilityFormulaTrackByTrackIds(Long[] trackIds);

    /**
     * 删除险种公式轨迹信息
     * 
     * @param trackId 险种公式轨迹主键
     * @return 结果
     */
    public int deleteLiabilityFormulaTrackByTrackId(Long trackId);

    /**
     * 获取唯一的公式并计算结果
     * @param formulaBigType
     * @param formulaType
     * @param dwsReinsuTradeDTO
     * @return
     */
    public R<BigDecimal> getFormulaCalcResultValue(Integer formulaBigType, String formulaType, DwsReinsuTradeDTO dwsReinsuTradeDTO);
}
