package com.reinsurance.service.impl;

import java.util.List;

import com.reinsurance.domain.CedeoutBatchLogEntity;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.mapper.CedeoutBatchLogMapper;
import com.reinsurance.query.CedeoutBatchLogQuery;
import com.reinsurance.service.ICedeoutBatchLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.reinsurance.utils.ReinsuJsonUtil;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.utils.DateUtils;

/**
 * 再保分出日志Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Service
@DataSource(DataSourceType.SLAVE)
public class CedeoutBatchLogServiceImpl implements ICedeoutBatchLogService
{
    @Autowired
    private CedeoutBatchLogMapper cedeoutBatchLogMapper;

    /**
     * 查询再保分出日志
     * 
     * @param id 再保分出日志主键
     * @return 再保分出日志
     */
    @Override
    public CedeoutBatchLogDTO selectCedeoutBatchLogById(Long id)
    {
    	CedeoutBatchLogEntity cedeoutBatchLogEntity = cedeoutBatchLogMapper.selectCedeoutBatchLogById(id);
    	return ReinsuObjectUtil.convertModel(cedeoutBatchLogEntity, CedeoutBatchLogDTO.class);
    }

    /**
     * 查询再保分出日志列表
     * 
     * @param cedeoutBatchLogQuery 再保分出日志
     * @return 再保分出日志
     */
    @Override
    public List<CedeoutBatchLogDTO> selectCedeoutBatchLogList(CedeoutBatchLogQuery cedeoutBatchLogQuery)
    {
    	List<CedeoutBatchLogEntity> cedeoutBatchLogEntitys = cedeoutBatchLogMapper.selectCedeoutBatchLogList(cedeoutBatchLogQuery);
    	return ReinsuObjectUtil.convertList(cedeoutBatchLogEntitys, CedeoutBatchLogDTO.class);
    }
    
    @Override
	public CedeoutBatchLogDTO selectCedeoutBatchLogByBatchNo(String batchNo) {
    	CedeoutBatchLogEntity cedeoutBatchLogEntity = cedeoutBatchLogMapper.selectCedeoutBatchLogByBatchNo(batchNo);
		return ReinsuObjectUtil.convertModel(cedeoutBatchLogEntity, CedeoutBatchLogDTO.class);
	}

	@Override
	public int selectRunningBatchCount(Integer isBackTrack) {
		CedeoutBatchLogQuery cedeoutBatchLogQuery = new CedeoutBatchLogQuery();
		if(isBackTrack != null) {
			cedeoutBatchLogQuery.setIsBackTrack(isBackTrack);
		}
    	cedeoutBatchLogQuery.setIsDel(CedeoutEnums.未删除.getValue());
    	cedeoutBatchLogQuery.setStatus(CedeoutEnums.状态_有效.getValue());
    	cedeoutBatchLogQuery.setProgress(CedeoutEnums.执行状态_执行中.getValue());
		return cedeoutBatchLogMapper.selectRunningBatchCount(cedeoutBatchLogQuery);
	}

	/**
     * 新增再保分出日志
     * 
     * @param cedeoutBatchLogDTO 再保分出日志
     * @return 结果
     */
    @Override
    public int insertCedeoutBatchLog(CedeoutBatchLogDTO cedeoutBatchLogDTO)
    {
    	CedeoutBatchLogEntity cedeoutBatchLogEntity = ReinsuObjectUtil.convertModel(cedeoutBatchLogDTO, CedeoutBatchLogEntity.class);
    	if(cedeoutBatchLogEntity.getCreateTime() == null) {
        	cedeoutBatchLogEntity.setCreateTime(DateUtils.getNowDate());
    	}
        int result = cedeoutBatchLogMapper.insertCedeoutBatchLog(cedeoutBatchLogEntity);
        return result;
    }

    /**
     * 修改再保分出日志
     * 
     * @param cedeoutBatchLogDTO 再保分出日志
     * @return 结果
     */
    @Override
    public int updateCedeoutBatchLog(CedeoutBatchLogDTO cedeoutBatchLogDTO)
    {
    	CedeoutBatchLogEntity cedeoutBatchLogEntity = ReinsuObjectUtil.convertModel(cedeoutBatchLogDTO, CedeoutBatchLogEntity.class);
    	if(cedeoutBatchLogEntity.getUpdateTime() == null) {
        	cedeoutBatchLogEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutBatchLogMapper.updateCedeoutBatchLog(cedeoutBatchLogEntity);
    }

    @Override
	public int updateCedeoutBatchLogCount(CedeoutBatchLogDTO cedeoutBatchLogDTO) {
    	CedeoutBatchLogEntity cedeoutBatchLogEntity = ReinsuObjectUtil.convertModel(cedeoutBatchLogDTO, CedeoutBatchLogEntity.class);
        cedeoutBatchLogEntity.setUpdateTime(DateUtils.getNowDate());
        return cedeoutBatchLogMapper.updateCedeoutBatchLogCount(cedeoutBatchLogEntity);
	}

	/**
     * 批量删除再保分出日志
     * 
     * @param ids 需要删除的再保分出日志主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutBatchLogByIds(Long[] ids)
    {
        return cedeoutBatchLogMapper.deleteCedeoutBatchLogByIds(ids);
    }

    /**
     * 删除再保分出日志信息
     * 
     * @param id 再保分出日志主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutBatchLogById(Long id)
    {
        return cedeoutBatchLogMapper.deleteCedeoutBatchLogById(id);
    }

	@Override
	public CedeoutBatchLogDTO insertBatchLog(String batchNo, Integer isBackTrack, JobParamDTO jobParam) {
		CedeoutBatchLogDTO cedeoutBatchLog = new CedeoutBatchLogDTO();
		cedeoutBatchLog.setPassCount(0);
        cedeoutBatchLog.setFailCount(0);
        cedeoutBatchLog.setBatchNo(batchNo);
        cedeoutBatchLog.setIsBackTrack(isBackTrack);
        cedeoutBatchLog.setCalcType(jobParam.getCalcType());
        cedeoutBatchLog.setExecutor(jobParam.getExecutor());
        cedeoutBatchLog.setCreateBy(jobParam.getExecutor());
        cedeoutBatchLog.setUpdateBy(jobParam.getExecutor());
        cedeoutBatchLog.setCreateTime(jobParam.getExecuteDate());
        cedeoutBatchLog.setExecuteDate(jobParam.getExecuteDate());
		cedeoutBatchLog.setUpdateTime(jobParam.getExecuteDate());
		cedeoutBatchLog.setStatus(CedeoutEnums.状态_有效.getValue());
        cedeoutBatchLog.setProgress(CedeoutEnums.执行状态_执行中.getValue());
        cedeoutBatchLog.setInputParams(ReinsuJsonUtil.toJsonString(jobParam));
        cedeoutBatchLogMapper.insertCedeoutBatchLog(ReinsuObjectUtil.convertModel(cedeoutBatchLog, CedeoutBatchLogEntity.class));
        return cedeoutBatchLog;
	}
    
}
