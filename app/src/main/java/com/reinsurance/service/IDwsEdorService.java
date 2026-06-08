package com.reinsurance.service;

import java.util.List;
import java.util.Map;

import com.reinsurance.domain.DwsEdorEntity;
import com.reinsurance.domain.DwsEdorLabelEntity;


public interface IDwsEdorService {

	/**
     * 保全列表
     * 
     * @param dwsEdorEntity 保全
     * @return 保全列表集合
     */
	List<DwsEdorEntity> selectDwsEdorList(DwsEdorEntity dwsEdorEntity);
	
	/**
	 * 批量插入保全记录
	 * @param dwsEdorLabelEntity
	 * @return
	 */
	int insertBatchDwsEdorLabel(DwsEdorLabelEntity dwsEdorLabelEntity);
	
    /**
     * 保全记录列表
     * @param dwsEdorLabelEntity 保全记录
     * @return 保全列表集合
     */
    List<DwsEdorLabelEntity> selectDwsEdorLabelList(DwsEdorLabelEntity dwsEdorLabelEntity);
    
    /**
     * 批量修改保全记录处理状态
     * @param updateDwsEdorLabelList
     * @return
     */
    boolean updateBatchDwsEdorLabel(List<Map<String, Object>> updateDwsEdorLabelList);
}
