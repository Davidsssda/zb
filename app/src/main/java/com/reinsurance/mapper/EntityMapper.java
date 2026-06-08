package com.reinsurance.mapper;

import com.reinsurance.dto.InsertBatchParamDTO;

public interface EntityMapper {

    /**
     * 批量插入
     * @param insertBatchParams 参数
     * @return 受影响行数
     */
    int insertBatch(InsertBatchParamDTO insertBatchParams);

}
