package com.reinsurance.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.excel.EasyExcel;
import com.jd.lightning.common.config.LightningConfig;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.exception.ServiceException;
import com.jd.lightning.common.utils.SecurityUtils;
import com.reinsurance.domain.ReservesFactorApplyEntity;
import com.reinsurance.domain.ReservesFactorEntity;
import com.reinsurance.domain.ReservesFactorTrackEntity;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.ReservesFactorApplyDTO;
import com.reinsurance.dto.ReservesFactorDTO;
import com.reinsurance.dto.ReservesFactorTrackDTO;
import com.reinsurance.mapper.ReservesFactorApplyMapper;
import com.reinsurance.mapper.ReservesFactorMapper;
import com.reinsurance.mapper.ReservesFactorTrackMapper;
import com.reinsurance.service.ICacheService;
import com.reinsurance.service.IReservesFactorService;
import com.reinsurance.utils.FileUploadUtils;
import com.reinsurance.utils.ReinsuJsonUtil;
import com.reinsurance.dto.ReservesFactorImportDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.service.IEntityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.reinsurance.query.ReservesFactorApplyQuery;
import com.reinsurance.query.ReservesFactorQuery;
import com.reinsurance.query.ReservesFactorTrackQuery;
import com.reinsurance.utils.ReinsuObjectUtil;

import com.jd.lightning.common.utils.DateUtils;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 准备金因子Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Slf4j
@Service
public class ReservesFactorServiceImpl implements IReservesFactorService
{
    @Autowired
    private ReservesFactorMapper reservesFactorMapper;
    
    @Autowired
    private ReservesFactorApplyMapper reservesFactorApplyMapper;
    
    @Autowired
    private ReservesFactorTrackMapper reservesFactorTrackMapper;

    @Autowired
    private IEntityService entityService;
    
    @Autowired
    private ICacheService cacheService;

    /**
     * 查询准备金因子
     * 
     * @param id 准备金因子主键
     * @return 准备金因子
     */
    @Override
    public ReservesFactorDTO selectReservesFactorById(Long id)
    {
    	ReservesFactorEntity ReservesFactorEntity = reservesFactorMapper.selectReservesFactorById(id);
        return ReinsuObjectUtil.convertModel(ReservesFactorEntity, ReservesFactorDTO.class);
    }

    /**
     * 查询准备金因子列表
     * 
     * @param reservesFactorQuery 准备金因子
     * @return 准备金因子
     */
    @Override
    public List<ReservesFactorDTO> selectReservesFactorList(ReservesFactorQuery reservesFactorQuery)
    {
    	List<ReservesFactorEntity> reservesFactorEntitys = reservesFactorMapper.selectReservesFactorList(reservesFactorQuery);
        return ReinsuObjectUtil.convertList(reservesFactorEntitys, ReservesFactorDTO.class);
    }

    @Override
	public List<ReservesFactorEntity> selectReservesFactorValueList(ReservesFactorQuery reservesFactorQuery) {
    	return reservesFactorMapper.selectReservesFactorValueList(reservesFactorQuery);
	}

	@Override
	public Integer selectReservesFactorCount(ReservesFactorQuery reservesFactorQuery) {
		return reservesFactorMapper.selectReservesFactorCount(reservesFactorQuery);
	}

	/**
     * 新增准备金因子
     * 
     * @param reservesFactorDTO 准备金因子
     * @return 结果
     */
    @Override
    public int insertReservesFactor(ReservesFactorDTO reservesFactorDTO)
    {
    	ReservesFactorEntity reservesFactorEntity = ReinsuObjectUtil.convertModel(reservesFactorDTO, ReservesFactorEntity.class);
        Date nowDate = DateUtils.getNowDate();
        String username = SecurityUtils.getUsername();
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        reservesFactorEntity.setBatchNo(batchNo);
        reservesFactorEntity.setVersion(0L);
        reservesFactorEntity.setCreateBy(username);
        reservesFactorEntity.setCreateTime(nowDate);
        reservesFactorEntity.setUpdateBy(username);
        reservesFactorEntity.setUpdateTime(nowDate);
        return reservesFactorMapper.insertReservesFactor(reservesFactorEntity);
    }

    /**
     * 修改准备金因子
     * 
     * @param reservesFactorDTO 准备金因子
     * @return 结果
     */
    @Override
    public int updateReservesFactor(ReservesFactorDTO reservesFactorDTO)
    {
        ReservesFactorEntity oldReservesFactorEntity = reservesFactorMapper.selectReservesFactorById(reservesFactorDTO.getId());
        if (ObjectUtil.isNull(oldReservesFactorEntity)) { throw new ServiceException("未找到准备金因子数据，请刷新后重试"); }
        ReservesFactorEntity reservesFactorEntity = ReinsuObjectUtil.convertModel(reservesFactorDTO, ReservesFactorEntity.class);
        reservesFactorEntity.setUpdateTime(DateUtils.getNowDate());
        reservesFactorEntity.setUpdateBy(SecurityUtils.getUsername());
        reservesFactorEntity.setVersion(oldReservesFactorEntity.getVersion() + 1);
        return reservesFactorMapper.updateReservesFactor(reservesFactorEntity);
    }

    /**
     * 批量删除准备金因子
     * 
     * @param ids 需要删除的准备金因子主键
     * @return 结果
     */
    @Override
    public int deleteReservesFactorByIds(Long[] ids)
    {
        return reservesFactorMapper.deleteReservesFactorByIds(ids);
    }

    /**
     * 删除准备金因子
     * 
     * @param id 准备金因子主键
     * @return 结果
     */
    @Override
    public int deleteReservesFactorById(Long id)
    {
        return reservesFactorMapper.deleteReservesFactorById(id);
    }
    
    /**
     * 查询准备金因子申请
     * 
     * @param id 准备金因子申请主键
     * @return 准备金因子申请
     */
    @Override
    public ReservesFactorApplyDTO selectReservesFactorApplyById(Long id)
    {
    	ReservesFactorApplyEntity ReservesFactorApplyEntity = reservesFactorApplyMapper.selectReservesFactorApplyById(id);
        return ReinsuObjectUtil.convertModel(ReservesFactorApplyEntity, ReservesFactorApplyDTO.class);
    }

    /**
     * 查询准备金因子申请列表
     * 
     * @param reservesFactorApplyQuery 准备金因子申请
     * @return 准备金因子申请
     */
    @Override
    public List<ReservesFactorApplyDTO> selectReservesFactorApplyList(ReservesFactorApplyQuery reservesFactorApplyQuery)
    {
    	List<ReservesFactorApplyEntity> reservesFactorApplyEntitys = reservesFactorApplyMapper.selectReservesFactorApplyList(reservesFactorApplyQuery);
        return ReinsuObjectUtil.convertList(reservesFactorApplyEntitys, ReservesFactorApplyDTO.class);
    }

    /**
     * 新增准备金因子申请
     * 
     * @param reservesFactorApplyDTO 准备金因子申请
     * @return 结果
     */
    @Override
    public int insertReservesFactorApply(ReservesFactorApplyDTO reservesFactorApplyDTO)
    {
    	ReservesFactorApplyEntity reservesFactorApplyEntity = ReinsuObjectUtil.convertModel(reservesFactorApplyDTO, ReservesFactorApplyEntity.class);
    	if(reservesFactorApplyEntity.getCreateTime() == null) {
    		reservesFactorApplyEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return reservesFactorApplyMapper.insertReservesFactorApply(reservesFactorApplyEntity);
    }

    /**
     * 修改准备金因子申请
     * 
     * @param reservesFactorApplyDTO 准备金因子申请
     * @return 结果
     */
    @Override
    public int updateReservesFactorApply(ReservesFactorApplyDTO reservesFactorApplyDTO)
    {
    	ReservesFactorApplyEntity reservesFactorApplyEntity = ReinsuObjectUtil.convertModel(reservesFactorApplyDTO, ReservesFactorApplyEntity.class);
    	if(reservesFactorApplyEntity.getUpdateTime() == null) {
    		reservesFactorApplyEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return reservesFactorApplyMapper.updateReservesFactorApply(reservesFactorApplyEntity);
    }

    /**
     * 批量删除准备金因子申请
     * 
     * @param ids 需要删除的准备金因子申请主键
     * @return 结果
     */
    @Override
    public int deleteReservesFactorApplyByIds(Long[] ids)
    {
        return reservesFactorApplyMapper.deleteReservesFactorApplyByIds(ids);
    }

    /**
     * 删除准备金因子申请
     * 
     * @param id 准备金因子申请主键
     * @return 结果
     */
    @Override
    public int deleteReservesFactorApplyById(Long id)
    {
        return reservesFactorApplyMapper.deleteReservesFactorApplyById(id);
    }
    
    /**
     * 查询准备金因子轨迹
     * 
     * @param trackId 准备金因子轨迹主键
     * @return 准备金因子轨迹
     */
    @Override
    public ReservesFactorTrackDTO selectReservesFactorTrackByTrackId(Long trackId)
    {
    	ReservesFactorTrackEntity ReservesFactorTrackEntity = reservesFactorTrackMapper.selectReservesFactorTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(ReservesFactorTrackEntity, ReservesFactorTrackDTO.class);
    }

    /**
     * 查询准备金因子轨迹列表
     * 
     * @param reservesFactorTrackQuery 准备金因子轨迹
     * @return 准备金因子轨迹
     */
    @Override
    public List<ReservesFactorTrackDTO> selectReservesFactorTrackList(ReservesFactorTrackQuery reservesFactorTrackQuery)
    {
    	List<ReservesFactorTrackEntity> reservesFactorTrackEntitys = reservesFactorTrackMapper.selectReservesFactorTrackList(reservesFactorTrackQuery);
        return ReinsuObjectUtil.convertList(reservesFactorTrackEntitys, ReservesFactorTrackDTO.class);
    }

    /**
     * 新增准备金因子轨迹
     * 
     * @param reservesFactorTrackDTO 准备金因子轨迹
     * @return 结果
     */
    @Override
    public int insertReservesFactorTrack(ReservesFactorTrackDTO reservesFactorTrackDTO)
    {
    	ReservesFactorTrackEntity reservesFactorTrackEntity = ReinsuObjectUtil.convertModel(reservesFactorTrackDTO, ReservesFactorTrackEntity.class);
    	if(reservesFactorTrackEntity.getCreateTime() == null) {
    		reservesFactorTrackEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return reservesFactorTrackMapper.insertReservesFactorTrack(reservesFactorTrackEntity);
    }

    /**
     * 修改准备金因子轨迹
     * 
     * @param reservesFactorTrackDTO 准备金因子轨迹
     * @return 结果
     */
    @Override
    public int updateReservesFactorTrack(ReservesFactorTrackDTO reservesFactorTrackDTO)
    {
    	ReservesFactorTrackEntity reservesFactorTrackEntity = ReinsuObjectUtil.convertModel(reservesFactorTrackDTO, ReservesFactorTrackEntity.class);
    	if(reservesFactorTrackEntity.getUpdateTime() == null) {
    		reservesFactorTrackEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return reservesFactorTrackMapper.updateReservesFactorTrack(reservesFactorTrackEntity);
    }

    /**
     * 批量删除准备金因子轨迹
     * 
     * @param trackIds 需要删除的准备金因子轨迹主键
     * @return 结果
     */
    @Override
    public int deleteReservesFactorTrackByTrackIds(Long[] trackIds)
    {
        return reservesFactorTrackMapper.deleteReservesFactorTrackByTrackIds(trackIds);
    }

    /**
     * 删除准备金因子轨迹信息
     * 
     * @param trackId 准备金因子轨迹主键
     * @return 结果
     */
    @Override
    public int deleteReservesFactorTrackByTrackId(Long trackId)
    {
        return reservesFactorTrackMapper.deleteReservesFactorTrackByTrackId(trackId);
    }

    /**
     * 导入准备金因子数据
     */
    @Override
    public Result importReservesFactor(MultipartFile[] files, String riskCode, String factorType, String username) {
        //导入前校验，每个险种编码，只有一条准备金因子数据
        ReservesFactorQuery reservesFactorQuery = new ReservesFactorQuery();
        reservesFactorQuery.setRiskCode(riskCode);
        reservesFactorQuery.setFactorType(factorType);
        ReservesFactorEntity reservesFactorEntities = reservesFactorMapper.selectReservesFactor(reservesFactorQuery);
        if (ObjectUtil.isNotNull(reservesFactorEntities)) {
        	return Result.error("该险种编码" + riskCode + "因子类型已有数据");
        }
        String dstPath = this.getDstPath();
        List<String> reservesFiles = new ArrayList<String>();
        try {
        	for (MultipartFile file : files) {
        		reservesFiles.add(FileUploadUtils.upload(dstPath, file));
            }
        	CompletableFuture.runAsync(() -> { this.xlsFile2Table(reservesFiles, riskCode, factorType, username); });
        	return Result.success("文件上传成功，数据异步处理中。");
        } catch (Exception e) {
        	log.error("导入准备金因子出错, riskCode:{}, 错误原因:", riskCode, e);
        	return Result.error("导入失败。");
        }
    }
    
    private String getDstPath() {
    	String subPrefix = "";
    	if(!LightningConfig.getProfile().endsWith("/")) {
    		subPrefix = "/";
    	}
    	return LightningConfig.getProfile() + subPrefix + "reserves/";
    }
    
    @Transactional(rollbackFor = Exception.class)
    private void xlsFile2Table(List<String> reservesFiles, String riskCode, String factorType, String username){
    	try {
    		Date nowDate = DateUtils.getNowDate();
        	for(String reservesFile : reservesFiles) {
        		ReservesFactorImportImpl reservesFactorImport = new ReservesFactorImportImpl(riskCode, factorType, nowDate, username, entityService);
            	EasyExcel.read(FileUtil.getInputStream(reservesFile), ReservesFactorImportDTO.class, reservesFactorImport).sheet().doRead();
        	}
    	}catch(Exception e) {
    		log.error("导入准备金因子出错, riskCode:{}, 错误原因:", riskCode, e);
    	}
    }

	@Override
	public ReservesFactorDTO selectReservesFactor(DwsReinsuTradeDTO dwsReinsuTradeDTO) {
		ReservesFactorDTO reservesFactorDTO = null;
		ReservesFactorQuery reservesFactorQuery = new ReservesFactorQuery();
		try {
			reservesFactorQuery.setStatus(CedeoutEnums.状态_有效.getValue());
			reservesFactorQuery.setRiskCode(dwsReinsuTradeDTO.getRiskCode());
			reservesFactorQuery.setInsuredSex(dwsReinsuTradeDTO.getInsuredSex());
			reservesFactorQuery.setInsuredAge(dwsReinsuTradeDTO.getInsuredAppAge());
			reservesFactorQuery.setPolicyYear(dwsReinsuTradeDTO.getContYear());
			reservesFactorQuery.setPayendYear(dwsReinsuTradeDTO.getPayendYear());
			reservesFactorQuery.setPayendYearFlag(dwsReinsuTradeDTO.getPayendYearFlag());
			reservesFactorQuery.setFactorType(CedeoutStrEnums.准备金因子类型.getValue());
			reservesFactorQuery.setPlanCode(dwsReinsuTradeDTO.getPlanCode());
			reservesFactorQuery.setRiskType(dwsReinsuTradeDTO.getPolRiskType());
			reservesFactorQuery.setInsuYear(dwsReinsuTradeDTO.getInsuYear());
			reservesFactorQuery.setInsuYearFlag(dwsReinsuTradeDTO.getInsuYearFlag());
			reservesFactorDTO = cacheService.getReservesFactor(reservesFactorQuery);
			if(reservesFactorDTO == null) {
				ReservesFactorEntity reservesFactorEntity = reservesFactorMapper.selectReservesFactor(reservesFactorQuery);
				if(reservesFactorEntity != null) {
					reservesFactorDTO = ReinsuObjectUtil.convertModel(reservesFactorEntity, ReservesFactorDTO.class);
					cacheService.setReservesFactor(reservesFactorDTO);
				}
			}
		}catch(Exception e) {
			log.error("查询准备金出错, reservesFactorQuery:{}, 错误原因:", ReinsuJsonUtil.toJsonString(reservesFactorQuery), e);
		}
		return reservesFactorDTO;
	}

}
