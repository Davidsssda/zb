package com.reinsurance.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.domain.VirtualFieldEntity;
import com.reinsurance.dto.CedeoutBatchLogDTO;

public interface IDwsContHistoryService {
	
	/**
	 * 批量插入保单快照，执行步骤如下：<br/>
	 * 0、新单来自v_dws_cont_liability<br/>
	 * 1、续期来自v_dws_cont_liability<br/>
	 * 2、保全来自v_dws_edor<br/>
	 * 3、理赔来自v_dws_claim<br/>
	 * 4、满期来自v_dws_policy_state<br/>
	 * 5、失效来自v_dws_policy_state<br/>
	 * @param batchNo	批次号
	 * @param batchDate	写入数据时间
	 * @param trackStartDate	开始快照的起始日（yyyy-MM-dd）
	 * @param trackEndDate	开始快照的截止日（yyyy-MM-dd）
	 * @return
	 */
	public void insertBatchDwsContHistory(String batchNo, Date batchDate, String trackStartDate, String trackEndDate);
	
	/**
	 * 查询某个险种、给付责任已经理赔过的次数
	 * @param claim
	 * @return
	 */
	public int selectContAlreadyClamCountByExpiryDate(DwsContHistoryEntity claim);
	
	/**
	 * 获取未处理的业务数据列表
	 * @param busiType	业务类型
	 * @param handleStatus	处理状态
	 * @param endDate	截止日期
	 * @param limit	取多少条
	 * @return
	 */
	public List<DwsContHistoryEntity> selectHistoryListByBusiType(String mysqlBaseName, Integer busiType, Integer handleStatus, Date endDate, Integer limit);
	
	/**
	 * 根据保全的uniqueKey获取保全后保单的再保信息集合
	 * @param mysqlBaseName
	 * @param contHistoryList	保全集合
	 * @return
	 */
	public Map<String, List<DwsContHistoryEntity>> selectEdorContReLiabilityByUniqueKeys(String mysqlBaseName, List<DwsContHistoryEntity> contHistoryList);
	
	/**
	 * 更新处理状态
	 * @param historyList
	 * @return
	 */
	public boolean updateBatchHistoryHandleStatus(List<Map<String, Object>> historyList);
	
	/**
	 * 执行保单的回溯逻辑
	 * @param cedeoutBatchLog	批处理日志对象
	 * @param dataBaseEntity	查询SQL中用到的数据库实例名
	 * @param cedeoutConfigMap	回溯方案的配置类信息
	 * @throws 
	 */
	public void runTrackContHistoryLogic(CedeoutBatchLogDTO cedeoutBatchLog, VirtualFieldEntity dataBaseEntity, Map<String, Object> cedeoutConfigMap)throws Exception;
}
