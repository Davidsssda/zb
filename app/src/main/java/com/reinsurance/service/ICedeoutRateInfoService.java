package com.reinsurance.service;

import java.util.List;

import com.reinsurance.domain.CedeoutRateDataEntity;
import com.reinsurance.dto.*;
import com.reinsurance.query.CedeoutRateDataApplyQuery;
import com.reinsurance.query.CedeoutRateDataQuery;
import com.reinsurance.query.CedeoutRateDataTrackQuery;
import com.reinsurance.query.CedeoutRateInfoApplyQuery;
import com.reinsurance.query.CedeoutRateInfoQuery;
import com.reinsurance.query.CedeoutRateInfoTrackQuery;

/**
 * 费率信息Service接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface ICedeoutRateInfoService 
{
    /**
     * 查询费率信息
     * 
     * @param id 费率信息主键
     * @return 费率信息
     */
    CedeoutRateInfoDTO selectCedeoutRateInfoById(Long id);
    /**
     * 查询费率信息列表
     * 
     * @param cedeoutRateInfoQuery 费率信息
     * @return 费率信息集合
     */
    List<CedeoutRateInfoDTO> selectCedeoutRateInfoList(CedeoutRateInfoQuery cedeoutRateInfoQuery);

    /**
     * 新增费率信息
     * 
     * @param cedeoutRateInfoDTO 费率信息
     * @return 结果
     */
    int insertCedeoutRateInfo(CedeoutRateInfoDTO cedeoutRateInfoDTO);

    /**
     * 修改费率信息
     * 
     * @param cedeoutRateInfoDTO 费率信息
     * @return 结果
     */
    int updateCedeoutRateInfo(CedeoutRateInfoDTO cedeoutRateInfoDTO);

    /**
     * 批量删除费率信息
     * 
     * @param ids 需要删除的费率信息主键集合
     * @return 结果
     */
    int deleteCedeoutRateInfoByIds(Long[] ids);

    /**
     * 删除费率信息信息
     * 
     * @param id 费率信息主键
     * @return 结果
     */
    int deleteCedeoutRateInfoById(Long id);
    
    /**
     * 查询费率信息申请
     * 
     * @param id 费率信息申请主键
     * @return 费率信息申请
     */
    CedeoutRateInfoApplyDTO selectCedeoutRateInfoApplyById(Long id);

    /**
     * 查询费率信息申请列表
     * 
     * @param cedeoutRateInfoApplyQuery 费率信息申请
     * @return 费率信息申请集合
     */
    List<CedeoutRateInfoApplyDTO> selectCedeoutRateInfoApplyList(CedeoutRateInfoApplyQuery cedeoutRateInfoApplyQuery);

    /**
     * 新增费率信息申请
     * 
     * @param cedeoutRateInfoApplyDTO 费率信息申请
     * @return 结果
     */
    int insertCedeoutRateInfoApply(CedeoutRateInfoApplyDTO cedeoutRateInfoApplyDTO);

    /**
     * 修改费率信息申请
     * 
     * @param cedeoutRateInfoApplyDTO 费率信息申请
     * @return 结果
     */
    int updateCedeoutRateInfoApply(CedeoutRateInfoApplyDTO cedeoutRateInfoApplyDTO);

    /**
     * 批量删除费率信息申请
     * 
     * @param ids 需要删除的费率信息申请主键集合
     * @return 结果
     */
    int deleteCedeoutRateInfoApplyByIds(Long[] ids);

    /**
     * 删除费率信息申请信息
     * 
     * @param id 费率信息申请主键
     * @return 结果
     */
    int deleteCedeoutRateInfoApplyById(Long id);
    
    
    /**
     * 查询费率信息轨迹
     * 
     * @param trackId 费率信息轨迹主键
     * @return 费率信息轨迹
     */
    CedeoutRateInfoTrackDTO selectCedeoutRateInfoTrackByTrackId(Long trackId);

    /**
     * 查询费率信息轨迹列表
     * 
     * @param cedeoutRateInfoTrackQuery 费率信息轨迹
     * @return 费率信息轨迹集合
     */
    List<CedeoutRateInfoTrackDTO> selectCedeoutRateInfoTrackList(CedeoutRateInfoTrackQuery cedeoutRateInfoTrackQuery);

    /**
     * 新增费率信息轨迹
     * 
     * @param cedeoutRateInfoTrackDTO 费率信息轨迹
     * @return 结果
     */
    int insertCedeoutRateInfoTrack(CedeoutRateInfoTrackDTO cedeoutRateInfoTrackDTO);

    /**
     * 修改费率信息轨迹
     * 
     * @param cedeoutRateInfoTrackDTO 费率信息轨迹
     * @return 结果
     */
    int updateCedeoutRateInfoTrack(CedeoutRateInfoTrackDTO cedeoutRateInfoTrackDTO);

    /**
     * 批量删除费率信息轨迹
     * 
     * @param trackIds 需要删除的费率信息轨迹主键集合
     * @return 结果
     */
    int deleteCedeoutRateInfoTrackByTrackIds(Long[] trackIds);

    /**
     * 删除费率信息轨迹信息
     * 
     * @param trackId 费率信息轨迹主键
     * @return 结果
     */
    int deleteCedeoutRateInfoTrackByTrackId(Long trackId);
    
    
    /**
     * 查询费率数据
     * 
     * @param cedeoutRateInfoQuery 费率数据主键
     * @return 费率数据
     */
    List<CedeoutRateDataDTO> selectCedeoutRateDataByRateId(CedeoutRateInfoQuery cedeoutRateInfoQuery);

    /**
     * 批量插入费率数据
     * @param cedeoutRateExcelDTOList 费率数据主键
     * @return 费率数据
     */
    int insertCedeoutRateDataBatch(List<CedeoutRateDataDTO> cedeoutRateExcelDTOList,String rateCode);
   
    /**
     * 查询费率数据列表
     * 
     * @param cedeoutRateDataQuery 费率数据
     * @return 费率数据集合
     */
    List<CedeoutRateDataDTO> selectCedeoutRateDataList(CedeoutRateDataQuery cedeoutRateDataQuery);
    
    /**
     * 查询费率数据列表
     * 
     * @param cedeoutRateDataQuery 费率数据
     * @return 费率数据集合
     */
    List<CedeoutRateDataEntity> selectCedeoutRateDataValueList(CedeoutRateDataQuery cedeoutRateDataQuery);

    /**
     * 新增费率数据
     * 
     * @param cedeoutRateDataDTO 费率数据
     * @return 结果
     */
    int insertCedeoutRateData(CedeoutRateDataDTO cedeoutRateDataDTO);

    /**
     * 修改费率数据
     * 
     * @param cedeoutRateDataDTO 费率数据
     * @return 结果
     */
    int updateCedeoutRateData(CedeoutRateDataDTO cedeoutRateDataDTO);

    /**
     * 批量删除费率数据
     * 
     * @param ids 需要删除的费率数据主键集合
     * @return 结果
     */
    int deleteCedeoutRateDataByIds(Long[] ids);

    /**
     * 删除费率数据信息
     * 
     * @param id 费率数据主键
     * @return 结果
     */
    int deleteCedeoutRateDataById(Long id);
    
    /**
     * 查询费率数据申请
     * 
     * @param id 费率数据申请主键
     * @return 费率数据申请
     */
    CedeoutRateDataApplyDTO selectCedeoutRateDataApplyById(Long id);

    /**
     * 查询费率数据申请列表
     * 
     * @param cedeoutRateDataApplyQuery 费率数据申请
     * @return 费率数据申请集合
     */
    List<CedeoutRateDataApplyDTO> selectCedeoutRateDataApplyList(CedeoutRateDataApplyQuery cedeoutRateDataApplyQuery);

    /**
     * 新增费率数据申请
     * 
     * @param cedeoutRateDataApplyDTO 费率数据申请
     * @return 结果
     */
    int insertCedeoutRateDataApply(CedeoutRateDataApplyDTO cedeoutRateDataApplyDTO);

    /**
     * 修改费率数据申请
     * 
     * @param cedeoutRateDataApplyDTO 费率数据申请
     * @return 结果
     */
    int updateCedeoutRateDataApply(CedeoutRateDataApplyDTO cedeoutRateDataApplyDTO);

    /**
     * 批量删除费率数据申请
     * 
     * @param ids 需要删除的费率数据申请主键集合
     * @return 结果
     */
    int deleteCedeoutRateDataApplyByIds(Long[] ids);

    /**
     * 删除费率数据申请信息
     * 
     * @param id 费率数据申请主键
     * @return 结果
     */
    int deleteCedeoutRateDataApplyById(Long id);
    
    /**
     * 查询费率数据轨迹
     * 
     * @param trackId 费率数据轨迹主键
     * @return 费率数据轨迹
     */
    CedeoutRateDataTrackDTO selectCedeoutRateDataTrackByTrackId(Long trackId);

    /**
     * 查询费率数据轨迹列表
     * 
     * @param cedeoutRateDataTrackQuery 费率数据轨迹
     * @return 费率数据轨迹集合
     */
    List<CedeoutRateDataTrackDTO> selectCedeoutRateDataTrackList(CedeoutRateDataTrackQuery cedeoutRateDataTrackQuery);

    /**
     * 新增费率数据轨迹
     * 
     * @param cedeoutRateDataTrackDTO 费率数据轨迹
     * @return 结果
     */
    int insertCedeoutRateDataTrack(CedeoutRateDataTrackDTO cedeoutRateDataTrackDTO);

    /**
     * 修改费率数据轨迹
     * 
     * @param cedeoutRateDataTrackDTO 费率数据轨迹
     * @return 结果
     */
    int updateCedeoutRateDataTrack(CedeoutRateDataTrackDTO cedeoutRateDataTrackDTO);

    /**
     * 批量删除费率数据轨迹
     * 
     * @param trackIds 需要删除的费率数据轨迹主键集合
     * @return 结果
     */
    int deleteCedeoutRateDataTrackByTrackIds(Long[] trackIds);

    /**
     * 删除费率数据轨迹信息
     * 
     * @param trackId 费率数据轨迹主键
     * @return 结果
     */
    int deleteCedeoutRateDataTrackByTrackId(Long trackId);
    
    /**
     * 查询一条费率数据
     * @param rateType
     * @param dwsReinsuTradeDTO 保单信息
     * @return 费率数据集合
     */
    CedeoutRateDataDTO selectCedeoutRateData(Integer rateType, DwsReinsuTradeDTO dwsReinsuTradeDTO);
}
