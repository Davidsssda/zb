package com.reinsurance.controller;

import com.alibaba.fastjson2.JSONObject;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.page.TableDataInfo;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.jd.lightning.common.utils.sign.Md5Utils;
import com.reinsurance.dto.AnomalousDataDTO;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.handler.CalculateReinsuTradeHandler;
import com.reinsurance.service.ICedeoutBatchLogService;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.query.CedeoutBatchLogQuery;
import com.reinsurance.task.*;
import com.reinsurance.utils.ReinsuJsonUtil;
import cn.hutool.core.date.DateUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/reinsurance/data")
public class DataProcessingController extends BaseController {


    @Autowired
    private IDwsReinsuTradeService dwsReinsuTradeService;

    @Autowired
    private ICedeoutBatchLogService cedeoutBatchLogService;

    @Autowired
    private ReinsuHandlerJob reinsuHandlerJob;

    @Autowired
    private CalculateReinsuTradeHandler calculateReinsuTradeHandler;
    
    /**
     * 再保补算功能，用于补跑再保计算功能，解决协议延时补录、数据异常补跑等问题
     * 1、需要根据页面条件筛选再保数据
     * 2、重新计算再保分出信息
     * 3、产生计算日志
     * 4、需要对异常数据进行标记、查询
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:dataCalc:list')")
    @PostMapping("/dataCalc")
    public Result dataCalc( @Validated @RequestBody JobParamDTO jobParam) {
    	if(jobParam.getStartDate() == null) {
    		return Result.error("请输入起始日期");
    	}
    	if(jobParam.getEndDate() == null) {
    		return Result.error("请输入截止日期");
    	}
    	long betweenDay = DateUtil.betweenDay(jobParam.getStartDate(), jobParam.getEndDate(), true);
    	if(betweenDay > 365) {
    		return Result.error("起始截止日期区间不允许超过365天");
    	}
    	int count = cedeoutBatchLogService.selectRunningBatchCount(null);
    	if(count > 0) {
    		return Result.error("系统存在“运行中”的“再保计算任务”不允许提交新的再保计算，请到“计算状态查询”功能中查看具体进度。");
    	}
        jobParam.setExecutor(this.getUsername());
        jobParam.setExecuteDate(DateUtils.getNowDate());
        jobParam.setCalcType(CedeoutEnums.执行方式_手动.getValue());
        logger.info("执行再保补算功能 ---> jobParam:{}", ReinsuJsonUtil.toJsonString(jobParam));
        CompletableFuture.runAsync(() -> { reinsuHandlerJob.handler(jobParam); });
        return Result.success();
    }

    /**
     * 异常数据计算列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:anomalousData:list')")
    @GetMapping("/anomalousDataCalcList")
    public TableDataInfo anomalousDataCalcList(CedeoutBatchLogQuery cedeoutBatchLogQuery) {
        startPage();
        List<AnomalousDataDTO> list = dwsReinsuTradeService.selectAnomalousDataCalcList(cedeoutBatchLogQuery);
        return getDataTable(list);
    }

    /**
     * 导出异常数据计算列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:anomalousData:list')")
    @PostMapping("/anomalousDataCalcExport")
    public void anomalousDataCalcExport(HttpServletResponse response,CedeoutBatchLogQuery cedeoutBatchLogQuery) {
        List<AnomalousDataDTO> list = dwsReinsuTradeService.selectAnomalousDataCalcList(cedeoutBatchLogQuery);
        ExcelUtil<AnomalousDataDTO> util = new ExcelUtil<>(AnomalousDataDTO.class);
        util.exportExcel(response, list, "导出异常数据计算列表");
    }


    /**
     * 计算状态列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:dataStatus:list')")
    @GetMapping("/dataCalcStatusList")
    public TableDataInfo dataCalcStatusList(CedeoutBatchLogQuery cedeoutBatchLogQuery) {
        startPage();
        List<CedeoutBatchLogDTO> list = cedeoutBatchLogService.selectCedeoutBatchLogList(cedeoutBatchLogQuery);
        return getDataTable(list);
    }

    /**
     * 导出计算状态列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:dataStatus:list')")
    @PostMapping("/dataCalcStatusExport")
    public void export(HttpServletResponse response, CedeoutBatchLogQuery cedeoutBatchLogQuery) {
        List<CedeoutBatchLogDTO> list = cedeoutBatchLogService.selectCedeoutBatchLogList(cedeoutBatchLogQuery);
        ExcelUtil<CedeoutBatchLogDTO> util = new ExcelUtil<>(CedeoutBatchLogDTO.class);
        util.exportExcel(response, list, "导出计算状态列表");
    }

    /**
     * 执行未计算的分出/摊回数据（只查trade表进行计算，不产生新数据）
     * @param requestBody
     * @return
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:dataCalc:list')")
    @PostMapping("/runWaitCalcTrade")
    public Result runWaitCalcTrade(@RequestBody JSONObject requestBody){
    	String batchNo = StringUtils.trimToEmpty(requestBody.getString("batchNo"));
    	String secretKey = StringUtils.trimToEmpty(requestBody.getString("secretKey"));
    	if(StringUtils.isEmpty(secretKey) || StringUtils.isEmpty(batchNo)) {
			return Result.error("参数非法(param null)");
		}
    	if(!secretKey.equalsIgnoreCase(Md5Utils.hash(batchNo))){
			return Result.error("参数非法(500)");
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return Result.error("参数非法(404)");
		}
		CedeoutBatchLogDTO cedeoutBatchLogDTO = cedeoutBatchLogService.selectCedeoutBatchLogByBatchNo(batchNo);
		if(cedeoutBatchLogDTO == null) {
			return Result.error("参数非法(log not exist)");
		}
		if(cedeoutBatchLogDTO.getProgress() != CedeoutEnums.执行状态_执行中.getValue()) {
			return Result.error("参数非法(log progress finish)");
		}
		JobParamDTO jobParam = new JobParamDTO();
		jobParam.setExecutor(this.getUsername());
        jobParam.setExecuteDate(DateUtils.getNowDate());
        CompletableFuture.runAsync(() -> {
        	calculateReinsuTradeHandler.handler(batchNo, jobParam, cedeoutBatchLogDTO); 
        	cedeoutBatchLogDTO.setFailCount(null);
			cedeoutBatchLogDTO.setPassCount(null);
			cedeoutBatchLogDTO.setUpdateBy(jobParam.getExecutor());
			cedeoutBatchLogDTO.setUpdateTime(DateUtils.getNowDate());
        	cedeoutBatchLogDTO.setProgress(CedeoutEnums.执行状态_执行完成.getValue());
        	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLogDTO);
        });
        return Result.success("执行成功");
    }
}
