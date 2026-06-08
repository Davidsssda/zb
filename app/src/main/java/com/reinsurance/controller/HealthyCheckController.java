package com.reinsurance.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jd.lightning.common.annotation.Anonymous;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.system.service.ISysConfigService;
import com.reinsurance.constant.RsConstant;

/**
 * 健康检查
 * @author wzcking
 *
 */
@RestController
@RequestMapping("/healthy/check")
public class HealthyCheckController {
	
	@Autowired
	private ISysConfigService sysConfigService;
	
	@Anonymous
	@RequestMapping("/index")
    public Result index() {
		try {
			return Result.success(sysConfigService.selectConfigByKey(RsConstant.jobLimitRows));
		}catch(Exception e) {
			return Result.success(e.getMessage());
		}
    }
}
