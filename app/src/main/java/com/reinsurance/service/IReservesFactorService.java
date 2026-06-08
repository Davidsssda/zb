package com.reinsurance.service;

import java.util.List;

import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.domain.ReservesFactorEntity;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.ReservesFactorApplyDTO;
import com.reinsurance.dto.ReservesFactorDTO;
import com.reinsurance.dto.ReservesFactorTrackDTO;
import com.reinsurance.query.ReservesFactorApplyQuery;
import com.reinsurance.query.ReservesFactorQuery;
import com.reinsurance.query.ReservesFactorTrackQuery;
import org.springframework.web.multipart.MultipartFile;

/**
 * 准备金因子Service接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface IReservesFactorService 
{
    /**
     * 查询准备金因子
     * 
     * @param id 准备金因子主键
     * @return 准备金因子
     */
    public ReservesFactorDTO selectReservesFactorById(Long id);

    /**
     * 查询准备金因子列表
     * 
     * @param reservesFactorQuery 准备金因子
     * @return 准备金因子集合
     */
    public List<ReservesFactorDTO> selectReservesFactorList(ReservesFactorQuery reservesFactorQuery);
    
    
    /**
     * 查询准备金因子列表
     * 
     * @param reservesFactorQuery 准备金因子
     * @return 准备金因子集合
     */
    public List<ReservesFactorEntity> selectReservesFactorValueList(ReservesFactorQuery reservesFactorQuery);
    
    /**
     * 查询准备金因子总条数
     * 
     * @param reservesFactorQuery 准备金因子
     * @return 准备金因子总条数
     */
    public Integer selectReservesFactorCount(ReservesFactorQuery reservesFactorQuery);

    /**
     * 新增准备金因子
     * 
     * @param reservesFactorDTO 准备金因子
     * @return 结果
     */
    public int insertReservesFactor(ReservesFactorDTO reservesFactorDTO);

    /**
     * 修改准备金因子
     * 
     * @param reservesFactorDTO 准备金因子
     * @return 结果
     */
    public int updateReservesFactor(ReservesFactorDTO reservesFactorDTO);

    /**
     * 批量删除准备金因子
     * 
     * @param ids 需要删除的准备金因子主键集合
     * @return 结果
     */
    public int deleteReservesFactorByIds(Long[] ids);

    /**
     * 删除准备金因子信息
     * 
     * @param id 准备金因子主键
     * @return 结果
     */
    public int deleteReservesFactorById(Long id);
    
    /**
     * 查询准备金因子申请
     * 
     * @param id 准备金因子申请主键
     * @return 准备金因子申请
     */
    public ReservesFactorApplyDTO selectReservesFactorApplyById(Long id);

    /**
     * 查询准备金因子申请列表
     * 
     * @param reservesFactorApplyQuery 准备金因子申请
     * @return 准备金因子申请集合
     */
    public List<ReservesFactorApplyDTO> selectReservesFactorApplyList(ReservesFactorApplyQuery reservesFactorApplyQuery);

    /**
     * 新增准备金因子申请
     * 
     * @param reservesFactorApplyDTO 准备金因子申请
     * @return 结果
     */
    public int insertReservesFactorApply(ReservesFactorApplyDTO reservesFactorApplyDTO);

    /**
     * 修改准备金因子申请
     * 
     * @param reservesFactorApplyDTO 准备金因子申请
     * @return 结果
     */
    public int updateReservesFactorApply(ReservesFactorApplyDTO reservesFactorApplyDTO);

    /**
     * 批量删除准备金因子申请
     * 
     * @param ids 需要删除的准备金因子申请主键集合
     * @return 结果
     */
    public int deleteReservesFactorApplyByIds(Long[] ids);

    /**
     * 删除准备金因子申请信息
     * 
     * @param id 准备金因子申请主键
     * @return 结果
     */
    public int deleteReservesFactorApplyById(Long id);
    
    /**
     * 查询准备金因子轨迹
     * 
     * @param trackId 准备金因子轨迹主键
     * @return 准备金因子轨迹
     */
    public ReservesFactorTrackDTO selectReservesFactorTrackByTrackId(Long trackId);

    /**
     * 查询准备金因子轨迹列表
     * 
     * @param reservesFactorTrackQuery 准备金因子轨迹
     * @return 准备金因子轨迹集合
     */
    public List<ReservesFactorTrackDTO> selectReservesFactorTrackList(ReservesFactorTrackQuery reservesFactorTrackQuery);

    /**
     * 新增准备金因子轨迹
     * 
     * @param reservesFactorTrackDTO 准备金因子轨迹
     * @return 结果
     */
    public int insertReservesFactorTrack(ReservesFactorTrackDTO reservesFactorTrackDTO);

    /**
     * 修改准备金因子轨迹
     * 
     * @param reservesFactorTrackDTO 准备金因子轨迹
     * @return 结果
     */
    public int updateReservesFactorTrack(ReservesFactorTrackDTO reservesFactorTrackDTO);

    /**
     * 批量删除准备金因子轨迹
     * 
     * @param trackIds 需要删除的准备金因子轨迹主键集合
     * @return 结果
     */
    public int deleteReservesFactorTrackByTrackIds(Long[] trackIds);

    /**
     * 删除准备金因子轨迹信息
     * 
     * @param trackId 准备金因子轨迹主键
     * @return 结果
     */
    public int deleteReservesFactorTrackByTrackId(Long trackId);

    /**
     * 导入准备金因子数据
     */
    Result importReservesFactor(MultipartFile[] files, String riskCode, String factorType, String username);
    
    /**
     * 查询准备金因子
     * 
     * @param dwsReinsuTradeDTO 待分出保单
     * @return 准备金因子集合
     */
    public ReservesFactorDTO selectReservesFactor(DwsReinsuTradeDTO dwsReinsuTradeDTO);

}
