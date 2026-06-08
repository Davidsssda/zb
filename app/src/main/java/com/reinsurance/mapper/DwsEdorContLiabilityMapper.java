package com.reinsurance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.reinsurance.domain.DwsEdorContLiabilityEntity;

public interface DwsEdorContLiabilityMapper {
	
	/**
	 * 批量插入数据
	 * @param dwsEdorContLiabilityList
	 * @return
	 */
	int insertBatchEdorContLiability(@Param("contLiabilityList") List<DwsEdorContLiabilityEntity> dwsEdorContLiabilityList);
	
	/**
	 * 获取一条保全快照的保单给付责任信息
	 * @param dwsEdorContLiabilityQuery
	 * @return
	 */
	DwsEdorContLiabilityEntity selectOneDwsEdorContLiability(DwsEdorContLiabilityEntity dwsEdorContLiabilityQuery);
	
}
