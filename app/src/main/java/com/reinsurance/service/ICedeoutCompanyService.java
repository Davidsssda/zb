package com.reinsurance.service;

import java.util.List;

import com.reinsurance.domain.CedeoutCompanyEntity;
import com.reinsurance.dto.CedeoutCompanyApplyDTO;
import com.reinsurance.dto.CedeoutCompanyBankApplyDTO;
import com.reinsurance.dto.CedeoutCompanyBankDTO;
import com.reinsurance.dto.CedeoutCompanyBankTrackDTO;
import com.reinsurance.dto.CedeoutCompanyDTO;
import com.reinsurance.dto.CedeoutCompanyTrackDTO;
import com.reinsurance.query.CedeoutCompanyApplyQuery;
import com.reinsurance.query.CedeoutCompanyBankApplyQuery;
import com.reinsurance.query.CedeoutCompanyBankQuery;
import com.reinsurance.query.CedeoutCompanyBankTrackQuery;
import com.reinsurance.query.CedeoutCompanyQuery;
import com.reinsurance.query.CedeoutCompanyTrackQuery;

/**
 * 再保公司Service接口
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
public interface ICedeoutCompanyService 
{
    /**
     * 查询再保公司
     * 
     * @param id 再保公司主键
     * @return 再保公司
     */
    CedeoutCompanyDTO selectCedeoutCompanyById(Long id);

    /**
     * 查询再保公司列表
     * 
     * @param cedeoutCompanyQuery 再保公司
     * @return 再保公司集合
     */
    List<CedeoutCompanyDTO> selectCedeoutCompanyList(CedeoutCompanyQuery cedeoutCompanyQuery);

    /**
     * 新增再保公司
     * 
     * @param cedeoutCompanyDTO 再保公司
     * @return 结果
     */
    int insertCedeoutCompany(CedeoutCompanyDTO cedeoutCompanyDTO);

    /**
     * 修改再保公司
     * 
     * @param cedeoutCompanyDTO 再保公司
     * @return 结果
     */
    int updateCedeoutCompany(CedeoutCompanyDTO cedeoutCompanyDTO);

    /**
     * 批量删除再保公司
     * 
     * @param ids 需要删除的再保公司主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyByIds(Long[] ids);

    /**
     * 删除再保公司信息
     * 
     * @param id 再保公司主键
     * @return 结果
     */
    int deleteCedeoutCompanyById(Long id);
    
    
    /**
     * 查询再保公司申请
     * 
     * @param id 再保公司申请主键
     * @return 再保公司申请
     */
    CedeoutCompanyApplyDTO selectCedeoutCompanyApplyById(Long id);

    CedeoutCompanyEntity selectCedeoutCompanyByCode(String companyCode);
    /**
     * 查询再保公司申请列表
     * 
     * @param cedeoutCompanyApplyQuery 再保公司申请
     * @return 再保公司申请集合
     */
    List<CedeoutCompanyApplyDTO> selectCedeoutCompanyApplyList(CedeoutCompanyApplyQuery cedeoutCompanyApplyQuery);

    /**
     * 新增再保公司申请
     * 
     * @param cedeoutCompanyApplyDTO 再保公司申请
     * @return 结果
     */
    int insertCedeoutCompanyApply(CedeoutCompanyApplyDTO cedeoutCompanyApplyDTO);

    /**
     * 修改再保公司申请
     * 
     * @param cedeoutCompanyApplyDTO 再保公司申请
     * @return 结果
     */
    int updateCedeoutCompanyApply(CedeoutCompanyApplyDTO cedeoutCompanyApplyDTO);

    /**
     * 批量删除再保公司申请
     * 
     * @param ids 需要删除的再保公司申请主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyApplyByIds(Long[] ids);

    /**
     * 删除再保公司申请信息
     * 
     * @param id 再保公司申请主键
     * @return 结果
     */
    int deleteCedeoutCompanyApplyById(Long id);
    
    /**
     * 查询再保公司轨迹
     * 
     * @param trackId 再保公司轨迹主键
     * @return 再保公司轨迹
     */
    CedeoutCompanyTrackDTO selectCedeoutCompanyTrackByTrackId(Long trackId);

    /**
     * 查询再保公司轨迹列表
     * 
     * @param cedeoutCompanyTrackQuery 再保公司轨迹
     * @return 再保公司轨迹集合
     */
    List<CedeoutCompanyTrackDTO> selectCedeoutCompanyTrackList(CedeoutCompanyTrackQuery cedeoutCompanyTrackQuery);

    /**
     * 新增再保公司轨迹
     * 
     * @param cedeoutCompanyTrackDTO 再保公司轨迹
     * @return 结果
     */
    int insertCedeoutCompanyTrack(CedeoutCompanyTrackDTO cedeoutCompanyTrackDTO);

    /**
     * 修改再保公司轨迹
     * 
     * @param cedeoutCompanyTrackDTO 再保公司轨迹
     * @return 结果
     */
    int updateCedeoutCompanyTrack(CedeoutCompanyTrackDTO cedeoutCompanyTrackDTO);

    /**
     * 批量删除再保公司轨迹
     * 
     * @param trackIds 需要删除的再保公司轨迹主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyTrackByTrackIds(Long[] trackIds);

    /**
     * 删除再保公司轨迹信息
     * 
     * @param trackId 再保公司轨迹主键
     * @return 结果
     */
    int deleteCedeoutCompanyTrackByTrackId(Long trackId);
    
    /**
     * 查询再保公司银行信息申请
     * 
     * @param id 再保公司银行信息申请主键
     * @return 再保公司银行信息申请
     */
    CedeoutCompanyBankApplyDTO selectCedeoutCompanyBankApplyById(Long id);

    /**
     * 查询再保公司银行信息申请列表
     * 
     * @param cedeoutCompanyBankApplyQuery 再保公司银行信息申请
     * @return 再保公司银行信息申请集合
     */
    List<CedeoutCompanyBankApplyDTO> selectCedeoutCompanyBankApplyList(CedeoutCompanyBankApplyQuery cedeoutCompanyBankApplyQuery);

    /**
     * 新增再保公司银行信息申请
     * 
     * @param cedeoutCompanyBankApplyDTO 再保公司银行信息申请
     * @return 结果
     */
    int insertCedeoutCompanyBankApply(CedeoutCompanyBankApplyDTO cedeoutCompanyBankApplyDTO);

    /**
     * 修改再保公司银行信息申请
     * 
     * @param cedeoutCompanyBankApplyDTO 再保公司银行信息申请
     * @return 结果
     */
    int updateCedeoutCompanyBankApply(CedeoutCompanyBankApplyDTO cedeoutCompanyBankApplyDTO);

    /**
     * 批量删除再保公司银行信息申请
     * 
     * @param ids 需要删除的再保公司银行信息申请主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyBankApplyByIds(Long[] ids);

    /**
     * 删除再保公司银行信息申请信息
     * 
     * @param id 再保公司银行信息申请主键
     * @return 结果
     */
    int deleteCedeoutCompanyBankApplyById(Long id);
    
    
    /**
     * 查询再保公司银行信息
     * 
     * @param id 再保公司银行信息主键
     * @return 再保公司银行信息
     */
    CedeoutCompanyBankDTO selectCedeoutCompanyBankById(Long id);

    CedeoutCompanyBankDTO selectCedeoutCompanyBankByCompanyCode(String companyCode);
    /**
     * 查询再保公司银行信息列表
     * 
     * @param cedeoutCompanyBankQuery 再保公司银行信息
     * @return 再保公司银行信息集合
     */
    List<CedeoutCompanyBankDTO> selectCedeoutCompanyBankList(CedeoutCompanyBankQuery cedeoutCompanyBankQuery);

    List<CedeoutCompanyBankDTO> selectCedeoutCompanyBankListByCompanyCode(String companyCode);
    /**
     * 新增再保公司银行信息
     * 
     * @param cedeoutCompanyBankDTO 再保公司银行信息
     * @return 结果
     */
    int insertCedeoutCompanyBank(CedeoutCompanyBankDTO cedeoutCompanyBankDTO);

    /**
     * 修改再保公司银行信息
     * 
     * @param cedeoutCompanyBankDTO 再保公司银行信息
     * @return 结果
     */
    int updateCedeoutCompanyBank(CedeoutCompanyBankDTO cedeoutCompanyBankDTO);

    /**
     * 批量删除再保公司银行信息
     * 
     * @param ids 需要删除的再保公司银行信息主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyBankByIds(Long[] ids);

    /**
     * 删除再保公司银行信息信息
     * 
     * @param id 再保公司银行信息主键
     * @return 结果
     */
    int deleteCedeoutCompanyBankById(Long id);
    
    
    /**
     * 查询再保公司银行信息轨迹
     * 
     * @param trackId 再保公司银行信息轨迹主键
     * @return 再保公司银行信息轨迹
     */
    CedeoutCompanyBankTrackDTO selectCedeoutCompanyBankTrackByTrackId(Long trackId);

    /**
     * 查询再保公司银行信息轨迹列表
     * 
     * @param cedeoutCompanyBankTrackQuery 再保公司银行信息轨迹
     * @return 再保公司银行信息轨迹集合
     */
    List<CedeoutCompanyBankTrackDTO> selectCedeoutCompanyBankTrackList(CedeoutCompanyBankTrackQuery cedeoutCompanyBankTrackQuery);

    /**
     * 新增再保公司银行信息轨迹
     * 
     * @param cedeoutCompanyBankTrackDTO 再保公司银行信息轨迹
     * @return 结果
     */
    int insertCedeoutCompanyBankTrack(CedeoutCompanyBankTrackDTO cedeoutCompanyBankTrackDTO);

    /**
     * 修改再保公司银行信息轨迹
     * 
     * @param cedeoutCompanyBankTrackDTO 再保公司银行信息轨迹
     * @return 结果
     */
    int updateCedeoutCompanyBankTrack(CedeoutCompanyBankTrackDTO cedeoutCompanyBankTrackDTO);

    /**
     * 批量删除再保公司银行信息轨迹
     * 
     * @param trackIds 需要删除的再保公司银行信息轨迹主键集合
     * @return 结果
     */
    int deleteCedeoutCompanyBankTrackByTrackIds(Long[] trackIds);

    /**
     * 删除再保公司银行信息轨迹信息
     * 
     * @param trackId 再保公司银行信息轨迹主键
     * @return 结果
     */
    int deleteCedeoutCompanyBankTrackByTrackId(Long trackId);
}
