package com.reinsurance.task;

import com.reinsurance.handler.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.service.ICedeoutBatchLogService;
import com.reinsurance.utils.CedeoutUtils;
import com.reinsurance.utils.ReinsuJsonUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 常规方案任务
 * @author wzcking
 * @date 2024-12-31
 * @version 1.0
 */
@Slf4j
@Component("reinsuHandlerJob")
public class ReinsuHandlerJob {
	
	@Autowired
    private ICedeoutBatchLogService cedeoutBatchLogService;
	
	@Autowired
	private DwsClaim2ReinsuTradeHandler dwsClaim2ReinsuTradeHandler;
	
	@Autowired
	private Invalid2ReinsuTradeHandler invalid2ReinsuTradeHandler;

	@Autowired
	private DwsEdor2ReinsuTradeHandler dwsEdor2ReinsuTradeHandler;
	
	@Autowired
	private Renewal2ReinsuTradeHandler renewal2ReinsuTradeHandler;

	@Autowired
	private Renewal2ReinsuTradeMonthHandler renewal2ReinsuTradeMonthHandler;

	@Autowired
	private DwsPolicy2ReinsuTradeHandler dwsPolicy2ReinsuTradeHandler;

	@Autowired
	private DwsPolicy2ReinsuTradeMonthHandler dwsPolicy2ReinsuTradeMonthHandler;

	@Autowired
	private CalculateReinsuTradeHandler calculateReinsuTradeHandler;
	
	public void run(Integer payIntv){
		JobParamDTO dto = new JobParamDTO();
		dto.setRsPayIntv(payIntv);
		this.handler(dto);
	}
	
	public void handler(JobParamDTO jobParam){
		String batchNo = "";
		String calcResult = "";
		CedeoutBatchLogDTO cedeoutBatchLog = null;
		try {
			batchNo = CedeoutUtils.getBatchNo(jobParam.getCalcType());
			jobParam.setBatchNo(batchNo);
			log.error("再保分出摊回批处理开始执行, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam));
			cedeoutBatchLog = cedeoutBatchLogService.insertBatchLog(batchNo, DataTrackType.常规数据.getCode(), jobParam);
			if(CedeoutEnums.缴费频率_年交.getValue() == jobParam.getRsPayIntv()){
				synReinsuTradeYear(batchNo,jobParam, cedeoutBatchLog);
			} else if (CedeoutEnums.缴费频率_月交.getValue() == jobParam.getRsPayIntv()){
				synReinsuTradeMonth(batchNo,jobParam, cedeoutBatchLog);
			}else {
				log.info("再保分出摊回批处理未执行, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam));
			}
			calcResult = "成功";
			log.error("再保分出摊回批处理执行完成, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam));
		}catch(Exception e) {
			calcResult = "系统异常";
			log.error("再保分出摊回批处理执行出错, batchNo:{}, jobParam:{}", batchNo, ReinsuJsonUtil.toJsonString(jobParam), e);
		}finally {
			if(cedeoutBatchLog != null) {
				cedeoutBatchLog.setFailCount(null);
				cedeoutBatchLog.setPassCount(null);
				cedeoutBatchLog.setRemark(calcResult);
				cedeoutBatchLog.setUpdateBy(jobParam.getExecutor());
				cedeoutBatchLog.setUpdateTime(DateUtils.getNowDate());
				cedeoutBatchLog.setProgress(CedeoutEnums.执行状态_执行完成.getValue());
	        	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLog);
			}
		}
	}

	/**
	 * 年缴
	 * @param batchNo
	 * @param jobParam
	 * @param cedeoutBatchLog
	 */
	public void synReinsuTradeYear(String batchNo, JobParamDTO jobParam, CedeoutBatchLogDTO cedeoutBatchLog) throws Exception {
		if(jobParam.getBusiType() == CedeoutEnums.业务类型_理赔.getValue()) {//处理理赔
			dwsClaim2ReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_保全.getValue()) {//处理保全
			dwsEdor2ReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_失效.getValue() ||
				jobParam.getBusiType() == CedeoutEnums.业务类型_满期.getValue()) {//处理失效、满期
			invalid2ReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_新单.getValue()){//处理新单
			dwsPolicy2ReinsuTradeHandler.handler(batchNo, jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_续期.getValue()){//处理续期
			renewal2ReinsuTradeHandler.handler(batchNo, jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_历史全量分出.getValue()){//全量分出（新单+续期）历史数据
			dwsPolicy2ReinsuTradeHandler.handler(batchNo, jobParam);
			renewal2ReinsuTradeHandler.handler(batchNo, jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else {//处理全部业务
			dwsClaim2ReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
			invalid2ReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
			dwsEdor2ReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
			dwsPolicy2ReinsuTradeHandler.handler(batchNo, jobParam);
			renewal2ReinsuTradeHandler.handler(batchNo, jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}
	}

	/**
	 * 月缴批处理
	 * @param batchNo
	 * @param jobParam
	 * @param cedeoutBatchLog
	 */
	public void synReinsuTradeMonth(String batchNo, JobParamDTO jobParam, CedeoutBatchLogDTO cedeoutBatchLog)  throws Exception {
		if(jobParam.getCalcType() == CedeoutEnums.执行方式_自动.getValue()){
			jobParam.setStartDate(null);
			jobParam.setEndDate(null);
		}
		if (jobParam.getBusiType() == CedeoutEnums.业务类型_新单.getValue()){//处理新单
			dwsPolicy2ReinsuTradeMonthHandler.handler(batchNo,jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_续期.getValue()){//处理续期
			renewal2ReinsuTradeMonthHandler.handler(batchNo,jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_历史全量分出.getValue()){//全量分出（新单+续期）历史数据
			dwsPolicy2ReinsuTradeMonthHandler.handler(batchNo, jobParam);
			renewal2ReinsuTradeMonthHandler.handler(batchNo, jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}else if (jobParam.getBusiType() == CedeoutEnums.业务类型_理赔.getValue()
				|| jobParam.getBusiType() == CedeoutEnums.业务类型_保全.getValue()
				|| jobParam.getBusiType() == CedeoutEnums.业务类型_失效.getValue()
				|| jobParam.getBusiType() == CedeoutEnums.业务类型_满期.getValue()){
			//这四个业务类型月缴和年缴是同一个批处理，都是T-1日执行，月缴不单独处理
			return;
		}else {//处理全部业务
			dwsPolicy2ReinsuTradeMonthHandler.handler(batchNo, jobParam);
			renewal2ReinsuTradeMonthHandler.handler(batchNo, jobParam);
			calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLog);
		}
	}
}
