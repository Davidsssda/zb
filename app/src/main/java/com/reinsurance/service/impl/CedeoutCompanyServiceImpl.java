package com.reinsurance.service.impl;

import java.util.Date;
import java.util.List;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.SecurityUtils;
import com.reinsurance.domain.*;
import com.reinsurance.dto.CedeoutCompanyApplyDTO;
import com.reinsurance.dto.CedeoutCompanyBankApplyDTO;
import com.reinsurance.dto.CedeoutCompanyBankDTO;
import com.reinsurance.dto.CedeoutCompanyBankTrackDTO;
import com.reinsurance.dto.CedeoutCompanyDTO;
import com.reinsurance.dto.CedeoutCompanyTrackDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.mapper.*;
import com.reinsurance.query.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.reinsurance.service.ICedeoutCompanyService;
import org.springframework.util.CollectionUtils;

/**
 * 再保公司Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
@Service
public class CedeoutCompanyServiceImpl implements ICedeoutCompanyService 
{
    @Autowired
    private CedeoutCompanyMapper cedeoutCompanyMapper;
    
    @Autowired
    private CedeoutCompanyApplyMapper cedeoutCompanyApplyMapper;
    
    @Autowired
    private CedeoutCompanyTrackMapper cedeoutCompanyTrackMapper;
    
    @Autowired
    private CedeoutCompanyBankMapper cedeoutCompanyBankMapper;
    
    @Autowired
    private CedeoutCompanyBankApplyMapper cedeoutCompanyBankApplyMapper;
    
    @Autowired
    private CedeoutCompanyBankTrackMapper cedeoutCompanyBankTrackMapper;

    @Autowired
    private CedeoutProgrammeRateMapper cedeoutProgrammeRateMapper;

    @Autowired
    private CedeoutContractMapper cedeoutContractMapper;

    @Autowired
    private CedeoutVirtualCompanyMapper virtualCompanyMapper;


    /**
     * 查询再保公司
     * 
     * @param id 再保公司主键
     * @return 再保公司
     */
    @Override
    public CedeoutCompanyDTO selectCedeoutCompanyById(Long id)
    {
        CedeoutCompanyEntity cedeoutCompanyEntity = cedeoutCompanyMapper.selectCedeoutCompanyById(id);
        return ReinsuObjectUtil.convertModel(cedeoutCompanyEntity, CedeoutCompanyDTO.class);
    }

    /**
     * 查询再保公司列表
     * 
     * @param cedeoutCompanyQuery 再保公司
     * @return 再保公司
     */
    @Override
    public List<CedeoutCompanyDTO> selectCedeoutCompanyList(CedeoutCompanyQuery cedeoutCompanyQuery)
    {
        List<CedeoutCompanyEntity> cedeoutCompanyEntitys = cedeoutCompanyMapper.selectCedeoutCompanyList(cedeoutCompanyQuery);
        return ReinsuObjectUtil.convertList(cedeoutCompanyEntitys, CedeoutCompanyDTO.class);
    }

    /**
     * 新增再保公司
     * 
     * @param cedeoutCompanyDTO 再保公司
     * @return 结果
     */
    @Override
    public int insertCedeoutCompany(CedeoutCompanyDTO cedeoutCompanyDTO) {
        CedeoutCompanyEntity entity = cedeoutCompanyMapper.selectCedeoutCompanyByCode(cedeoutCompanyDTO.getCompanyCode());
        if(entity != null){
            return -1;
        }
        CedeoutCompanyEntity cedeoutCompanyEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyDTO, CedeoutCompanyEntity.class);
        cedeoutCompanyEntity.setCreateBy(SecurityUtils.getUsername());
        cedeoutCompanyEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutCompanyEntity.setCreateTime(DateUtils.getNowDate());
        cedeoutCompanyEntity.setStatus(CedeoutEnums.状态_有效.getValue());
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        cedeoutCompanyEntity.setBatchNo(batchNo);
        cedeoutCompanyEntity.setVersion(Long.valueOf(1));
        cedeoutCompanyEntity.setIsDel(CedeoutEnums.未删除.getValue());
        return cedeoutCompanyMapper.insertCedeoutCompany(cedeoutCompanyEntity);
    }

    /**
     * 修改再保公司
     * 
     * @param cedeoutCompanyDTO 再保公司
     * @return 结果
     */
    @Override
    public int updateCedeoutCompany(CedeoutCompanyDTO cedeoutCompanyDTO) {
        if(cedeoutCompanyDTO.getStatus() == CedeoutEnums.状态_无效.getValue()){
            //合同表是否引用
            CedeoutContractQuery contractQuery = new CedeoutContractQuery();
            contractQuery.setCompanyCode(cedeoutCompanyDTO.getCompanyCode());
            List<CedeoutContractEntity> contractEntityList = cedeoutContractMapper.selectCedeoutContractList(contractQuery);
            if(!CollectionUtils.isEmpty(contractEntityList)){
                return -2;
            }
            //判断虚拟合同是否引用
            CedeoutVirtualCompanyQuery virtualCompanyQuery = new CedeoutVirtualCompanyQuery();
            virtualCompanyQuery.setCompanyCode(cedeoutCompanyDTO.getCompanyCode());
            List<CedeoutVirtualCompanyEntity> virtualCompanyEntityList = virtualCompanyMapper.selectCedeoutVirtualCompanyList(virtualCompanyQuery);
            if(!CollectionUtils.isEmpty(virtualCompanyEntityList)){
                return -3;
            }

            //判断是否被关联使用 t_cedeout_programme_rate
            CedeoutProgrammeRateQuery query = new CedeoutProgrammeRateQuery();
            query.setCompanyCode(cedeoutCompanyDTO.getCompanyCode());
            List<CedeoutProgrammeRateEntity> list = cedeoutProgrammeRateMapper.selectCedeoutProgrammeRateList(query);
            if(!CollectionUtils.isEmpty(list)){
                return -4;
            }
        }
        CedeoutCompanyEntity entity = cedeoutCompanyMapper.selectCedeoutCompanyById(cedeoutCompanyDTO.getId());
        if(!entity.getCompanyCode().equals(cedeoutCompanyDTO.getCompanyCode())){
            CedeoutCompanyEntity entity1 = cedeoutCompanyMapper.selectCedeoutCompanyByCode(cedeoutCompanyDTO.getCompanyCode());
            if(entity1 != null){
                return -1;
            }
        }
        CedeoutCompanyEntity cedeoutCompanyEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyDTO, CedeoutCompanyEntity.class);
        cedeoutCompanyEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutCompanyEntity.setUpdateTime(DateUtils.getNowDate());
        return cedeoutCompanyMapper.updateCedeoutCompany(cedeoutCompanyEntity);
    }

    /**
     * 批量删除再保公司
     * 
     * @param ids 需要删除的再保公司主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyByIds(Long[] ids) {
        return cedeoutCompanyMapper.deleteCedeoutCompanyByIds(ids);
    }

    /**
     * 删除再保公司信息
     * 
     * @param id 再保公司主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyById(Long id) {
        CedeoutCompanyEntity entity = cedeoutCompanyMapper.selectCedeoutCompanyById(id);
        //合同表是否引用
        CedeoutContractQuery contractQuery = new CedeoutContractQuery();
        contractQuery.setCompanyCode(entity.getCompanyCode());
        List<CedeoutContractEntity> contractEntityList = cedeoutContractMapper.selectCedeoutContractList(contractQuery);
        if(!CollectionUtils.isEmpty(contractEntityList)){
            return -1;
        }
        //判断虚拟合同是否引用
        CedeoutVirtualCompanyQuery virtualCompanyQuery = new CedeoutVirtualCompanyQuery();
        virtualCompanyQuery.setCompanyCode(entity.getCompanyCode());
        List<CedeoutVirtualCompanyEntity> virtualCompanyEntityList = virtualCompanyMapper.selectCedeoutVirtualCompanyList(virtualCompanyQuery);
        if(!CollectionUtils.isEmpty(virtualCompanyEntityList)){
            return -2;
        }
        //判断方案是否引用
        CedeoutProgrammeRateQuery query = new CedeoutProgrammeRateQuery();
        query.setCompanyCode(entity.getCompanyCode());
        List<CedeoutProgrammeRateEntity> list = cedeoutProgrammeRateMapper.selectCedeoutProgrammeRateList(query);
        if(!CollectionUtils.isEmpty(list)){
            return -3;
        }
        return cedeoutCompanyMapper.deleteCedeoutCompanyById(id);
    }
    
    
    /**
     * 查询再保公司申请
     * 
     * @param id 再保公司申请主键
     * @return 再保公司申请
     */
    @Override
    public CedeoutCompanyApplyDTO selectCedeoutCompanyApplyById(Long id)
    {
        CedeoutCompanyApplyEntity cedeoutCompanyApplyEntity = cedeoutCompanyApplyMapper.selectCedeoutCompanyApplyById(id);
        return ReinsuObjectUtil.convertModel(cedeoutCompanyApplyEntity, CedeoutCompanyApplyDTO.class);
    }

    @Override
    public CedeoutCompanyEntity selectCedeoutCompanyByCode(String companyCode) {
        return cedeoutCompanyMapper.selectCedeoutCompanyByCode(companyCode);
    }

    /**
     * 查询再保公司申请列表
     * 
     * @param cedeoutCompanyApplyQuery 再保公司申请
     * @return 再保公司申请
     */
    @Override
    public List<CedeoutCompanyApplyDTO> selectCedeoutCompanyApplyList(CedeoutCompanyApplyQuery cedeoutCompanyApplyQuery)
    {
        List<CedeoutCompanyApplyEntity> cedeoutCompanyApplyEntitys = cedeoutCompanyApplyMapper.selectCedeoutCompanyApplyList(cedeoutCompanyApplyQuery);
        return ReinsuObjectUtil.convertList(cedeoutCompanyApplyEntitys, CedeoutCompanyApplyDTO.class);
    }

    /**
     * 新增再保公司申请
     * 
     * @param cedeoutCompanyApplyDTO 再保公司申请
     * @return 结果
     */
    @Override
    public int insertCedeoutCompanyApply(CedeoutCompanyApplyDTO cedeoutCompanyApplyDTO)
    {
        CedeoutCompanyApplyEntity cedeoutCompanyApplyEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyApplyDTO, CedeoutCompanyApplyEntity.class);
        if(cedeoutCompanyApplyEntity.getCreateTime() == null) {
        	cedeoutCompanyApplyEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyApplyMapper.insertCedeoutCompanyApply(cedeoutCompanyApplyEntity);
    }

    /**
     * 修改再保公司申请
     * 
     * @param cedeoutCompanyApplyDTO 再保公司申请
     * @return 结果
     */
    @Override
    public int updateCedeoutCompanyApply(CedeoutCompanyApplyDTO cedeoutCompanyApplyDTO)
    {
        CedeoutCompanyApplyEntity cedeoutCompanyApplyEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyApplyDTO, CedeoutCompanyApplyEntity.class);
        if(cedeoutCompanyApplyEntity.getUpdateTime() == null) {
        	cedeoutCompanyApplyEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyApplyMapper.updateCedeoutCompanyApply(cedeoutCompanyApplyEntity);
    }

    /**
     * 批量删除再保公司申请
     * 
     * @param ids 需要删除的再保公司申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyApplyByIds(Long[] ids)
    {
        return cedeoutCompanyApplyMapper.deleteCedeoutCompanyApplyByIds(ids);
    }

    /**
     * 删除再保公司申请信息
     * 
     * @param id 再保公司申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyApplyById(Long id)
    {
        return cedeoutCompanyApplyMapper.deleteCedeoutCompanyApplyById(id);
    }
    
    
    /**
     * 查询再保公司轨迹
     * 
     * @param trackId 再保公司轨迹主键
     * @return 再保公司轨迹
     */
    @Override
    public CedeoutCompanyTrackDTO selectCedeoutCompanyTrackByTrackId(Long trackId)
    {
        CedeoutCompanyTrackEntity cedeoutCompanyTrackEntity = cedeoutCompanyTrackMapper.selectCedeoutCompanyTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(cedeoutCompanyTrackEntity, CedeoutCompanyTrackDTO.class);
    }

    /**
     * 查询再保公司轨迹列表
     * 
     * @param cedeoutCompanyTrackQuery 再保公司轨迹
     * @return 再保公司轨迹
     */
    @Override
    public List<CedeoutCompanyTrackDTO> selectCedeoutCompanyTrackList(CedeoutCompanyTrackQuery cedeoutCompanyTrackQuery)
    {
        List<CedeoutCompanyTrackEntity> cedeoutCompanyTrackEntitys =  cedeoutCompanyTrackMapper.selectCedeoutCompanyTrackList(cedeoutCompanyTrackQuery);
        return ReinsuObjectUtil.convertList(cedeoutCompanyTrackEntitys, CedeoutCompanyTrackDTO.class);
    }

    /**
     * 新增再保公司轨迹
     * 
     * @param cedeoutCompanyTrackDTO 再保公司轨迹
     * @return 结果
     */
    @Override
    public int insertCedeoutCompanyTrack(CedeoutCompanyTrackDTO cedeoutCompanyTrackDTO)
    {
        CedeoutCompanyTrackEntity cedeoutCompanyTrackEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyTrackDTO, CedeoutCompanyTrackEntity.class);
        if(cedeoutCompanyTrackEntity.getCreateTime() == null) {
        	cedeoutCompanyTrackEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyTrackMapper.insertCedeoutCompanyTrack(cedeoutCompanyTrackEntity);
    }

    /**
     * 修改再保公司轨迹
     * 
     * @param cedeoutCompanyTrackDTO 再保公司轨迹
     * @return 结果
     */
    @Override
    public int updateCedeoutCompanyTrack(CedeoutCompanyTrackDTO cedeoutCompanyTrackDTO)
    {
        CedeoutCompanyTrackEntity cedeoutCompanyTrackEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyTrackDTO, CedeoutCompanyTrackEntity.class);
        if(cedeoutCompanyTrackEntity.getUpdateTime() == null) {
        	cedeoutCompanyTrackEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyTrackMapper.updateCedeoutCompanyTrack(cedeoutCompanyTrackEntity);
    }

    /**
     * 批量删除再保公司轨迹
     * 
     * @param trackIds 需要删除的再保公司轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutCompanyTrackMapper.deleteCedeoutCompanyTrackByTrackIds(trackIds);
    }

    /**
     * 删除再保公司轨迹信息
     * 
     * @param trackId 再保公司轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyTrackByTrackId(Long trackId)
    {
        return cedeoutCompanyTrackMapper.deleteCedeoutCompanyTrackByTrackId(trackId);
    }
    
    /**
     * 查询再保公司银行信息
     * 
     * @param id 再保公司银行信息主键
     * @return 再保公司银行信息
     */
    @Override
    public CedeoutCompanyBankDTO selectCedeoutCompanyBankById(Long id)
    {
        CedeoutCompanyBankEntity cedeoutCompanyBankEntity = cedeoutCompanyBankMapper.selectCedeoutCompanyBankById(id);
        return ReinsuObjectUtil.convertModel(cedeoutCompanyBankEntity, CedeoutCompanyBankDTO.class);
    }

    @Override
    public CedeoutCompanyBankDTO selectCedeoutCompanyBankByCompanyCode(String companyCode) {
        CedeoutCompanyBankEntity cedeoutCompanyBankEntity = cedeoutCompanyBankMapper.selectCedeoutCompanyBankByCompanyCode(companyCode);
        return ReinsuObjectUtil.convertModel(cedeoutCompanyBankEntity, CedeoutCompanyBankDTO.class);
    }

    /**
     * 查询再保公司银行信息列表
     * 
     * @param cedeoutCompanyBankQuery 再保公司银行信息
     * @return 再保公司银行信息
     */
    @Override
    public List<CedeoutCompanyBankDTO> selectCedeoutCompanyBankList(CedeoutCompanyBankQuery cedeoutCompanyBankQuery)
    {
    	List<CedeoutCompanyBankEntity> cedeoutCompanyBankEntitys = cedeoutCompanyBankMapper.selectCedeoutCompanyBankList(cedeoutCompanyBankQuery);
    	return ReinsuObjectUtil.convertList(cedeoutCompanyBankEntitys, CedeoutCompanyBankDTO.class);
    }

    @Override
    public List<CedeoutCompanyBankDTO> selectCedeoutCompanyBankListByCompanyCode(String companyCode) {
        List<CedeoutCompanyBankEntity> cedeoutCompanyBankEntitys = cedeoutCompanyBankMapper.selectCedeoutCompanyBankListByCompanyCode(companyCode);
        return ReinsuObjectUtil.convertList(cedeoutCompanyBankEntitys, CedeoutCompanyBankDTO.class);
    }

    /**
     * 新增再保公司银行信息
     * 
     * @param cedeoutCompanyBankDTO 再保公司银行信息
     * @return 结果batch_no
     */
    @Override
    public int insertCedeoutCompanyBank(CedeoutCompanyBankDTO cedeoutCompanyBankDTO) {
        CedeoutCompanyBankEntity entity = cedeoutCompanyBankMapper.selectCedeoutCompanyBankByCompanyCode(cedeoutCompanyBankDTO.getCompanyCode());
        if(entity != null){
            return -1;
        }
    	CedeoutCompanyBankEntity cedeoutCompanyBankEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyBankDTO, CedeoutCompanyBankEntity.class);
        cedeoutCompanyBankEntity.setCreateBy(SecurityUtils.getUsername());
        cedeoutCompanyBankEntity.setCreateTime(DateUtils.getNowDate());
        cedeoutCompanyBankEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutCompanyBankEntity.setUpdateTime(DateUtils.getNowDate());
        cedeoutCompanyBankEntity.setStatus(CedeoutEnums.状态_有效.getValue());
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        cedeoutCompanyBankEntity.setBatchNo(batchNo);
        cedeoutCompanyBankEntity.setVersion(Long.valueOf(1));
        return cedeoutCompanyBankMapper.insertCedeoutCompanyBank(cedeoutCompanyBankEntity);
    }

    /**
     * 修改再保公司银行信息
     * 
     * @param cedeoutCompanyBankDTO 再保公司银行信息
     * @return 结果
     */
    @Override
    public int updateCedeoutCompanyBank(CedeoutCompanyBankDTO cedeoutCompanyBankDTO)
    {
    	CedeoutCompanyBankEntity cedeoutCompanyBankEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyBankDTO, CedeoutCompanyBankEntity.class);
        cedeoutCompanyBankEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutCompanyBankEntity.setUpdateTime(DateUtils.getNowDate());
        return cedeoutCompanyBankMapper.updateCedeoutCompanyBank(cedeoutCompanyBankEntity);
    }

    /**
     * 批量删除再保公司银行信息
     * 
     * @param ids 需要删除的再保公司银行信息主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyBankByIds(Long[] ids)
    {
        return cedeoutCompanyBankMapper.deleteCedeoutCompanyBankByIds(ids);
    }

    /**
     * 删除再保公司银行信息信息
     * 
     * @param id 再保公司银行信息主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyBankById(Long id)
    {
        return cedeoutCompanyBankMapper.deleteCedeoutCompanyBankById(id);
    }
    
    /**
     * 查询再保公司银行信息申请
     * 
     * @param id 再保公司银行信息申请主键
     * @return 再保公司银行信息申请
     */
    @Override
    public CedeoutCompanyBankApplyDTO selectCedeoutCompanyBankApplyById(Long id)
    {
        CedeoutCompanyBankApplyEntity cedeoutCompanyBankApplyEntity = cedeoutCompanyBankApplyMapper.selectCedeoutCompanyBankApplyById(id);
        return ReinsuObjectUtil.convertModel(cedeoutCompanyBankApplyEntity, CedeoutCompanyBankApplyDTO.class);
    }

    /**
     * 查询再保公司银行信息申请列表
     * 
     * @param cedeoutCompanyBankApplyQuery 再保公司银行信息申请
     * @return 再保公司银行信息申请
     */
    @Override
    public List<CedeoutCompanyBankApplyDTO> selectCedeoutCompanyBankApplyList(CedeoutCompanyBankApplyQuery cedeoutCompanyBankApplyQuery)
    {
    	List<CedeoutCompanyBankApplyEntity> cedeoutCompanyBankApplyEntitys = cedeoutCompanyBankApplyMapper.selectCedeoutCompanyBankApplyList(cedeoutCompanyBankApplyQuery);
    	return ReinsuObjectUtil.convertList(cedeoutCompanyBankApplyEntitys, CedeoutCompanyBankApplyDTO.class);
    }

    /**
     * 新增再保公司银行信息申请
     * 
     * @param cedeoutCompanyBankApplyDTO 再保公司银行信息申请
     * @return 结果
     */
    @Override
    public int insertCedeoutCompanyBankApply(CedeoutCompanyBankApplyDTO cedeoutCompanyBankApplyDTO)
    {
    	CedeoutCompanyBankApplyEntity cedeoutCompanyBankApplyEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyBankApplyDTO, CedeoutCompanyBankApplyEntity.class);
        if(cedeoutCompanyBankApplyEntity.getCreateTime() == null) {
        	cedeoutCompanyBankApplyEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyBankApplyMapper.insertCedeoutCompanyBankApply(cedeoutCompanyBankApplyEntity);
    }

    /**
     * 修改再保公司银行信息申请
     * 
     * @param cedeoutCompanyBankApplyDTO 再保公司银行信息申请
     * @return 结果
     */
    @Override
    public int updateCedeoutCompanyBankApply(CedeoutCompanyBankApplyDTO cedeoutCompanyBankApplyDTO)
    {
    	CedeoutCompanyBankApplyEntity cedeoutCompanyBankApplyEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyBankApplyDTO, CedeoutCompanyBankApplyEntity.class);
        if(cedeoutCompanyBankApplyEntity.getUpdateTime() == null) {
        	cedeoutCompanyBankApplyEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyBankApplyMapper.updateCedeoutCompanyBankApply(cedeoutCompanyBankApplyEntity);
    }

    /**
     * 批量删除再保公司银行信息申请
     * 
     * @param ids 需要删除的再保公司银行信息申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyBankApplyByIds(Long[] ids)
    {
        return cedeoutCompanyBankApplyMapper.deleteCedeoutCompanyBankApplyByIds(ids);
    }

    /**
     * 删除再保公司银行信息申请信息
     * 
     * @param id 再保公司银行信息申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyBankApplyById(Long id)
    {
        return cedeoutCompanyBankApplyMapper.deleteCedeoutCompanyBankApplyById(id);
    }
    
    
    /**
     * 查询再保公司银行信息轨迹
     * 
     * @param id 再保公司银行信息轨迹主键
     * @return 再保公司银行信息轨迹
     */
    @Override
    public CedeoutCompanyBankTrackDTO selectCedeoutCompanyBankTrackByTrackId(Long id)
    {
        CedeoutCompanyBankTrackEntity cedeoutCompanyBankTrackEntity = cedeoutCompanyBankTrackMapper.selectCedeoutCompanyBankTrackByTrackId(id);
        return ReinsuObjectUtil.convertModel(cedeoutCompanyBankTrackEntity, CedeoutCompanyBankTrackDTO.class);
    }

    /**
     * 查询再保公司银行信息轨迹列表
     * 
     * @param cedeoutCompanyBankTrackQuery 再保公司银行信息轨迹
     * @return 再保公司银行信息轨迹
     */
    @Override
    public List<CedeoutCompanyBankTrackDTO> selectCedeoutCompanyBankTrackList(CedeoutCompanyBankTrackQuery cedeoutCompanyBankTrackQuery)
    {
    	List<CedeoutCompanyBankTrackEntity> cedeoutCompanyBankTrackEntitys = cedeoutCompanyBankTrackMapper.selectCedeoutCompanyBankTrackList(cedeoutCompanyBankTrackQuery);
    	return ReinsuObjectUtil.convertList(cedeoutCompanyBankTrackEntitys, CedeoutCompanyBankTrackDTO.class);
    }

    /**
     * 新增再保公司银行信息轨迹
     * 
     * @param cedeoutCompanyBankTrackDTO 再保公司银行信息轨迹
     * @return 结果
     */
    @Override
    public int insertCedeoutCompanyBankTrack(CedeoutCompanyBankTrackDTO cedeoutCompanyBankTrackDTO)
    {
    	CedeoutCompanyBankTrackEntity cedeoutCompanyBankTrackEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyBankTrackDTO, CedeoutCompanyBankTrackEntity.class);
        if(cedeoutCompanyBankTrackEntity.getCreateTime() == null) {
        	cedeoutCompanyBankTrackEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyBankTrackMapper.insertCedeoutCompanyBankTrack(cedeoutCompanyBankTrackEntity);
    }

    /**
     * 修改再保公司银行信息轨迹
     * 
     * @param cedeoutCompanyBankTrackDTO 再保公司银行信息轨迹
     * @return 结果
     */
    @Override
    public int updateCedeoutCompanyBankTrack(CedeoutCompanyBankTrackDTO cedeoutCompanyBankTrackDTO)
    {
    	CedeoutCompanyBankTrackEntity cedeoutCompanyBankTrackEntity = ReinsuObjectUtil.convertModel(cedeoutCompanyBankTrackDTO, CedeoutCompanyBankTrackEntity.class);
        if(cedeoutCompanyBankTrackEntity.getUpdateTime() == null) {
        	cedeoutCompanyBankTrackEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutCompanyBankTrackMapper.updateCedeoutCompanyBankTrack(cedeoutCompanyBankTrackEntity);
    }

    /**
     * 批量删除再保公司银行信息轨迹
     * 
     * @param trackIds 需要删除的再保公司银行信息轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyBankTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutCompanyBankTrackMapper.deleteCedeoutCompanyBankTrackByTrackIds(trackIds);
    }

    /**
     * 删除再保公司银行信息轨迹信息
     * 
     * @param trackId 再保公司银行信息轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutCompanyBankTrackByTrackId(Long trackId)
    {
        return cedeoutCompanyBankTrackMapper.deleteCedeoutCompanyBankTrackByTrackId(trackId);
    }
}
