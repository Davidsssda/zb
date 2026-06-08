package com.reinsurance.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.system.service.ISysConfigService;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.service.IDwsContHistoryService;
import com.reinsurance.utils.CedeoutUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * 保单轨迹快照任务
 * @author wzcking
 * @date 2024-12-31
 * @version 1.0
 */
@Slf4j
@Component("trackContHistoryJob")
public class TrackContHistoryJob {
	
	@Autowired
	private ISysConfigService sysConfigService;
	
	@Autowired
	private IDwsContHistoryService dwsContHistoryService;
	
	public void run() {
		this.handler(new JobParamDTO());
	}
	
	public void handler(JobParamDTO jobParam){
		String batchNo = null;
		try {
			long start = System.currentTimeMillis();
			batchNo = CedeoutUtils.getBatchNo(jobParam.getCalcType());
			log.info("数据快照任务开始执行, batchNo:{}", batchNo);
			String trackStartDate = sysConfigService.selectConfigByKey(RsConstant.contTraceStartDate);
			if(StringUtils.isEmpty(trackStartDate)) {
				log.info("数据快照任务执行结束, 未配置快照起始日期, batchNo:{}", batchNo);
				return;
			}
			String trackEndDate = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, jobParam.getEndDate());
			dwsContHistoryService.insertBatchDwsContHistory(batchNo, DateUtils.getNowDate(), trackStartDate, trackEndDate);
			log.info("数据快照任务任务执行完成, batchNo:{}, costTime:{}", batchNo, (System.currentTimeMillis() - start));
		}catch(Exception e) {
			log.error("数据快照任务执行出错, batchNo:{}, 原因:", batchNo, e);
		}
	}
}
