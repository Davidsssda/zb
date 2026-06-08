package com.reinsurance.task;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.system.service.ISysConfigService;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.VirtualFieldEntity;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.CedeoutProgrammeDTO;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.service.ICedeoutBatchLogService;
import com.reinsurance.service.ICedeoutProgrammeService;
import com.reinsurance.service.IDwsContHistoryService;
import com.reinsurance.utils.CedeoutUtils;

import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 回溯方案任务
 * @author wzcking
 * @date 2024-12-31
 * @version 1.0
 */
@Slf4j
@Component("trackProgrammeJob")
public class TrackProgrammeJob {
	
	@Autowired
	private ISysConfigService sysConfigService;
	
	@Autowired
	private ICedeoutBatchLogService cedeoutBatchLogService;
	
	@Autowired
	private IDwsContHistoryService dwsContHistoryService;
	
	@Autowired
	private ICedeoutProgrammeService cedeoutProgrammeService;
	
	public void run() {
		this.handler(new JobParamDTO());
	}
	
	public void handler(JobParamDTO jobParam){
		String batchNo = null;
		String calcResult = "";
		CedeoutBatchLogDTO cedeoutBatchLog = null;
		try {
			long start = System.currentTimeMillis();
			int runJobCount = cedeoutBatchLogService.selectRunningBatchCount(null);
			if(runJobCount > 0) {
				log.info("再保回溯方案任务跳出(存在正在执行的任务), runJobCount:{}", runJobCount);
				return;
			}
			batchNo = CedeoutUtils.getBatchNo(jobParam.getCalcType());
			log.info("再保回溯方案任务开始执行, batchNo:{}", batchNo);
			cedeoutBatchLog = cedeoutBatchLogService.insertBatchLog(batchNo, DataTrackType.回溯数据.getCode(), jobParam);
			
			String mysqlBaseName = sysConfigService.selectConfigByKey(RsConstant.mysqlBaseName);
			String dataWarehouseName = sysConfigService.selectConfigByKey(RsConstant.dataWarehouseName);
			if(StringUtils.isEmpty(mysqlBaseName) || StringUtils.isEmpty(dataWarehouseName)) {
				calcResult = "执行失败（未配置数据库实例）";
				log.info("再保回溯方案任务执行结束, 没有数据库实例, batchNo:{}", batchNo);
				return;
			}
			
			Map<String, Object> cedeoutConfigMap = cedeoutProgrammeService.getCedeoutConfigByParams(CedeoutEnums.缴费频率_年交.getValue(), DataTrackType.回溯数据.getCode());
			if(MapUtil.isEmpty(cedeoutConfigMap)) {
				calcResult = "执行失败（无分出配置信息）";
				log.info("再保回溯方案任务执行结束, 无方案信息, batchNo:{}", batchNo);
				return;
			}
			if(!cedeoutConfigMap.containsKey(CedeoutStrEnums.再保方案_方案信息.getValue())) {
				calcResult = "执行失败（没有匹配到年交回溯方案）";
				log.info("再保回溯方案任务执行结束, 没有匹配到年交回溯方案, batchNo:{}", batchNo);
				return;
			}
			List<Long> ids = this.getProgrammeIds(cedeoutConfigMap);
			VirtualFieldEntity dataBaseEntity = new VirtualFieldEntity(mysqlBaseName, dataWarehouseName);
			dwsContHistoryService.runTrackContHistoryLogic(cedeoutBatchLog, dataBaseEntity, cedeoutConfigMap);
			cedeoutProgrammeService.updateProgrammeBackTrackStatusByIds(ids);
			log.info("再保回溯方案任务执行完成, batchNo:{}, costTime:{}", batchNo, (System.currentTimeMillis() - start));
		}catch(Exception e) {
			calcResult = "系统异常";
			log.error("再保回溯方案任务执行出错, batchNo:{}, 原因:", batchNo, e);
		}finally {
			if(cedeoutBatchLog != null) {
				cedeoutBatchLog.setFailCount(null);
				cedeoutBatchLog.setPassCount(null);
				cedeoutBatchLog.setRemark(calcResult);
				cedeoutBatchLog.setUpdateTime(DateUtils.getNowDate());
				cedeoutBatchLog.setProgress(CedeoutEnums.执行状态_执行完成.getValue());
	        	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLog);
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	private List<Long> getProgrammeIds(Map<String, Object> cedeoutConfigMap){
		return ((Map<String, CedeoutProgrammeDTO>) cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案信息.getValue())).values()
				.stream().map(CedeoutProgrammeDTO::getId).collect(Collectors.toList());
	}
}
