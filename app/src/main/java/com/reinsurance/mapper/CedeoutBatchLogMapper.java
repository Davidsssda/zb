package com.reinsurance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.reinsurance.domain.CedeoutBatchLogEntity;
import com.reinsurance.query.CedeoutBatchLogQuery;

/**
 * 再保分出日志Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
public interface CedeoutBatchLogMapper 
{
    /**
     * 查询再保分出日志
     * 
     * @param id 再保分出日志主键
     * @return 再保分出日志
     */
    public CedeoutBatchLogEntity selectCedeoutBatchLogById(Long id);

    /**
     * 查询再保分出日志列表
     * 
     * @param cedeoutBatchLogQuery 再保分出日志
     * @return 再保分出日志集合
     */
    public List<CedeoutBatchLogEntity> selectCedeoutBatchLogList(CedeoutBatchLogQuery cedeoutBatchLogQuery);
    
    /**
     * 查询再保分出日志
     * 
     * @param batchNo 批次号
     * @return 再保分出日志
     */
    public CedeoutBatchLogEntity selectCedeoutBatchLogByBatchNo(@Param("batchNo") String batchNo);
    
    /**
     * 查询是否存有正在运行中的任务
     * @param cedeoutBatchLogQuery 再保分出日志
     * @return 再保分出日志集合
     */
    public int selectRunningBatchCount(CedeoutBatchLogQuery cedeoutBatchLogQuery);
    
    /**
     * 新增再保分出日志
     * 
     * @param cedeoutBatchLog 再保分出日志
     * @return 结果
     */
    public int insertCedeoutBatchLog(CedeoutBatchLogEntity cedeoutBatchLog);

    /**
     * 修改再保分出日志
     * 
     * @param cedeoutBatchLog 再保分出日志
     * @return 结果
     */
    public int updateCedeoutBatchLog(CedeoutBatchLogEntity cedeoutBatchLog);
    
    /**
     * 修改再保分出日志
     * 
     * @param cedeoutBatchLog 再保分出日志
     * @return 结果
     */
    public int updateCedeoutBatchLogCount(CedeoutBatchLogEntity cedeoutBatchLog);

    /**
     * 删除再保分出日志
     * 
     * @param id 再保分出日志主键
     * @return 结果
     */
    public int deleteCedeoutBatchLogById(Long id);

    /**
     * 批量删除再保分出日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutBatchLogByIds(Long[] ids);
}
