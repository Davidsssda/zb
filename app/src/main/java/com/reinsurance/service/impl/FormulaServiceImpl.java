package com.reinsurance.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.reinsurance.enums.CedeoutStrEnums;
import lombok.extern.slf4j.Slf4j;

import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.exception.ServiceException;
import com.jd.lightning.common.utils.SecurityUtils;
import com.reinsurance.service.ICacheService;
import com.reinsurance.dto.*;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.mapper.*;
import com.reinsurance.utils.FormulaItemUtil;
import com.reinsurance.utils.ReinsuJsonUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.reinsurance.query.FormulaApplyQuery;
import com.reinsurance.query.FormulaItemApplyQuery;
import com.reinsurance.query.FormulaItemQuery;
import com.reinsurance.query.FormulaItemTrackQuery;
import com.reinsurance.query.FormulaQuery;
import com.reinsurance.query.FormulaTrackQuery;
import com.reinsurance.query.LiabilityFormulaApplyQuery;
import com.reinsurance.query.LiabilityFormulaQuery;
import com.reinsurance.query.LiabilityFormulaTrackQuery;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.domain.FormulaApplyEntity;
import com.reinsurance.domain.FormulaEntity;
import com.reinsurance.domain.FormulaItemApplyEntity;
import com.reinsurance.domain.FormulaItemEntity;
import com.reinsurance.domain.FormulaItemTrackEntity;
import com.reinsurance.domain.FormulaTrackEntity;
import com.reinsurance.domain.LiabilityFormulaApplyEntity;
import com.reinsurance.domain.LiabilityFormulaEntity;
import com.reinsurance.domain.LiabilityFormulaTrackEntity;
import com.reinsurance.service.IFormulaService;

/**
 * 计算公式Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Slf4j
@Service
public class FormulaServiceImpl implements IFormulaService 
{
    @Autowired
    private FormulaMapper formulaMapper;
    
    @Autowired
    private FormulaApplyMapper formulaApplyMapper;
    
    @Autowired
    private FormulaTrackMapper formulaTrackMapper;
    
    @Autowired
    private FormulaItemMapper formulaItemMapper;
    
    @Autowired
    private FormulaItemApplyMapper formulaItemApplyMapper;
    
    @Autowired
    private FormulaItemTrackMapper formulaItemTrackMapper;
    
    @Autowired
    private LiabilityFormulaMapper liabilityFormulaMapper;
    
    @Autowired
    private LiabilityFormulaApplyMapper liabilityFormulaApplyMapper;
    
    @Autowired
    private LiabilityFormulaTrackMapper liabilityFormulaTrackMapper;
    
    @Autowired
    private ICacheService cacheService;
    
    /**
     * 查询计算公式
     * 
     * @param id 计算公式主键
     * @return 计算公式
     */
    @Override
    public FormulaDTO selectFormulaById(Long id)
    {
    	
    	FormulaEntity entity = formulaMapper.selectFormulaById(id);
    	return ReinsuObjectUtil.convertModel(entity, FormulaDTO.class);
    }

    /**
     * 查询计算公式列表
     * 
     * @param formulaQuery 计算公式
     * @return 计算公式
     */
    @Override
    public List<FormulaDTO> selectFormulaList(FormulaQuery formulaQuery)
    {
    	List<FormulaEntity> entitys = formulaMapper.selectFormulaList(formulaQuery);
    	return ReinsuObjectUtil.convertList(entitys, FormulaDTO.class);
    }

    /**
     * 新增计算公式
     * 
     * @param formulaDTO 计算公式
     * @return 结果
     */
    @Override
    public int insertFormula(FormulaDTO formulaDTO)
    {
    	formulaDTO.setBatchNo(DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5));
    	formulaDTO.setVersion(0L);
        //生成公式编码
        Date nowDate = DateUtils.getNowDate();
        String username = SecurityUtils.getUsername();
        formulaDTO.setCreateBy(username);
        formulaDTO.setUpdateBy(username);
        formulaDTO.setCreateTime(nowDate);
        formulaDTO.setUpdateTime(nowDate);
        if(formulaDTO.getFormulaType().equals(BasicDataEnums.FormulaType.风险保额.getCode())){
            formulaDTO.setFormulaCode("F" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN));
            formulaDTO.setFormulaBigType(CedeoutEnums.计算大类_风险保额.getValue());
        }else if(formulaDTO.getFormulaType().equals(BasicDataEnums.FormulaType.理赔摊回.getCode())){
            formulaDTO.setFormulaCode("C" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN));
            formulaDTO.setFormulaBigType(CedeoutEnums.计算大类_理赔摊回.getValue() );
        }else{
            formulaDTO.setFormulaCode("T" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN));
            formulaDTO.setFormulaBigType(CedeoutEnums.计算大类_其他.getValue() );
        }
    	FormulaEntity formulaEntity = ReinsuObjectUtil.convertModel(formulaDTO, FormulaEntity.class);
        int result = formulaMapper.insertFormula(formulaEntity);
        if(result > 0) {
        	formulaDTO.setId(formulaEntity.getId());
        	cacheService.setFormula(formulaDTO);
        }
        return result;
    }

    /**
     * 修改计算公式
     * 
     * @param formulaDTO 计算公式
     * @return 结果
     */
    @Override
    public int updateFormula(FormulaDTO formulaDTO)
    {
        FormulaEntity oldFormulaEntity = formulaMapper.selectFormulaById(formulaDTO.getId());
        if (ObjectUtil.isNull(oldFormulaEntity)) { throw new ServiceException("未找到公式配置数据，请刷新后重试"); }
        formulaDTO.setUpdateTime(DateUtils.getNowDate());
        formulaDTO.setUpdateBy(SecurityUtils.getUsername());
        formulaDTO.setVersion(oldFormulaEntity.getVersion() + 1);
        FormulaEntity formulaEntity = ReinsuObjectUtil.convertModel(formulaDTO, FormulaEntity.class);
        int result = formulaMapper.updateFormula(formulaEntity);
        if(result > 0) {
        	cacheService.setFormula(formulaDTO);
        }
        return result;
    }

    /**
     * 批量删除计算公式
     * 
     * @param ids 需要删除的计算公式主键
     * @return 结果
     */
    @Override
    public int deleteFormulaByIds(Long[] ids)
    {
    	int result = 0;
    	List<FormulaEntity> formulas = formulaMapper.selectFormulaByIds(ids);
    	result = formulaMapper.deleteFormulaByIds(ids);
    	for(FormulaEntity formula : formulas) {
    		cacheService.cleanFormula(formula.getFormulaCode());
    	}
        return result;
    }

    /**
     * 删除计算公式信息
     * 
     * @param id 计算公式主键
     * @return 结果
     */
    @Override
    public int deleteFormulaById(Long id)
    {
    	int result = 0;
    	FormulaEntity formula = formulaMapper.selectFormulaById(id);
    	if(formula != null) {
    		result = formulaMapper.deleteFormulaById(id);
    		cacheService.cleanFormula(formula.getFormulaCode());
    	}
    	result = formulaMapper.deleteFormulaById(id);
        return result;
    }
    
    /**
     * 查询计算公式申请
     * 
     * @param id 计算公式申请主键
     * @return 计算公式申请
     */
    @Override
    public FormulaApplyDTO selectFormulaApplyById(Long id)
    {
    	FormulaApplyEntity entity = formulaApplyMapper.selectFormulaApplyById(id);
    	return ReinsuObjectUtil.convertModel(entity, FormulaApplyDTO.class);
    }

    /**
     * 查询计算公式申请列表
     * 
     * @param formulaApplyQuery 计算公式申请
     * @return 计算公式申请
     */
    @Override
    public List<FormulaApplyDTO> selectFormulaApplyList(FormulaApplyQuery formulaApplyQuery)
    {
    	List<FormulaApplyEntity> entitys = formulaApplyMapper.selectFormulaApplyList(formulaApplyQuery);
    	return ReinsuObjectUtil.convertList(entitys, FormulaApplyDTO.class);
    }

    /**
     * 新增计算公式申请
     * 
     * @param formulaApplyDTO 计算公式申请
     * @return 结果
     */
    @Override
    public int insertFormulaApply(FormulaApplyDTO formulaApplyDTO)
    {
    	FormulaApplyEntity entity = ReinsuObjectUtil.convertModel(formulaApplyDTO, FormulaApplyEntity.class);
    	if(entity.getCreateTime() == null) {
    		entity.setCreateTime(DateUtils.getNowDate());
    	}
        return formulaApplyMapper.insertFormulaApply(entity);
    }

    /**
     * 修改计算公式申请
     * 
     * @param formulaApplyDTO 计算公式申请
     * @return 结果
     */
    @Override
    public int updateFormulaApply(FormulaApplyDTO formulaApplyDTO)
    {
    	FormulaApplyEntity entity = ReinsuObjectUtil.convertModel(formulaApplyDTO, FormulaApplyEntity.class);
    	if(entity.getUpdateTime() == null) {
    		entity.setUpdateTime(DateUtils.getNowDate());
    	}
        return formulaApplyMapper.updateFormulaApply(entity);
    }

    /**
     * 批量删除计算公式申请
     * 
     * @param ids 需要删除的计算公式申请主键
     * @return 结果
     */
    @Override
    public int deleteFormulaApplyByIds(Long[] ids)
    {
        return formulaApplyMapper.deleteFormulaApplyByIds(ids);
    }

    /**
     * 删除计算公式申请信息
     * 
     * @param id 计算公式申请主键
     * @return 结果
     */
    @Override
    public int deleteFormulaApplyById(Long id)
    {
        return formulaApplyMapper.deleteFormulaApplyById(id);
    }
    
    /**
     * 查询计算公式轨迹
     * 
     * @param trackId 计算公式轨迹主键
     * @return 计算公式轨迹
     */
    @Override
    public FormulaTrackDTO selectFormulaTrackByTrackId(Long trackId)
    {
        FormulaTrackEntity entity = formulaTrackMapper.selectFormulaTrackByTrackId(trackId);
    	return ReinsuObjectUtil.convertModel(entity, FormulaTrackDTO.class);
    }

    /**
     * 查询计算公式轨迹列表
     * 
     * @param formulaTrackQuery 计算公式轨迹
     * @return 计算公式轨迹
     */
    @Override
    public List<FormulaTrackDTO> selectFormulaTrackList(FormulaTrackQuery formulaTrackQuery)
    {
    	List<FormulaTrackEntity> entitys = formulaTrackMapper.selectFormulaTrackList(formulaTrackQuery);
    	return ReinsuObjectUtil.convertList(entitys, FormulaTrackDTO.class);
    }

    /**
     * 新增计算公式轨迹
     * 
     * @param formulaTrackDTO 计算公式轨迹
     * @return 结果
     */
    @Override
    public int insertFormulaTrack(FormulaTrackDTO formulaTrackDTO)
    {
    	FormulaTrackEntity entity = ReinsuObjectUtil.convertModel(formulaTrackDTO, FormulaTrackEntity.class);
    	if(entity.getCreateTime() == null) {
    		entity.setCreateTime(DateUtils.getNowDate());
    	}
        return formulaTrackMapper.insertFormulaTrack(entity);
    }

    /**
     * 修改计算公式轨迹
     * 
     * @param formulaTrackDTO 计算公式轨迹
     * @return 结果
     */
    @Override
    public int updateFormulaTrack(FormulaTrackDTO formulaTrackDTO)
    {
    	FormulaTrackEntity entity = ReinsuObjectUtil.convertModel(formulaTrackDTO, FormulaTrackEntity.class);
    	if(entity.getUpdateTime() == null) {
    		entity.setUpdateTime(DateUtils.getNowDate());
    	}
        return formulaTrackMapper.updateFormulaTrack(entity);
    }

    /**
     * 批量删除计算公式轨迹
     * 
     * @param trackIds 需要删除的计算公式轨迹主键
     * @return 结果
     */
    @Override
    public int deleteFormulaTrackByTrackIds(Long[] trackIds)
    {
        return formulaTrackMapper.deleteFormulaTrackByTrackIds(trackIds);
    }

    /**
     * 删除计算公式轨迹信息
     * 
     * @param trackId 计算公式轨迹主键
     * @return 结果
     */
    @Override
    public int deleteFormulaTrackByTrackId(Long trackId)
    {
        return formulaTrackMapper.deleteFormulaTrackByTrackId(trackId);
    }
    
    /**
     * 查询公式项
     * 
     * @param id 公式项主键
     * @return 公式项
     */
    @Override
    public FormulaItemDTO selectFormulaItemById(Long id)
    {
    	FormulaItemEntity entity = formulaItemMapper.selectFormulaItemById(id);
        return ReinsuObjectUtil.convertModel(entity, FormulaItemDTO.class);
    }

    /**
     * 查询公式项列表
     * 
     * @param formulaItemQuery 公式项
     * @return 公式项
     */
    @Override
    public List<FormulaItemDTO> selectFormulaItemList(FormulaItemQuery formulaItemQuery)
    {
    	List<FormulaItemEntity> entitys = formulaItemMapper.selectFormulaItemList(formulaItemQuery);
    	return ReinsuObjectUtil.convertList(entitys, FormulaItemDTO.class);
    }

    /**
     * 新增公式项
     * 
     * @param formulaItemDTO 公式项
     * @return 结果
     */
    @Override
    public int insertFormulaItem(FormulaItemDTO formulaItemDTO)
    {
        FormulaItemEntity entity = ReinsuObjectUtil.convertModel(formulaItemDTO, FormulaItemEntity.class);
        Date nowDate = DateUtils.getNowDate();
        String username = SecurityUtils.getUsername();
        entity.setBatchNo(DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5));
        entity.setVersion(0L);
        //生成计算项编码
        entity.setItemCode("FI" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN));
        entity.setCreateBy(username);
        entity.setCreateTime(nowDate);
        entity.setUpdateBy(username);
        entity.setUpdateTime(nowDate);
        return formulaItemMapper.insertFormulaItem(entity);
    }

    /**
     * 修改公式项
     * 
     * @param formulaItemDTO 公式项
     * @return 结果
     */
    @Override
    public int updateFormulaItem(FormulaItemDTO formulaItemDTO)
    {
        FormulaItemEntity oldFormulaItemEntity = formulaItemMapper.selectFormulaItemById(formulaItemDTO.getId());
        if (ObjectUtil.isNull(oldFormulaItemEntity)) { throw new ServiceException("未找到准备金因子数据，请刷新后重试"); }
        FormulaItemEntity formulaItemEntity = ReinsuObjectUtil.convertModel(formulaItemDTO, FormulaItemEntity.class);
        formulaItemEntity.setUpdateTime(DateUtils.getNowDate());
        formulaItemEntity.setUpdateBy(SecurityUtils.getUsername());
        formulaItemEntity.setVersion(oldFormulaItemEntity.getVersion() + 1);
        return formulaItemMapper.updateFormulaItem(formulaItemEntity);
    }

    /**
     * 批量删除公式项
     * 
     * @param ids 需要删除的公式项主键
     * @return 结果
     */
    @Override
    public int deleteFormulaItemByIds(Long[] ids)
    {
        return formulaItemMapper.deleteFormulaItemByIds(ids);
    }

    /**
     * 删除公式项信息
     * 
     * @param id 公式项主键
     * @return 结果
     */
    @Override
    public int deleteFormulaItemById(Long id)
    {
        return formulaItemMapper.deleteFormulaItemById(id);
    }
    
    /**
     * 查询公式项申请
     * 
     * @param id 公式项申请主键
     * @return 公式项申请
     */
    @Override
    public FormulaItemApplyDTO selectFormulaItemApplyById(Long id)
    {
    	FormulaItemApplyEntity entity = formulaItemApplyMapper.selectFormulaItemApplyById(id);
        return ReinsuObjectUtil.convertModel(entity, FormulaItemApplyDTO.class);
    }

    /**
     * 查询公式项申请列表
     * 
     * @param formulaItemApplyQuery 公式项申请
     * @return 公式项申请
     */
    @Override
    public List<FormulaItemApplyDTO> selectFormulaItemApplyList(FormulaItemApplyQuery formulaItemApplyQuery)
    {
    	List<FormulaItemApplyEntity> entitys = formulaItemApplyMapper.selectFormulaItemApplyList(formulaItemApplyQuery);
    	return ReinsuObjectUtil.convertList(entitys, FormulaItemApplyDTO.class);
    }

    /**
     * 新增公式项申请
     * 
     * @param formulaItemApplyDTO 公式项申请
     * @return 结果
     */
    @Override
    public int insertFormulaItemApply(FormulaItemApplyDTO formulaItemApplyDTO)
    {
        FormulaItemApplyEntity entity = ReinsuObjectUtil.convertModel(formulaItemApplyDTO, FormulaItemApplyEntity.class);
    	if(entity.getCreateTime() == null) {
    		entity.setCreateTime(DateUtils.getNowDate());
    	}
        return formulaItemApplyMapper.insertFormulaItemApply(entity);
    }

    /**
     * 修改公式项申请
     * 
     * @param formulaItemApplyDTO 公式项申请
     * @return 结果
     */
    @Override
    public int updateFormulaItemApply(FormulaItemApplyDTO formulaItemApplyDTO)
    {
        FormulaItemApplyEntity entity = ReinsuObjectUtil.convertModel(formulaItemApplyDTO, FormulaItemApplyEntity.class);
    	if(entity.getUpdateTime() == null) {
    		entity.setUpdateTime(DateUtils.getNowDate());
    	}
        return formulaItemApplyMapper.updateFormulaItemApply(entity);
    }
    
    /**
     * 批量删除公式项申请
     * 
     * @param ids 需要删除的公式项申请主键
     * @return 结果
     */
    @Override
    public int deleteFormulaItemApplyByIds(Long[] ids)
    {
        return formulaItemApplyMapper.deleteFormulaItemApplyByIds(ids);
    }

    /**
     * 删除公式项申请信息
     * 
     * @param id 公式项申请主键
     * @return 结果
     */
    @Override
    public int deleteFormulaItemApplyById(Long id)
    {
        return formulaItemApplyMapper.deleteFormulaItemApplyById(id);
    }
    
    /**
     * 查询公式项
     * 
     * @param trackId 公式项主键
     * @return 公式项
     */
    @Override
    public FormulaItemTrackDTO selectFormulaItemTrackByTrackId(Long trackId)
    {
    	FormulaItemTrackEntity entity = formulaItemTrackMapper.selectFormulaItemTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(entity, FormulaItemTrackDTO.class);
    }

    /**
     * 查询公式项列表
     * 
     * @param formulaItemTrackQuery 公式项
     * @return 公式项
     */
    @Override
    public List<FormulaItemTrackDTO> selectFormulaItemTrackList(FormulaItemTrackQuery formulaItemTrackQuery)
    {
    	List<FormulaItemTrackEntity> entitys = formulaItemTrackMapper.selectFormulaItemTrackList(formulaItemTrackQuery);
    	return ReinsuObjectUtil.convertList(entitys, FormulaItemTrackDTO.class);
    }

    /**
     * 新增公式项
     * 
     * @param formulaItemTrackDTO 公式项
     * @return 结果
     */
    @Override
    public int insertFormulaItemTrack(FormulaItemTrackDTO formulaItemTrackDTO)
    {
        FormulaItemTrackEntity entity = ReinsuObjectUtil.convertModel(formulaItemTrackDTO, FormulaItemTrackEntity.class);
    	if(entity.getCreateTime() == null) {
    		entity.setCreateTime(DateUtils.getNowDate());
    	}
        return formulaItemTrackMapper.insertFormulaItemTrack(entity);
    }

    /**
     * 修改公式项
     * 
     * @param formulaItemTrackDTO 公式项
     * @return 结果
     */
    @Override
    public int updateFormulaItemTrack(FormulaItemTrackDTO formulaItemTrackDTO)
    {
        FormulaItemTrackEntity entity = ReinsuObjectUtil.convertModel(formulaItemTrackDTO, FormulaItemTrackEntity.class);
    	if(entity.getUpdateTime() == null) {
    		entity.setUpdateTime(DateUtils.getNowDate());
    	}
        return formulaItemTrackMapper.updateFormulaItemTrack(entity);
    }

    /**
     * 批量删除公式项轨迹
     * 
     * @param trackIds 需要删除的公式项轨迹主键
     * @return 结果
     */
    @Override
    public int deleteFormulaItemTrackByTrackIds(Long[] trackIds)
    {
        return formulaItemTrackMapper.deleteFormulaItemTrackByTrackIds(trackIds);
    }

    /**
     * 删除公式项轨迹信息
     * 
     * @param trackId 公式项轨迹主键
     * @return 结果
     */
    @Override
    public int deleteFormulaItemTrackByTrackId(Long trackId)
    {
        return formulaItemTrackMapper.deleteFormulaItemTrackByTrackId(trackId);
    }
    
    /**
     * 查询险种公式
     * 
     * @param id 险种公式主键
     * @return 险种公式
     */
    @Override
    public LiabilityFormulaDTO selectLiabilityFormulaById(Long id)
    {
    	LiabilityFormulaEntity entity = liabilityFormulaMapper.selectLiabilityFormulaById(id);
    	return ReinsuObjectUtil.convertModel(entity, LiabilityFormulaDTO.class);
    }

    /**
     * 查询险种公式列表
     * 
     * @param liabilityFormulaQuery 险种公式
     * @return 险种公式
     */
    @Override
    public List<LiabilityFormulaDTO> selectLiabilityFormulaList(LiabilityFormulaQuery liabilityFormulaQuery)
    {
        List<LiabilityFormulaEntity> liabilityFormulas = liabilityFormulaMapper.selectLiabilityFormulaList(liabilityFormulaQuery);
        List<LiabilityFormulaDTO> liabilityFormulaList = ReinsuObjectUtil.convertList(liabilityFormulas, LiabilityFormulaDTO.class);
        for (LiabilityFormulaDTO liabilityFormula : liabilityFormulaList) {
        	FormulaDTO formula = cacheService.getFormula(liabilityFormula.getFormulaCode());
            if (formula != null) {
                liabilityFormula.setFormulaBigType(formula.getFormulaBigType());//算法大类
                liabilityFormula.setFormulaType(formula.getFormulaType());//算法类型
                liabilityFormula.setFormulaText(formula.getFormulaText());//公式
            }
        }
        return liabilityFormulaList;
    }
    
    /**
     * 新增险种公式
     * 
     * @param liabilityFormulaDTO 险种公式
     * @return 结果
     */
    @Override
    public int insertLiabilityFormula(LiabilityFormulaDTO liabilityFormulaDTO)
    {
        //数据校验
        if (BasicDataEnums.Status.STATUS_0.getCode().equals(liabilityFormulaDTO.getStatus())) {
            checkLiabilityFormula(liabilityFormulaDTO);
        }
        Date nowDate = DateUtils.getNowDate();
        String username = SecurityUtils.getUsername();
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        liabilityFormulaDTO.setBatchNo(batchNo);
        liabilityFormulaDTO.setVersion(0L);
        liabilityFormulaDTO.setStatus(BasicDataEnums.Status.STATUS_0.getCode());
        liabilityFormulaDTO.setCreateBy(username);
        liabilityFormulaDTO.setCreateTime(nowDate);
        liabilityFormulaDTO.setUpdateBy(username);
        liabilityFormulaDTO.setUpdateTime(nowDate);
        LiabilityFormulaEntity entity = ReinsuObjectUtil.convertModel(liabilityFormulaDTO, LiabilityFormulaEntity.class);
        int result = liabilityFormulaMapper.insertLiabilityFormula(entity);
        if(result > 0) {
        	liabilityFormulaDTO.setId(entity.getId());
            cacheService.setLiabilityFormula(liabilityFormulaDTO);;
        }
        return result;
    }

    /**
     * 修改险种公式
     * 
     * @param liabilityFormulaDTO 险种公式
     * @return 结果
     */
    @Override
    public int updateLiabilityFormula(LiabilityFormulaDTO liabilityFormulaDTO)
    {
        //数据校验
        if (BasicDataEnums.Status.STATUS_0.getCode().equals(liabilityFormulaDTO.getStatus())) {
            checkLiabilityFormula(liabilityFormulaDTO);
        }
        LiabilityFormulaEntity oldLiabilityFormulaEntity = liabilityFormulaMapper.selectLiabilityFormulaById(liabilityFormulaDTO.getId());
        if (ObjectUtil.isNull(oldLiabilityFormulaEntity)) { throw new ServiceException("未找到险种公式数据，请刷新后重试"); }
        liabilityFormulaDTO.setUpdateTime(DateUtils.getNowDate());
        liabilityFormulaDTO.setUpdateBy(SecurityUtils.getUsername());
        liabilityFormulaDTO.setVersion(oldLiabilityFormulaEntity.getVersion() + 1);
        LiabilityFormulaEntity entity = ReinsuObjectUtil.convertModel(liabilityFormulaDTO, LiabilityFormulaEntity.class);
        int result = liabilityFormulaMapper.updateLiabilityFormula(entity);
        if(result > 0) {
            cacheService.setLiabilityFormula(liabilityFormulaDTO);;
        }
        return result;
    }

    /**
     * 险种算法新增/修改校验
     */
    private void checkLiabilityFormula(LiabilityFormulaDTO liabilityFormulaDTO) {
        LiabilityFormulaQuery query = new LiabilityFormulaQuery();
        query.setRiskCode(liabilityFormulaDTO.getRiskCode());
        query.setLiabilityCode(liabilityFormulaDTO.getLiabilityCode());
        query.setFormulaType(liabilityFormulaDTO.getFormulaType());
        query.setStatus(BasicDataEnums.Status.STATUS_0.getCode());
        if(liabilityFormulaDTO.getFormulaType().equals(CedeoutStrEnums.算法类型_风险保额.getValue())){
            query.setPayendExpire(liabilityFormulaDTO.getPayendExpire());
            query.setSupportPlan(liabilityFormulaDTO.getSupportPlan());
        }else{
            liabilityFormulaDTO.setMinAge(CedeoutEnums.最小值_0.getValue());
            liabilityFormulaDTO.setMaxAge(CedeoutEnums.最大值_1000.getValue());
            liabilityFormulaDTO.setMinPolicyYear(CedeoutEnums.最小值_0.getValue());
            liabilityFormulaDTO.setMaxPolicyYear(CedeoutEnums.最大值_1000.getValue());
        }
        List<LiabilityFormulaEntity> liabilityFormulaEntities = liabilityFormulaMapper.selectLiabilityFormulaList(query);
        //如果已有其他数据项，校验是否有交集
        if (CollUtil.isNotEmpty(liabilityFormulaEntities)) {
            if(liabilityFormulaDTO.getFormulaType().equals(CedeoutStrEnums.算法类型_风险保额.getValue())){
                //年龄
                Integer newMinAge = liabilityFormulaDTO.getMinAge();
                Integer newMaxAge = liabilityFormulaDTO.getMaxAge();

                for (LiabilityFormulaEntity formulaEntity : liabilityFormulaEntities) {
                    //校验年龄区间是否交集
                    Integer oldMinAge = formulaEntity.getMinAge();
                    Integer oldMaxAge = formulaEntity.getMaxAge();
                    if (newMinAge <= oldMaxAge && newMaxAge >= oldMinAge) {
                        throw new ServiceException("风险保额算法类型： 该险种 + 责任有数据与当前年龄段有交集，交集数据年龄段为：" + newMinAge + "~" + newMaxAge);
                    }
                }
            }else{
                throw new ServiceException("理赔摊回算法类型： 该险种和责任编码已在其他公式中使用!");
            }
        }
    }

    /**
     * 批量删除险种公式
     * 
     * @param ids 需要删除的险种公式主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityFormulaByIds(Long[] ids)
    {
    	int result = 0;
    	result = liabilityFormulaMapper.deleteLiabilityFormulaByIds(ids);
    	cacheService.cleanLiabilityFormula(ids);
        return result;
    }

    /**
     * 删除险种公式
     * 
     * @param id 险种公式主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityFormulaById(Long id)
    {
    	int result = liabilityFormulaMapper.deleteLiabilityFormulaById(id);
    	cacheService.cleanLiabilityFormula(new Long[] {id});
        return result;
    }
    
    /**
     * 查询险种公式申请
     * 
     * @param id 险种公式申请主键
     * @return 险种公式申请
     */
    @Override
    public LiabilityFormulaApplyDTO selectLiabilityFormulaApplyById(Long id)
    {
    	LiabilityFormulaApplyEntity entity = liabilityFormulaApplyMapper.selectLiabilityFormulaApplyById(id);
    	return ReinsuObjectUtil.convertModel(entity, LiabilityFormulaApplyDTO.class);
    }

    /**
     * 查询险种公式申请列表
     * 
     * @param liabilityFormulaApplyQuery 险种公式申请
     * @return 险种公式申请
     */
    @Override
    public List<LiabilityFormulaApplyDTO> selectLiabilityFormulaApplyList(LiabilityFormulaApplyQuery liabilityFormulaApplyQuery)
    {
        List<LiabilityFormulaApplyEntity> entitys = liabilityFormulaApplyMapper.selectLiabilityFormulaApplyList(liabilityFormulaApplyQuery);
        return ReinsuObjectUtil.convertList(entitys, LiabilityFormulaApplyDTO.class);
    }

    /**
     * 新增险种公式申请
     * 
     * @param liabilityFormulaApplyDTO 险种公式申请
     * @return 结果
     */
    @Override
    public int insertLiabilityFormulaApply(LiabilityFormulaApplyDTO liabilityFormulaApplyDTO)
    {
    	LiabilityFormulaApplyEntity entity = ReinsuObjectUtil.convertModel(liabilityFormulaApplyDTO, LiabilityFormulaApplyEntity.class);
    	if(entity.getCreateTime() == null) {
    		entity.setCreateTime(DateUtils.getNowDate());
    	}
        return liabilityFormulaApplyMapper.insertLiabilityFormulaApply(entity);
    }

    /**
     * 修改险种公式申请
     * 
     * @param liabilityFormulaApplyDTO 险种公式申请
     * @return 结果
     */
    @Override
    public int updateLiabilityFormulaApply(LiabilityFormulaApplyDTO liabilityFormulaApplyDTO)
    {
        LiabilityFormulaApplyEntity entity = ReinsuObjectUtil.convertModel(liabilityFormulaApplyDTO, LiabilityFormulaApplyEntity.class);
    	if(entity.getUpdateTime() == null) {
    		entity.setUpdateTime(DateUtils.getNowDate());
    	}
        return liabilityFormulaApplyMapper.updateLiabilityFormulaApply(entity);
    }

    /**
     * 批量删除险种公式申请
     * 
     * @param ids 需要删除的险种公式申请主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityFormulaApplyByIds(Long[] ids)
    {
        return liabilityFormulaApplyMapper.deleteLiabilityFormulaApplyByIds(ids);
    }

    /**
     * 删除险种公式申请信息
     * 
     * @param id 险种公式申请主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityFormulaApplyById(Long id)
    {
        return liabilityFormulaApplyMapper.deleteLiabilityFormulaApplyById(id);
    }
    
    /**
     * 查询险种公式轨迹
     * 
     * @param trackId 险种公式轨迹主键
     * @return 险种公式轨迹
     */
    @Override
    public LiabilityFormulaTrackDTO selectLiabilityFormulaTrackByTrackId(Long trackId)
    {
    	LiabilityFormulaTrackEntity entity = liabilityFormulaTrackMapper.selectLiabilityFormulaTrackByTrackId(trackId);
    	return ReinsuObjectUtil.convertModel(entity, LiabilityFormulaTrackDTO.class);
    }

    /**
     * 查询险种公式轨迹列表
     * 
     * @param liabilityFormulaTrackQuery 险种公式轨迹
     * @return 险种公式轨迹
     */
    @Override
    public List<LiabilityFormulaTrackDTO> selectLiabilityFormulaTrackList(LiabilityFormulaTrackQuery liabilityFormulaTrackQuery)
    {
        List<LiabilityFormulaTrackEntity> entitys = liabilityFormulaTrackMapper.selectLiabilityFormulaTrackList(liabilityFormulaTrackQuery);
        return ReinsuObjectUtil.convertList(entitys, LiabilityFormulaTrackDTO.class);
    }

    /**
     * 新增险种公式轨迹
     * 
     * @param liabilityFormulaTrackDTO 险种公式轨迹
     * @return 结果
     */
    @Override
    public int insertLiabilityFormulaTrack(LiabilityFormulaTrackDTO liabilityFormulaTrackDTO)
    {
    	LiabilityFormulaTrackEntity entity = ReinsuObjectUtil.convertModel(liabilityFormulaTrackDTO, LiabilityFormulaTrackEntity.class);
    	if(entity.getCreateTime() == null) {
    		entity.setCreateTime(DateUtils.getNowDate());
    	}
        return liabilityFormulaTrackMapper.insertLiabilityFormulaTrack(entity);
    }

    /**
     * 修改险种公式轨迹
     * 
     * @param liabilityFormulaTrackDTO 险种公式轨迹
     * @return 结果
     */
    @Override
    public int updateLiabilityFormulaTrack(LiabilityFormulaTrackDTO liabilityFormulaTrackDTO)
    {
        LiabilityFormulaTrackEntity entity = ReinsuObjectUtil.convertModel(liabilityFormulaTrackDTO, LiabilityFormulaTrackEntity.class);
    	if(entity.getUpdateTime() == null) {
    		entity.setUpdateTime(DateUtils.getNowDate());
    	}
        return liabilityFormulaTrackMapper.updateLiabilityFormulaTrack(entity);
    }

    /**
     * 批量删除险种公式轨迹
     * 
     * @param trackIds 需要删除的险种公式轨迹主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityFormulaTrackByTrackIds(Long[] trackIds)
    {
        return liabilityFormulaTrackMapper.deleteLiabilityFormulaTrackByTrackIds(trackIds);
    }

    /**
     * 删除险种公式轨迹信息
     * 
     * @param trackId 险种公式轨迹主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityFormulaTrackByTrackId(Long trackId)
    {
        return liabilityFormulaTrackMapper.deleteLiabilityFormulaTrackByTrackId(trackId);
    }


    /**
     * 获取唯一的公式并计算结果
     * @param formulaBigType
     * @param formulaType
     * @param dwsReinsuTrade
     * @return
     */
    @Override
    public R<BigDecimal> getFormulaCalcResultValue(Integer formulaBigType, String formulaType, DwsReinsuTradeDTO dwsReinsuTrade){
    	LiabilityFormulaQuery liabilityFormulaQuery = new LiabilityFormulaQuery();
        try {
            liabilityFormulaQuery.setFormulaType(formulaType);
            liabilityFormulaQuery.setRiskCode(dwsReinsuTrade.getRiskCode());
            liabilityFormulaQuery.setLiabilityCode(dwsReinsuTrade.getLiabilityCode());
            liabilityFormulaQuery.setStatus(CedeoutEnums.状态_有效.getValue());
            if(formulaBigType == CedeoutEnums.计算大类_风险保额.getValue()){
                liabilityFormulaQuery.setPayendExpire(dwsReinsuTrade.getUnPayPeriods() > 0 ? CedeoutEnums.否.getValue() : CedeoutEnums.是.getValue());
                liabilityFormulaQuery.setPolicyYear(dwsReinsuTrade.getContYear());
                liabilityFormulaQuery.setSupportPlan(dwsReinsuTrade.getPlanCode());
                if(dwsReinsuTrade.getContYear() == BigDecimal.ONE.intValue()) {
                    liabilityFormulaQuery.setInsuredBusiOccurredAge(dwsReinsuTrade.getInsuredAppAge());
                }else {
                    liabilityFormulaQuery.setInsuredBusiOccurredAge(DateUtil.age(dwsReinsuTrade.getInsuredBirthday(), dwsReinsuTrade.getBusiOccurDate()));
                }
            }else{
                liabilityFormulaQuery.setPolicyYear(CedeoutEnums.最大值_1000.getValue());
                liabilityFormulaQuery.setInsuredBusiOccurredAge(CedeoutEnums.最大值_1000.getValue());
            }
            String formulaValue = "";
            FormulaDTO formulaDTO = cacheService.getLiabilityFormula(liabilityFormulaQuery);
            if(formulaDTO != null) {
                formulaValue = formulaDTO.getFormulaValue();
            }else {
                LiabilityFormulaEntity liabilityFormulaEntity = this.getLiabilityFormula(liabilityFormulaQuery);
                if(liabilityFormulaEntity == null) {
                    return R.fail(String.valueOf(CedeoutEnums.计算失败原因_缺少公式.getValue()));
                }
                cacheService.setLiabilityFormula(BeanUtil.toBean(liabilityFormulaEntity, LiabilityFormulaDTO.class));

                formulaDTO = cacheService.getFormula(liabilityFormulaEntity.getFormulaCode());
                if(formulaDTO != null) {
                    formulaValue = formulaDTO.getFormulaValue();
                }else {
                    FormulaEntity formulaEntity = formulaMapper.selectFormulaByFormulaCode(liabilityFormulaEntity.getFormulaCode());
                    if(formulaEntity == null) {
                        return R.fail(String.valueOf(CedeoutEnums.计算失败原因_缺少公式.getValue()));
                    }
                    formulaValue = formulaEntity.getFormulaValue();
                    cacheService.setFormula(BeanUtil.toBean(formulaEntity, FormulaDTO.class));
                }
            }
            //将 dwsReinsuTrade 转换成 Map<String,Object>
            BigDecimal formulaCalcResult = FormulaItemUtil.expressionExecute(formulaValue, BeanUtil.beanToMap(dwsReinsuTrade));
            if(formulaCalcResult == null) {
            	return R.fail(String.valueOf(CedeoutEnums.计算失败原因_公式计算失败.getValue()));
            }
            return R.ok(formulaCalcResult.setScale(2, RoundingMode.HALF_UP));
        }catch(Exception e) {
        	log.error("再保分出摊回匹配公式计算出错, formulaType:{}, id:{}, liabilityFormulaQuery:{}, 原因:", formulaType, dwsReinsuTrade.getId(), ReinsuJsonUtil.toJsonString(liabilityFormulaQuery), e);
        	return R.fail(String.valueOf(CedeoutEnums.计算失败原因_系统异常.getValue()));
        }
    }

    /**
     * 获取风险保额计算公式（）
     * @param liabilityFormulaQuery
     * @return
     */
    private LiabilityFormulaEntity getLiabilityFormula(LiabilityFormulaQuery liabilityFormulaQuery) {
    	log.info("获取风险保额计算公式, liabilityFormulaQuery:{}", ReinsuJsonUtil.toJsonString(liabilityFormulaQuery));
    	Integer payendExpire = liabilityFormulaQuery.getPayendExpire();

    	LiabilityFormulaEntity liabilityFormulaEntity = liabilityFormulaMapper.selectLiabilityFormula(liabilityFormulaQuery);
    	if(liabilityFormulaEntity != null) {
    		return liabilityFormulaEntity;
    	}
		liabilityFormulaQuery.setPayendExpire(null);
		liabilityFormulaEntity = liabilityFormulaMapper.selectLiabilityFormula(liabilityFormulaQuery);
		if(liabilityFormulaEntity != null) {
			return liabilityFormulaEntity;
		}
		liabilityFormulaQuery.setSupportPlan(null);
		liabilityFormulaQuery.setPayendExpire(payendExpire);
		liabilityFormulaEntity = liabilityFormulaMapper.selectLiabilityFormula(liabilityFormulaQuery);
		if(liabilityFormulaEntity != null) {
			return liabilityFormulaEntity;
		}
		liabilityFormulaQuery.setSupportPlan(null);
		liabilityFormulaQuery.setPayendExpire(null);
		liabilityFormulaEntity = liabilityFormulaMapper.selectLiabilityFormula(liabilityFormulaQuery);
    	return liabilityFormulaEntity;
    }
}
