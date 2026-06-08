package com.reinsurance.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.reinsurance.service.ICacheService;

import lombok.extern.slf4j.Slf4j;

/**
 * 刷新缓存数据
 * @author wzcking
 *
 */
@Slf4j
@Component("refreshCacheDataJob")
public class RefreshCacheDataJob {
	
	@Autowired
	private ICacheService cacheService;
	
	public void run(){
		long start = System.currentTimeMillis();
		log.info("刷新缓存数据任务开始执行");
		cacheService.initCacheData();
		log.info("刷新缓存数据任务完成, 耗时(秒):{}", (System.currentTimeMillis() - start)/1000);
	}
}
