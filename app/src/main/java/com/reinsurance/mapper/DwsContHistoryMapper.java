package com.reinsurance.mapper;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.reinsurance.domain.DwsContHistoryEntity;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;

/**
 * 保单变化轨迹快照Mapper接口
 * @author admin
 * @date 2024-12-25
 */
@DataSource(DataSourceType.SLAVE)
public interface DwsContHistoryMapper {
	
	/**
	 * 批量插入保单给付责任信息来自v_dws_cont_liability
	 * @param batchNo	批次号
	 * @param batchDate	写入数据时间
	 * @param trackStartDate	快照的起始日（yyyy-MM-dd）
	 * @param trackEndDate	快照的截止日（yyyy-MM-dd）
	 * @return
	 */
	int insertBatchDwsContHistoryFromCont(@Param("batchNo") String batchNo, @Param("batchDate") Date batchDate, @Param("trackStartDate") String trackStartDate, @Param("trackEndDate") String trackEndDate);
	
	/**
	 * 批量插入保全记录来自v_dws_edor
	 * @param batchNo	批次号
	 * @param batchDate	写入数据时间
	 * @param trackStartDate	快照的起始日（yyyy-MM-dd）
	 * @param trackEndDate	快照的截止日（yyyy-MM-dd）
	 * @param edorTypes	保全项目编码集合
	 * @return
	 */
	int insertBatchDwsContHistoryFromEdor(@Param("batchNo") String batchNo, @Param("batchDate") Date batchDate, @Param("trackStartDate") String trackStartDate, @Param("trackEndDate") String trackEndDate, @Param("edorTypes") List<String> edorTypes);
	
	/**
	 * 批量插入理赔记录来自v_dws_claim
	 * @param batchNo	批次号
	 * @param batchDate	写入数据时间
	 * @param trackStartDate	快照的起始日（yyyy-MM-dd）
	 * @param trackEndDate	快照的截止日（yyyy-MM-dd）
	 * @return
	 */
	int insertBatchDwsContHistoryFromClaim(@Param("batchNo") String batchNo, @Param("batchDate") Date batchDate, @Param("trackStartDate") String trackStartDate, @Param("trackEndDate") String trackEndDate);
	
	/**
	 * 批量插入满期记录来自v_policy_state
	 * @param batchNo	批次号
	 * @param batchDate	写入数据时间
	 * @param trackStartDate	快照的起始日（yyyy-MM-dd）
	 * @param trackEndDate	快照的截止日（yyyy-MM-dd）
	 * @return
	 */
	int insertBatchDwsContHistoryFromExpired(@Param("batchNo") String batchNo, @Param("batchDate") Date batchDate, @Param("trackStartDate") String trackStartDate, @Param("trackEndDate") String trackEndDate);
	
	/**
	 * 批量插入保单失效记录来自v_policy_state
	 * @param batchNo	批次号
	 * @param batchDate	写入数据时间
	 * @param trackStartDate	快照的起始日（yyyy-MM-dd）
	 * @param trackEndDate	快照的截止日（yyyy-MM-dd）
	 * @return
	 */
	int insertBatchDwsContHistoryFromInvalid(@Param("batchNo") String batchNo, @Param("batchDate") Date batchDate, @Param("trackStartDate") String trackStartDate, @Param("trackEndDate") String trackEndDate);
	
	/**
	 * 查询子数据需要快照的未快照的总条数
	 * @param busiType
	 * @param subTrackStatus
	 * @return
	 */
	int selectWiatSubDataHistoryCount(@Param("busiType") Integer busiType, @Param("subTrackStatus") Integer subTrackStatus);
	
	/**
	 * 查询子数据需要快照的未快照的数据（分页处理）
	 * @param dwsContHistoryQuery（busiType, subTrackStatus, pageSize, startRows）
	 * @return
	 */
    List<DwsContHistoryEntity> selectWiatSubDataHistoryList(DwsContHistoryEntity dwsContHistoryQuery);
    
    /**
	 * 保全生效后需要快照的保单给付责任（需要插入到t_dws_edor_cont_liability）
	 * @param contNos	需要分出快照保全涉及到的保单号
	 * @return
	 */
	List<DwsContHistoryEntity> selectEdorCauseContLiabilityList(@Param("contNos") List<String> contNos);
	
	/**
	 * 查询保单变化轨迹快照行数
	 * @param dwsContHistoryQuery
	 * @return
	 */
    int selectDwsContReLiabilityCount(DwsContHistoryEntity dwsContHistoryQuery);
    
	/**
	 * 查询保单变化轨迹快照
	 * @param dwsContHistoryQuery
	 * @return
	 */
    List<DwsContHistoryEntity> selectDwsContReLiabilityList(DwsContHistoryEntity dwsContHistoryQuery);
    
    /**
	 * 根据保全的uniqueKey查询出对应保单的再保责任
	 * @param mysqlBaseName
	 * @param uniqueKeyList
	 * @return
	 */
	List<DwsContHistoryEntity> selectEdorContReLiabilityByUniqueKeys(@Param("mysqlBaseName")String mysqlBaseName, @Param("uniqueKeyList") List<String> uniqueKeyList);
    
	
	/**
	 * 查询某个险种、给付责任已经理赔过的次数
	 * @param claim
	 * @return
	 */
	public int selectContAlreadyClamCountByExpiryDate(DwsContHistoryEntity claim);
	
	/**
	 * 获取未处理的保单再保责任列表
	 * @param busiType
	 * @param handleStatus	处理状态
	 * @param limit	取多少条
	 * @return
	 */
	public List<DwsContHistoryEntity> selectContLiabilityList(@Param("busiType") Integer busiType, @Param("limit") Integer limit);
	
	/**
	 * 获取未处理的保全列表
	 * @param busiType
	 * @param handleStatus	处理状态
	 * @param endDate	截止日期
	 * @param limit	取多少条
	 * @return
	 */
	public List<DwsContHistoryEntity> selectEdorList(@Param("busiType") Integer busiType, @Param("handleStatus") Integer handleStatus, @Param("endDate") Date endDate, @Param("limit") Integer limit);
	
	/**
	 * 获取未处理的理赔
	 * @param mysqlBaseName
	 * @param busiType
	 * @param handleStatus	处理状态
	 * @param endDate	截止日期
	 * @param limit	取多少条
	 * @return
	 */
	public List<DwsContHistoryEntity> selectCalimList(@Param("mysqlBaseName")String mysqlBaseName, @Param("busiType") Integer busiType, @Param("handleStatus") Integer handleStatus, @Param("endDate") Date endDate, @Param("limit") Integer limit);
	
	/**
	 * 获取未处理的满期列表
	 * @param busiType
	 * @param handleStatus	处理状态
	 * @param endDate	截止日期
	 * @param limit	取多少条
	 * @return
	 */
	public List<DwsContHistoryEntity> selectExpiredList(@Param("busiType") Integer busiType, @Param("handleStatus") Integer handleStatus, @Param("endDate") Date endDate, @Param("limit") Integer limit);
	
	/**
	 * 获取未处理的失效列表（不含满期）
	 * @param busiType
	 * @param handleStatus	处理状态
	 * @param endDate	截止日期
	 * @param limit	取多少条
	 * @return
	 */
	public List<DwsContHistoryEntity> selectInvalidList(@Param("busiType") Integer busiType, @Param("handleStatus") Integer handleStatus, @Param("endDate") Date endDate, @Param("limit") Integer limit);
	
	/**
	 * 获取未处理的失效列表（含满期）
	 * @param busiTypes
	 * @param handleStatus	处理状态
	 * @param endDate	截止日期
	 * @param limit	取多少条
	 * @return
	 */
	public List<DwsContHistoryEntity> selectInvalidExpiredList(@Param("busiTypes") List<Integer> busiTypes, @Param("handleStatus") Integer handleStatus, @Param("endDate") Date endDate, @Param("limit") Integer limit);
	
	/**
	 * 获取一个保单给付责任对象（根据险种号、保单年度、保单月份查询一条）
	 * @param dwsContHistoryQuery
	 * @return
	 */
	public DwsContHistoryEntity selectOneDwsContHistoryByPol(DwsContHistoryEntity dwsContHistoryQuery);
}
