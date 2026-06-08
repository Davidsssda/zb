package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.DwsEdorEntity;

/**
 * 保全物化视图Mapper接口
 * 
 * @author admin
 * @date 2024-04-19
 */
public interface DwsEdorMapper
{
    /**
     * 保全列表
     * 
     * @param dwsEdorEntity 保全
     * @return 保全列表集合
     */
    List<DwsEdorEntity> selectDwsEdorList(DwsEdorEntity dwsEdorEntity);
    
}