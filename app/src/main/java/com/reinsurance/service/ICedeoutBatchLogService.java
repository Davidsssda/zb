package com.reinsurance.service;

import java.util.List;

import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.JobParamDTO;
import com.reinsurance.query.CedeoutBatchLogQuery;

/**
 * 再保分出日志Service接口
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
public interface ICedeoutBatchLogService 
{
    /**
     * 查询再保分出日志
     * 
     * @param id 再保分出日志主键
     * @return 再保分出日志
     */
    public CedeoutBatchLogDTO selectCedeoutBatchLogById(Long id);

    /**
     * 查询再保分出日志列表
     * 
     * @param cedeoutBatchLogQuery 再保分出日志
     * @return 再保分出日志集合
     */
    public List<CedeoutBatchLogDTO> selectCedeoutBatchLogList(CedeoutBatchLogQuery cedeoutBatchLogQuery);
    
    /**
     * 查询再保分出日志
     * 
     * @param batchNo 批次号
     * @return 再保分出日志
     */
    public CedeoutBatchLogDTO selectCedeoutBatchLogByBatchNo(String batchNo);
    
    /**
     * 查询是否存有正在运行中的任务
     * @param isBackTrack
     * @return 再保分出日志集合
     */
    public int selectRunningBatchCount(Integer isBackTrack);
    
    /**
     * 新增再保分出日志
     * 
     * @param cedeoutBatchLogDTO 再保分出日志
     * @return 结果
     */
    public int insertCedeoutBatchLog(CedeoutBatchLogDTO cedeoutBatchLogDTO);

    /**
     * 修改再保分出日志
     * 
     * @param cedeoutBatchLogDTO 再保分出日志
     * @return 结果
     */
    public int updateCedeoutBatchLog(CedeoutBatchLogDTO cedeoutBatchLogDTO);
    
    /**
     * 修改再保分出日志的成功/失败条数
     * 
     * @param cedeoutBatchLogDTO 再保分出日志
     * @return 结果
     */
    public int updateCedeoutBatchLogCount(CedeoutBatchLogDTO cedeoutBatchLogDTO);

    /**
     * 批量删除再保分出日志
     * 
     * @param ids 需要删除的再保分出日志主键集合
     * @return 结果
     */
    public int deleteCedeoutBatchLogByIds(Long[] ids);

    /**
     * 删除再保分出日志信息
     * 
     * @param id 再保分出日志主键
     * @return 结果
     */
    public int deleteCedeoutBatchLogById(Long id);
    
    /**
     * 创建一个批次日志，并返回该对象（id无值）
     * @param batchNo
     * @param isBackTrack
     * @param jobParam
     * @return
     */
    public CedeoutBatchLogDTO insertBatchLog(String batchNo, Integer isBackTrack, JobParamDTO jobParam);
}
