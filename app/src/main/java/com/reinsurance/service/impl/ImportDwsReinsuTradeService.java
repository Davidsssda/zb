package com.reinsurance.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.spring.SpringUtils;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.ImportDwsReinsuTradeDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.service.ICedeoutBatchLogService;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.utils.CedeoutUtils;

import java.util.Date;
import java.util.List;

/**
 * 再保value 导入
 * @author wzcking
 *
 */
@Slf4j
public class ImportDwsReinsuTradeService implements ReadListener<ImportDwsReinsuTradeDTO> {
	
	/**批次号*/
	private String batchNo;
    
	/**执行人*/
    private String executor;
    
    /**执行时间*/
    private Date executeDate;
    
    private String executeTime;
    
    private static final int BATCH_SAVE_COUNT = 2000;
    
    private IDwsReinsuTradeService dwsReinsuTradeService;
    
    private ICedeoutBatchLogService cedeoutBatchLogService;
    
    /** 待插入的数据 */
    private List<ImportDwsReinsuTradeDTO> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_SAVE_COUNT);

    public ImportDwsReinsuTradeService(String batchNo, String executor, Date executeDate) {
        this.batchNo = batchNo;
        this.executor = executor;
        this.executeDate = executeDate;
        this.executeTime = DateUtil.format(executeDate, DatePattern.NORM_TIME_PATTERN);
        this.dwsReinsuTradeService = SpringUtils.getBean(IDwsReinsuTradeService.class);
        this.cedeoutBatchLogService = SpringUtils.getBean(ICedeoutBatchLogService.class);
    }

    /**
     * EasyExcel解析，分批次入库
     * @param dwsReinsuTrade
     * @param context
     */
    @Override
    public void invoke(ImportDwsReinsuTradeDTO dwsReinsuTrade, AnalysisContext context) {
    	dwsReinsuTrade.setBatchNo(batchNo);
    	dwsReinsuTrade.setGetDate(executeDate);
    	dwsReinsuTrade.setGetTime(executeTime);
        dwsReinsuTrade.setCreateBy(executor);
        dwsReinsuTrade.setUpdateBy(executor);
        dwsReinsuTrade.setBillConfirmer(executor);
        dwsReinsuTrade.setCreateTime(executeDate);
        dwsReinsuTrade.setUpdateTime(executeDate);
        dwsReinsuTrade.setBillConfirmDate(executeDate);
        dwsReinsuTrade.setContAppFlag(CedeoutEnums.保单状态_有效.getValue());
        dwsReinsuTrade.setRiskAppFlag(CedeoutEnums.保单状态_有效.getValue());
        dwsReinsuTrade.setPreviousContAnniversary(DateUtils.addYears(dwsReinsuTrade.getContAnniversary(), -1));
        dwsReinsuTrade.setDataGroupNo(CedeoutUtils.getGroupNo(dwsReinsuTrade.getBusiType(), dwsReinsuTrade.getPolNo(), dwsReinsuTrade.getLiabilityCode()));
        dwsReinsuTrade.setCalcStatus(dwsReinsuTrade.getCedeoutAmount().floatValue() > 0 ? CedeoutEnums.计算状态_成功.getValue() : CedeoutEnums.计算状态_忽略.getValue());
        cachedDataList.add(dwsReinsuTrade);
        if (cachedDataList.size() >= BATCH_SAVE_COUNT) {
        	int result = dwsReinsuTradeService.insertImportDwsReinsuTrade(cachedDataList);
            cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_SAVE_COUNT);
            CedeoutBatchLogDTO cedeoutBatchLog = new CedeoutBatchLogDTO();
        	cedeoutBatchLog.setBatchNo(batchNo);
        	cedeoutBatchLog.setUpdateTime(DateUtils.getNowDate());
        	if(result > 0) {
        		cedeoutBatchLog.setPassCount(BATCH_SAVE_COUNT);
        	}
        	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLog);
        	log.info("导入历史分保数据处理中, batchNo:{}, 处理条数:{}", batchNo, context.readRowHolder().getRowIndex());
        }
    }

    /**
     * 解析完成时存储
     * 
     * @param context
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
    	int result = 0;
        if (cachedDataList.size() > 0) {
        	result = dwsReinsuTradeService.insertImportDwsReinsuTrade(cachedDataList);
        }
        CedeoutBatchLogDTO cedeoutBatchLog = new CedeoutBatchLogDTO();
    	cedeoutBatchLog.setBatchNo(batchNo);
    	cedeoutBatchLog.setUpdateTime(DateUtils.getNowDate());
    	cedeoutBatchLog.setProgress(CedeoutEnums.执行状态_执行完成.getValue());
    	if(result > 0) {
    		cedeoutBatchLog.setPassCount(cachedDataList.size());
    	}
    	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLog);
        log.info("导入历史分保数据完成, batchNo:{}, rows:{}, 耗时:{}", batchNo, context.readRowHolder().getRowIndex(), (System.currentTimeMillis() - executeDate.getTime())/1000);
    }
    
}
