package com.reinsurance.service.impl;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.jd.lightning.common.utils.SecurityUtils;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.service.ICedeoutVirtualContractService;
import com.reinsurance.domain.*;
import com.reinsurance.dto.*;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.mapper.*;
import com.reinsurance.query.*;
import com.reinsurance.service.IEntityService;
import com.reinsurance.service.IRedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.utils.DateUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

/**
 * 虚拟合同Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Service
public class CedeoutVirtualContractServiceImpl implements ICedeoutVirtualContractService
{
    @Autowired
    private CedeoutVirtualContractMapper cedeoutVirtualContractMapper;
    
    @Autowired
    private CedeoutVirtualContractApplyMapper cedeoutVirtualContractApplyMapper;
    
    @Autowired
    private CedeoutVirtualContractTrackMapper cedeoutVirtualContractTrackMapper;
    
    @Autowired
    private CedeoutVirtualCompanyMapper cedeoutVirtualCompanyMapper;
    
    @Autowired
    private CedeoutVirtualCompanyApplyMapper cedeoutVirtualCompanyApplyMapper;
    
    @Autowired
    private CedeoutVirtualCompanyTrackMapper cedeoutVirtualCompanyTrackMapper;

    @Autowired
    private IEntityService entityService;

    @Autowired
    private CedeoutCompanyMapper cedeoutCompanyMapper;

    @Autowired
    private CedeoutProgrammeMapper cedeoutProgrammeMapper;

    @Autowired
    private IRedisService redisService;

    /**
     * 查询虚拟合同
     * 
     * @param id 虚拟合同主键
     * @return 虚拟合同
     */
    @Override
    public CedeoutVirtualContractDTO selectCedeoutVirtualContractById(Long id) {
    	CedeoutVirtualContractEntity cedeoutVirtualContractEntity = cedeoutVirtualContractMapper.selectCedeoutVirtualContractById(id);
        CedeoutVirtualContractDTO dto =  ReinsuObjectUtil.convertModel(cedeoutVirtualContractEntity, CedeoutVirtualContractDTO.class);
        List<CedeoutVirtualCompanyDTO> companyDTOList = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyListByVirtualId(id);
        List<CedeoutVirtualCompanyDTO> list = companyDTOList.stream()
                .peek(obj -> obj.setCedeoutScale(obj.getCedeoutScale().multiply(BigDecimal.valueOf(100))))
                .collect(Collectors.toList());
        dto.setVirtualCompanyDTOList(list);
        return dto;
    }

    /**
     * 查询虚拟合同列表
     * 
     * @param cedeoutVirtualContractQuery 虚拟合同
     * @return 虚拟合同
     */
    @Override
    public List<CedeoutVirtualContractDTO> selectCedeoutVirtualContractList(CedeoutVirtualContractQuery cedeoutVirtualContractQuery)
    {
        List<CedeoutVirtualContractEntity> cedeoutVirtualContractEntitys = cedeoutVirtualContractMapper.selectCedeoutVirtualContractList(cedeoutVirtualContractQuery);
        List<CedeoutVirtualContractDTO> dto = ReinsuObjectUtil.convertList(cedeoutVirtualContractEntitys, CedeoutVirtualContractDTO.class);
        if(!CollectionUtils.isEmpty(dto)){
            for (CedeoutVirtualContractDTO virtualContractDTO : dto) {
                CedeoutVirtualCompanyQuery companyQuery = new CedeoutVirtualCompanyQuery();
                companyQuery.setVirtualId(virtualContractDTO.getId());
                List<CedeoutVirtualCompanyEntity> companyEntityList = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(companyQuery);
                StringBuilder shareRatioStr = new StringBuilder();
                for (CedeoutVirtualCompanyEntity virtualCompanyDTO: companyEntityList) {
                    shareRatioStr.append(getCedeoutScaleStr(virtualCompanyDTO.getCedeoutScale()));
                    shareRatioStr.append(",");
                }
                virtualContractDTO.setShareRatio(shareRatioStr.substring(0, shareRatioStr.length() - 1));
            }
        }
        return dto;
    }

    public static String getCedeoutScaleStr(BigDecimal cedeoutScale){
        NumberFormat percentFormat = NumberFormat.getPercentInstance();
        percentFormat.setMinimumFractionDigits(0);
        return percentFormat.format(cedeoutScale);
    }

    /**
     * 新增虚拟合同
     * 
     * @param cedeoutVirtualContractDTO 虚拟合同
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertCedeoutVirtualContract(CedeoutVirtualContractDTO cedeoutVirtualContractDTO) {
        if(CollectionUtils.isEmpty(cedeoutVirtualContractDTO.getVirtualCompanyDTOList())){
            return -1;
        }

        //校验比例之和是否为 100  -3
        List<CedeoutVirtualCompanyDTO> virtualCompanyDTOList = cedeoutVirtualContractDTO.getVirtualCompanyDTOList();
        BigDecimal sumMoney = virtualCompanyDTOList.stream().map(CedeoutVirtualCompanyDTO::getCedeoutScale).reduce(BigDecimal.ZERO,BigDecimal::add);
        if(sumMoney.compareTo(BigDecimal.valueOf(100)) != 0){
            return -3;
        }
        //校验再保公司是否重复   -4
        boolean hasDuplicates = virtualCompanyDTOList.stream()
                .map(CedeoutVirtualCompanyDTO::getCompanyId)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
                .anyMatch(e -> e.getValue() > 1);
        if(hasDuplicates){
            return -4;
        }

        String virtualCode = redisService.getUniqueCode(BasicDataEnums.RedisKeyModule.VIRTUAL_CONTRACT);

        //不可重复
        CedeoutVirtualContractEntity entity1 = cedeoutVirtualContractMapper.selectCedeoutVirtualContractByCode(virtualCode);
        if(entity1 != null){
            return -2;
        }

        CedeoutVirtualContractEntity cedeoutVirtualContractEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualContractDTO, CedeoutVirtualContractEntity.class);
        cedeoutVirtualContractEntity.setVirtualCode(virtualCode);
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        cedeoutVirtualContractEntity.setBatchNo(batchNo);
        cedeoutVirtualContractEntity.setVersion(Long.valueOf(1));
        cedeoutVirtualContractEntity.setIsDel(CedeoutEnums.未删除.getValue());
        cedeoutVirtualContractEntity.setStatus(CedeoutEnums.状态_有效.getValue());
        cedeoutVirtualContractEntity.setCreateBy(SecurityUtils.getUsername());
        cedeoutVirtualContractEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutVirtualContractEntity.setCreateTime(DateUtils.getNowDate());
        cedeoutVirtualContractEntity.setUpdateTime(DateUtils.getNowDate());
        int n = cedeoutVirtualContractMapper.insertCedeoutVirtualContract(cedeoutVirtualContractEntity);
        Long virtualId = cedeoutVirtualContractEntity.getId();
        if(n > 0){
            List<CedeoutVirtualCompanyEntity> entityList = new ArrayList<>();
            for (CedeoutVirtualCompanyDTO virtualCompanyDTO : virtualCompanyDTOList) {
                CedeoutVirtualCompanyEntity entity = new CedeoutVirtualCompanyEntity();
                entity.setVirtualId(virtualId);
                CedeoutCompanyEntity companyEntity = cedeoutCompanyMapper.selectCedeoutCompanyById(virtualCompanyDTO.getCompanyId());
                entity.setCompanyId(companyEntity.getId());
                entity.setCompanyCode(companyEntity.getCompanyCode());
                entity.setCompanyName(companyEntity.getCompanyName());
                entity.setVirtualCode(cedeoutVirtualContractEntity.getVirtualCode());
                entity.setCedeoutScale(virtualCompanyDTO.getCedeoutScale().divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP));
                entity.setBatchNo(batchNo);
                entity.setVersion(Long.valueOf(1));
                entity.setIsDel(CedeoutEnums.未删除.getValue());
                entity.setStatus(CedeoutEnums.状态_有效.getValue());
                entity.setCreateBy(SecurityUtils.getUsername());
                entity.setUpdateBy(SecurityUtils.getUsername());
                entity.setCreateTime(DateUtils.getNowDate());
                entity.setUpdateTime(DateUtils.getNowDate());
                entityList.add(entity);
            }
            //n = cedeoutVirtualCompanyMapper.insertCedeoutVirtualCompanyBatch(entityList);
            n = entityService.insertBatch(entityList);
        }
        return n;
    }

    /**
     * 修改虚拟合同
     * 
     * @param cedeoutVirtualContractDTO 虚拟合同
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateCedeoutVirtualContract(CedeoutVirtualContractDTO cedeoutVirtualContractDTO) {
        //只允许修改名称 和 状态
        if(cedeoutVirtualContractDTO.getStatus() == CedeoutEnums.状态_无效.getValue()){
            //判断是否绑定方案
            CedeoutProgrammeQuery query = new CedeoutProgrammeQuery();
            query.setVirtualCode(cedeoutVirtualContractDTO.getVirtualCode());
            List<CedeoutProgrammeEntity> programmeEntityList = cedeoutProgrammeMapper.selectCedeoutProgrammeList(query);
            if(!CollectionUtils.isEmpty(programmeEntityList)){
                return -5;
            }
        }

        /*if(CollectionUtils.isEmpty(cedeoutVirtualContractDTO.getVirtualCompanyDTOList())){
            return -1;
        }
        CedeoutVirtualContractEntity entity = cedeoutVirtualContractMapper.selectCedeoutVirtualContractById(cedeoutVirtualContractDTO.getId());
        if(!entity.getVirtualCode().equals(cedeoutVirtualContractDTO.getVirtualCode())){
            CedeoutVirtualContractEntity entity1 = cedeoutVirtualContractMapper.selectCedeoutVirtualContractByCode(cedeoutVirtualContractDTO.getVirtualCode());
            if(entity1 != null){
                return -2;
            }
        }
        //校验比例之和是否为 100  -3
        List<CedeoutVirtualCompanyDTO> virtualCompanyDTOList = cedeoutVirtualContractDTO.getVirtualCompanyDTOList();
        BigDecimal sumMoney = virtualCompanyDTOList.stream().map(CedeoutVirtualCompanyDTO::getCedeoutScale).reduce(BigDecimal.ZERO,BigDecimal::add);
        if(sumMoney.compareTo(BigDecimal.valueOf(100)) != 0){
            return -3;
        }
        //校验再保公司是否重复   -4
        boolean hasDuplicates = virtualCompanyDTOList.stream()
                .map(CedeoutVirtualCompanyDTO::getCompanyId)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
                .anyMatch(e -> e.getValue() > 1);
        if(hasDuplicates){
            return -4;
        }

    	CedeoutVirtualContractEntity cedeoutVirtualContractEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualContractDTO, CedeoutVirtualContractEntity.class);
        cedeoutVirtualContractEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutVirtualContractEntity.setUpdateTime(DateUtils.getNowDate());

        cedeoutVirtualCompanyMapper.deleteCedeoutVirtualCompanyByVirtualId(cedeoutVirtualContractDTO.getId());
        List<CedeoutVirtualCompanyEntity> entityList = new ArrayList<>();
        for (CedeoutVirtualCompanyDTO virtualCompanyDTO : virtualCompanyDTOList) {
            CedeoutVirtualCompanyEntity companyEntity = new CedeoutVirtualCompanyEntity();
            companyEntity.setVirtualId(cedeoutVirtualContractDTO.getId());
            CedeoutCompanyEntity companyEntity1 = cedeoutCompanyMapper.selectCedeoutCompanyById(virtualCompanyDTO.getCompanyId());
            companyEntity.setCompanyId(companyEntity1.getId());
            companyEntity.setCompanyCode(companyEntity1.getCompanyCode());
            companyEntity.setVirtualCode(cedeoutVirtualContractDTO.getVirtualCode());
            companyEntity.setCedeoutScale(virtualCompanyDTO.getCedeoutScale().divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP));
            companyEntity.setBatchNo(String.valueOf(CedeoutStrEnums.批次号_新增.getValue()));
            companyEntity.setVersion(Long.valueOf(1));
            companyEntity.setIsDel(CedeoutEnums.未删除.getValue());
            companyEntity.setStatus(CedeoutEnums.状态_有效.getValue());
            companyEntity.setCreateBy(SecurityUtils.getUsername());
            companyEntity.setUpdateBy(SecurityUtils.getUsername());
            companyEntity.setCreateTime(DateUtils.getNowDate());
            companyEntity.setUpdateTime(DateUtils.getNowDate());
            entityList.add(companyEntity);
        }
        int n = entityService.insertBatch(entityList);
        if(n > 0){
            return cedeoutVirtualContractMapper.updateCedeoutVirtualContract(cedeoutVirtualContractEntity);
        }*/

        CedeoutVirtualContractEntity cedeoutVirtualContractEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualContractDTO, CedeoutVirtualContractEntity.class);
        cedeoutVirtualContractEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutVirtualContractEntity.setUpdateTime(DateUtils.getNowDate());
        return cedeoutVirtualContractMapper.updateCedeoutVirtualContract(cedeoutVirtualContractEntity);
    }

    /**
     * 批量删除虚拟合同
     * 
     * @param ids 需要删除的虚拟合同主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualContractByIds(Long[] ids)
    {
        return cedeoutVirtualContractMapper.deleteCedeoutVirtualContractByIds(ids);
    }

    /**
     * 删除虚拟合同信息
     * 
     * @param id 虚拟合同主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualContractById(Long id) {
        //判断是否绑定方案
        CedeoutVirtualContractEntity entity = cedeoutVirtualContractMapper.selectCedeoutVirtualContractById(id);
        CedeoutProgrammeQuery query = new CedeoutProgrammeQuery();
        query.setVirtualCode(entity.getVirtualCode());
        List<CedeoutProgrammeEntity> programmeEntityList = cedeoutProgrammeMapper.selectCedeoutProgrammeList(query);
        if(!CollectionUtils.isEmpty(programmeEntityList)){
            return -1;
        }
        return cedeoutVirtualContractMapper.deleteCedeoutVirtualContractById(id);
    }
    
    
    /**
     * 查询虚拟合同申请
     * 
     * @param id 虚拟合同申请主键
     * @return 虚拟合同申请
     */
    @Override
    public CedeoutVirtualContractApplyDTO selectCedeoutVirtualContractApplyById(Long id) {
    	CedeoutVirtualContractApplyEntity cedeoutVirtualContractApplyEntity = cedeoutVirtualContractApplyMapper.selectCedeoutVirtualContractApplyById(id);
        CedeoutVirtualContractApplyDTO dto =  ReinsuObjectUtil.convertModel(cedeoutVirtualContractApplyEntity, CedeoutVirtualContractApplyDTO.class);
        return dto;
    }

    /**
     * 查询虚拟合同申请列表
     * 
     * @param cedeoutVirtualContractApplyQuery 虚拟合同申请
     * @return 虚拟合同申请
     */
    @Override
    public List<CedeoutVirtualContractApplyDTO> selectCedeoutVirtualContractApplyList(CedeoutVirtualContractApplyQuery cedeoutVirtualContractApplyQuery)
    {
        List<CedeoutVirtualContractApplyEntity> cedeoutVirtualContractApplyEntitys = cedeoutVirtualContractApplyMapper.selectCedeoutVirtualContractApplyList(cedeoutVirtualContractApplyQuery);
        return ReinsuObjectUtil.convertList(cedeoutVirtualContractApplyEntitys, CedeoutVirtualContractApplyDTO.class);
    }

    /**
     * 新增虚拟合同申请
     * 
     * @param cedeoutVirtualContractApplyDTO 虚拟合同申请
     * @return 结果
     */
    @Override
    public int insertCedeoutVirtualContractApply(CedeoutVirtualContractApplyDTO cedeoutVirtualContractApplyDTO)
    {
    	CedeoutVirtualContractApplyEntity cedeoutVirtualContractApplyEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualContractApplyDTO, CedeoutVirtualContractApplyEntity.class);
        if(cedeoutVirtualContractApplyEntity.getCreateTime() == null) {
        	cedeoutVirtualContractApplyEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutVirtualContractApplyMapper.insertCedeoutVirtualContractApply(cedeoutVirtualContractApplyEntity);
    }

    /**
     * 修改虚拟合同申请
     * 
     * @param cedeoutVirtualContractApplyDTO 虚拟合同申请
     * @return 结果
     */
    @Override
    public int updateCedeoutVirtualContractApply(CedeoutVirtualContractApplyDTO cedeoutVirtualContractApplyDTO)
    {
    	CedeoutVirtualContractApplyEntity cedeoutVirtualContractApplyEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualContractApplyDTO, CedeoutVirtualContractApplyEntity.class);
        if(cedeoutVirtualContractApplyEntity.getUpdateTime() == null) {
        	cedeoutVirtualContractApplyEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutVirtualContractApplyMapper.updateCedeoutVirtualContractApply(cedeoutVirtualContractApplyEntity);
    }

    /**
     * 批量删除虚拟合同申请
     * 
     * @param ids 需要删除的虚拟合同申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualContractApplyByIds(Long[] ids)
    {
        return cedeoutVirtualContractApplyMapper.deleteCedeoutVirtualContractApplyByIds(ids);
    }

    /**
     * 删除虚拟合同申请信息
     * 
     * @param id 虚拟合同申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualContractApplyById(Long id)
    {
        return cedeoutVirtualContractApplyMapper.deleteCedeoutVirtualContractApplyById(id);
    }
    
    /**
     * 查询虚拟合同轨迹
     * 
     * @param trackId 虚拟合同轨迹主键
     * @return 虚拟合同轨迹
     */
    @Override
    public CedeoutVirtualContractTrackDTO selectCedeoutVirtualContractTrackByTrackId(Long trackId)
    {
    	CedeoutVirtualContractTrackEntity cedeoutVirtualContractTrackEntity = cedeoutVirtualContractTrackMapper.selectCedeoutVirtualContractTrackByTrackId(trackId);
    	return ReinsuObjectUtil.convertModel(cedeoutVirtualContractTrackEntity, CedeoutVirtualContractTrackDTO.class);
    }

    /**
     * 查询虚拟合同轨迹列表
     * 
     * @param cedeoutVirtualContractTrackQuery 虚拟合同轨迹
     * @return 虚拟合同轨迹
     */
    @Override
    public List<CedeoutVirtualContractTrackDTO> selectCedeoutVirtualContractTrackList(CedeoutVirtualContractTrackQuery cedeoutVirtualContractTrackQuery)
    {
        List<CedeoutVirtualContractTrackEntity> cedeoutVirtualContractTrackEntitys = cedeoutVirtualContractTrackMapper.selectCedeoutVirtualContractTrackList(cedeoutVirtualContractTrackQuery);
        return ReinsuObjectUtil.convertList(cedeoutVirtualContractTrackEntitys, CedeoutVirtualContractTrackDTO.class);
    }

    /**
     * 新增虚拟合同轨迹
     * 
     * @param cedeoutVirtualContractTrackDTO 虚拟合同轨迹
     * @return 结果
     */
    @Override
    public int insertCedeoutVirtualContractTrack(CedeoutVirtualContractTrackDTO cedeoutVirtualContractTrackDTO)
    {
    	CedeoutVirtualContractTrackEntity cedeoutVirtualContractTrackEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualContractTrackDTO, CedeoutVirtualContractTrackEntity.class);
        if(cedeoutVirtualContractTrackEntity.getCreateTime() == null) {
        	cedeoutVirtualContractTrackEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutVirtualContractTrackMapper.insertCedeoutVirtualContractTrack(cedeoutVirtualContractTrackEntity);
    }

    /**
     * 修改虚拟合同轨迹
     * 
     * @param cedeoutVirtualContractTrackDTO 虚拟合同轨迹
     * @return 结果
     */
    @Override
    public int updateCedeoutVirtualContractTrack(CedeoutVirtualContractTrackDTO cedeoutVirtualContractTrackDTO)
    {
    	CedeoutVirtualContractTrackEntity cedeoutVirtualContractTrackEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualContractTrackDTO, CedeoutVirtualContractTrackEntity.class);
        if(cedeoutVirtualContractTrackEntity.getUpdateTime() == null) {
        	cedeoutVirtualContractTrackEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutVirtualContractTrackMapper.updateCedeoutVirtualContractTrack(cedeoutVirtualContractTrackEntity);
    }

    /**
     * 批量删除虚拟合同轨迹
     * 
     * @param trackIds 需要删除的虚拟合同轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualContractTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutVirtualContractTrackMapper.deleteCedeoutVirtualContractTrackByTrackIds(trackIds);
    }

    /**
     * 删除虚拟合同轨迹信息
     * 
     * @param trackId 虚拟合同轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualContractTrackByTrackId(Long trackId)
    {
        return cedeoutVirtualContractTrackMapper.deleteCedeoutVirtualContractTrackByTrackId(trackId);
    }
    
    /**
     * 查询虚拟合同再保公司关系
     * 
     * @param id 虚拟合同再保公司关系主键
     * @return 虚拟合同再保公司关系
     */
    @Override
    public CedeoutVirtualCompanyDTO selectCedeoutVirtualCompanyById(Long id)
    {
    	CedeoutVirtualCompanyEntity cedeoutVirtualCompanyEntity = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyById(id);
    	return ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyEntity, CedeoutVirtualCompanyDTO.class);
    }

    /**
     * 查询虚拟合同再保公司关系列表
     * 
     * @param cedeoutVirtualCompanyQuery 虚拟合同再保公司关系
     * @return 虚拟合同再保公司关系
     */
    @Override
    public List<CedeoutVirtualCompanyDTO> selectCedeoutVirtualCompanyList(CedeoutVirtualCompanyQuery cedeoutVirtualCompanyQuery)
    {
    	List<CedeoutVirtualCompanyEntity> cedeoutVirtualCompanyEntitys = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(cedeoutVirtualCompanyQuery);
    	return ReinsuObjectUtil.convertList(cedeoutVirtualCompanyEntitys, CedeoutVirtualCompanyDTO.class);
    }

    /**
     * 新增虚拟合同再保公司关系
     * 
     * @param cedeoutVirtualCompanyDTO 虚拟合同再保公司关系
     * @return 结果
     */
    @Override
    public int insertCedeoutVirtualCompany(CedeoutVirtualCompanyDTO cedeoutVirtualCompanyDTO)
    {
    	CedeoutVirtualCompanyEntity cedeoutVirtualCompanyEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyDTO, CedeoutVirtualCompanyEntity.class);
    	if(cedeoutVirtualCompanyEntity.getCreateTime() == null) {
    		cedeoutVirtualCompanyEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return cedeoutVirtualCompanyMapper.insertCedeoutVirtualCompany(cedeoutVirtualCompanyEntity);
    }

    /**
     * 修改虚拟合同再保公司关系
     * 
     * @param cedeoutVirtualCompanyDTO 虚拟合同再保公司关系
     * @return 结果
     */
    @Override
    public int updateCedeoutVirtualCompany(CedeoutVirtualCompanyDTO cedeoutVirtualCompanyDTO)
    {
    	CedeoutVirtualCompanyEntity cedeoutVirtualCompanyEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyDTO, CedeoutVirtualCompanyEntity.class);
    	if(cedeoutVirtualCompanyEntity.getUpdateTime() == null) {
    		cedeoutVirtualCompanyEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutVirtualCompanyMapper.updateCedeoutVirtualCompany(cedeoutVirtualCompanyEntity);
    }

    /**
     * 批量删除虚拟合同再保公司关系
     * 
     * @param ids 需要删除的虚拟合同再保公司关系主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualCompanyByIds(Long[] ids)
    {
        return cedeoutVirtualCompanyMapper.deleteCedeoutVirtualCompanyByIds(ids);
    }

    /**
     * 删除虚拟合同再保公司关系信息
     * 
     * @param id 虚拟合同再保公司关系主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualCompanyById(Long id)
    {
        return cedeoutVirtualCompanyMapper.deleteCedeoutVirtualCompanyById(id);
    }
    
    /**
     * 查询虚拟合同再保公司关系申请
     * 
     * @param id 虚拟合同再保公司关系申请主键
     * @return 虚拟合同再保公司关系申请
     */
    @Override
    public CedeoutVirtualCompanyApplyDTO selectCedeoutVirtualCompanyApplyById(Long id)
    {
    	CedeoutVirtualCompanyApplyEntity cedeoutVirtualCompanyApplyEntity = cedeoutVirtualCompanyApplyMapper.selectCedeoutVirtualCompanyApplyById(id);
    	return ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyApplyEntity, CedeoutVirtualCompanyApplyDTO.class);
    }

    /**
     * 查询虚拟合同再保公司关系申请列表
     * 
     * @param cedeoutVirtualCompanyApplyQuery 虚拟合同再保公司关系申请
     * @return 虚拟合同再保公司关系申请
     */
    @Override
    public List<CedeoutVirtualCompanyApplyDTO> selectCedeoutVirtualCompanyApplyList(CedeoutVirtualCompanyApplyQuery cedeoutVirtualCompanyApplyQuery)
    {
    	List<CedeoutVirtualCompanyApplyEntity> cedeoutVirtualCompanyApplyEntitys = cedeoutVirtualCompanyApplyMapper.selectCedeoutVirtualCompanyApplyList(cedeoutVirtualCompanyApplyQuery);
    	return ReinsuObjectUtil.convertList(cedeoutVirtualCompanyApplyEntitys, CedeoutVirtualCompanyApplyDTO.class);
    }

    /**
     * 新增虚拟合同再保公司关系申请
     * 
     * @param cedeoutVirtualCompanyApplyDTO 虚拟合同再保公司关系申请
     * @return 结果
     */
    @Override
    public int insertCedeoutVirtualCompanyApply(CedeoutVirtualCompanyApplyDTO cedeoutVirtualCompanyApplyDTO)
    {
    	CedeoutVirtualCompanyApplyEntity cedeoutVirtualCompanyApplyEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyApplyDTO, CedeoutVirtualCompanyApplyEntity.class);
    	if(cedeoutVirtualCompanyApplyEntity.getCreateTime() == null) {
    		cedeoutVirtualCompanyApplyEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return cedeoutVirtualCompanyApplyMapper.insertCedeoutVirtualCompanyApply(cedeoutVirtualCompanyApplyEntity);
    }

    /**
     * 修改虚拟合同再保公司关系申请
     * 
     * @param cedeoutVirtualCompanyApplyDTO 虚拟合同再保公司关系申请
     * @return 结果
     */
    @Override
    public int updateCedeoutVirtualCompanyApply(CedeoutVirtualCompanyApplyDTO cedeoutVirtualCompanyApplyDTO)
    {
    	CedeoutVirtualCompanyApplyEntity cedeoutVirtualCompanyApplyEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyApplyDTO, CedeoutVirtualCompanyApplyEntity.class);
    	if(cedeoutVirtualCompanyApplyEntity.getUpdateTime() == null) {
    		cedeoutVirtualCompanyApplyEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutVirtualCompanyApplyMapper.updateCedeoutVirtualCompanyApply(cedeoutVirtualCompanyApplyEntity);
    }

    /**
     * 批量删除虚拟合同再保公司关系申请
     * 
     * @param ids 需要删除的虚拟合同再保公司关系申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualCompanyApplyByIds(Long[] ids)
    {
        return cedeoutVirtualCompanyApplyMapper.deleteCedeoutVirtualCompanyApplyByIds(ids);
    }

    /**
     * 删除虚拟合同再保公司关系申请信息
     * 
     * @param id 虚拟合同再保公司关系申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualCompanyApplyById(Long id)
    {
        return cedeoutVirtualCompanyApplyMapper.deleteCedeoutVirtualCompanyApplyById(id);
    }
    
    /**
     * 查询虚拟合同再保公司关系轨迹
     * 
     * @param trackId 虚拟合同再保公司关系轨迹主键
     * @return 虚拟合同再保公司关系轨迹
     */
    @Override
    public CedeoutVirtualCompanyTrackDTO selectCedeoutVirtualCompanyTrackByTrackId(Long trackId)
    {
    	CedeoutVirtualCompanyTrackEntity cedeoutVirtualCompanyTrackEntity = cedeoutVirtualCompanyTrackMapper.selectCedeoutVirtualCompanyTrackByTrackId(trackId);
    	return ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyTrackEntity, CedeoutVirtualCompanyTrackDTO.class);
    }

    /**
     * 查询虚拟合同再保公司关系轨迹列表
     * 
     * @param cedeoutVirtualCompanyTrackQuery 虚拟合同再保公司关系轨迹
     * @return 虚拟合同再保公司关系轨迹
     */
    @Override
    public List<CedeoutVirtualCompanyTrackDTO> selectCedeoutVirtualCompanyTrackList(CedeoutVirtualCompanyTrackQuery cedeoutVirtualCompanyTrackQuery)
    {
    	List<CedeoutVirtualCompanyTrackEntity> cedeoutVirtualCompanyTrackEntitys = cedeoutVirtualCompanyTrackMapper.selectCedeoutVirtualCompanyTrackList(cedeoutVirtualCompanyTrackQuery);
    	return ReinsuObjectUtil.convertList(cedeoutVirtualCompanyTrackEntitys, CedeoutVirtualCompanyTrackDTO.class);
    }

    /**
     * 新增虚拟合同再保公司关系轨迹
     * 
     * @param cedeoutVirtualCompanyTrackDTO 虚拟合同再保公司关系轨迹
     * @return 结果
     */
    @Override
    public int insertCedeoutVirtualCompanyTrack(CedeoutVirtualCompanyTrackDTO cedeoutVirtualCompanyTrackDTO)
    {
    	CedeoutVirtualCompanyTrackEntity cedeoutVirtualCompanyTrackEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyTrackDTO, CedeoutVirtualCompanyTrackEntity.class);
    	if(cedeoutVirtualCompanyTrackEntity.getCreateTime() == null) {
    		cedeoutVirtualCompanyTrackEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return cedeoutVirtualCompanyTrackMapper.insertCedeoutVirtualCompanyTrack(cedeoutVirtualCompanyTrackEntity);
    }

    /**
     * 修改虚拟合同再保公司关系轨迹
     * 
     * @param cedeoutVirtualCompanyTrackDTO 虚拟合同再保公司关系轨迹
     * @return 结果
     */
    @Override
    public int updateCedeoutVirtualCompanyTrack(CedeoutVirtualCompanyTrackDTO cedeoutVirtualCompanyTrackDTO)
    {
    	CedeoutVirtualCompanyTrackEntity cedeoutVirtualCompanyTrackEntity = ReinsuObjectUtil.convertModel(cedeoutVirtualCompanyTrackDTO, CedeoutVirtualCompanyTrackEntity.class);
    	if(cedeoutVirtualCompanyTrackEntity.getUpdateTime() == null) {
    		cedeoutVirtualCompanyTrackEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutVirtualCompanyTrackMapper.updateCedeoutVirtualCompanyTrack(cedeoutVirtualCompanyTrackEntity);
    }

    /**
     * 批量删除虚拟合同再保公司关系轨迹
     * 
     * @param trackIds 需要删除的虚拟合同再保公司关系轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualCompanyTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutVirtualCompanyTrackMapper.deleteCedeoutVirtualCompanyTrackByTrackIds(trackIds);
    }

    /**
     * 删除虚拟合同再保公司关系轨迹信息
     * 
     * @param trackId 虚拟合同再保公司关系轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutVirtualCompanyTrackByTrackId(Long trackId)
    {
        return cedeoutVirtualCompanyTrackMapper.deleteCedeoutVirtualCompanyTrackByTrackId(trackId);
    }
}
