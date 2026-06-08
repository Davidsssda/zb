package com.reinsurance.controller;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.alibaba.fastjson2.JSONObject;
import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.sign.Md5Utils;
import com.reinsurance.enums.BasicDataEnums.RedisKeyModule;
import com.reinsurance.service.IBasicDataService;
import com.reinsurance.service.IDeleteJobTradeDataService;
import com.reinsurance.service.IRedisService;


@RestController
@RequestMapping("/admin/operate")
public class AdminOperateController extends BaseController{
	
	@Autowired
	private IRedisService redisService;
	
	@Autowired
	private IBasicDataService basicDataService;
	
	@Autowired
	private IDeleteJobTradeDataService deleteJobTradeDataService;

    /**
     * 删除再保分出日志
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutBatchLog:remove')")
    @Log(title = "再保分出日志", businessType = BusinessType.DELETE)
	@DeleteMapping("/deleteTrade")
    public Result remove(@RequestBody JSONObject requestBody){
    	String batchNo = requestBody.getString("batchNo");
    	String secretKey = requestBody.getString("secretKey");
    	deleteJobTradeDataService.deleteCedeoutBatchLogByBatchNo(secretKey, batchNo);
    	deleteJobTradeDataService.deleteDwsReinsuPolicyLiabilityByBatchNo(secretKey, batchNo);
    	int result = deleteJobTradeDataService.deleteDwsReinsuTradeByBatchNo(secretKey, batchNo);
        return Result.success(result);
    }
    
    /**
     * 刷新物化视图
     * @param requestBody
     * @return
     */
    @PostMapping("/refreshView")
    @PreAuthorize("@ss.hasPermi('reinsurance:dataCalc:list')")
    @Log(title = "刷新视图", businessType = BusinessType.OTHER)
    public Result refreshView(@RequestBody JSONObject requestBody) {
    	String viewName = StringUtils.trimToEmpty(requestBody.getString("viewName"));
    	String secretKey = StringUtils.trimToEmpty(requestBody.getString("secretKey"));
    	return basicDataService.refreshView(viewName, secretKey);
    }
    
    @PostMapping("/slaveQuerySQL")
    public Result slaveQuerySQL(@RequestBody String sql) {
    	return basicDataService.slaveQuerySQL(sql);
    }
    
    @PostMapping("/masterQuerySQL")
    public Result masterQuerySQL(@RequestBody String sql) {
    	return basicDataService.masterQuerySQL(sql);
    }
    
    @PostMapping("/deleteRedis")
    public Result deleteRedis(@RequestBody JSONObject requestBody) {
    	String redisKey = StringUtils.trimToEmpty(requestBody.getString("redisKey"));
    	String secretKey = StringUtils.trimToEmpty(requestBody.getString("secretKey"));
    	if(StringUtils.isEmpty(secretKey) || StringUtils.isEmpty(redisKey)) {
			return Result.error("参数非法(param null)");
		}
    	if(!secretKey.equalsIgnoreCase(Md5Utils.hash(redisKey))){
			return Result.error("参数非法(500)");
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return Result.error("参数非法(404)");
		}
    	boolean result = redisService.deleteByKey(RedisKeyModule.getModuleByCode(redisKey));
    	return Result.success("执行完成", result);
    }
}
