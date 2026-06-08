package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.DwsEdorLabelEntity;

/**
 * 保全记录Mapper接口
 * 
 * @author wzcking
 * @date 2024-12-19
 */
public interface DwsEdorLabelMapper
{
	/**
	 * 批量插入保全记录
	 * @param dwsEdorLabelEntity
	 * @return
	 */
	int insertBatchDwsEdorLabel(DwsEdorLabelEntity dwsEdorLabelEntity);
	
    /**
     * 保全列表
     * @param dwsEdorLabelEntity 保全记录
     * @return 保全列表集合
     */
    List<DwsEdorLabelEntity> selectDwsEdorLabelList(DwsEdorLabelEntity dwsEdorLabelEntity);
    
}