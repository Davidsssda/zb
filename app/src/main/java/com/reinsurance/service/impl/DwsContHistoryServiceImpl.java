package com.reinsurance.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableMap;
import com.jd.finance.common.dto.StarRocksOperationResult;
import com.jd.finance.common.util.JsonUtil;
import com.jd.finance.common.util.StarRocksConnector;
import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.core.domain.R;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.DwsContHistoryEntity;
import com.reinsurance.domain.DwsEdorContLiabilityEntity;
import com.reinsurance.domain.DwsReinsuPolicyLiabilityEntity;
import com.reinsurance.domain.VirtualFieldEntity;
import com.reinsurance.dto.CedeoutBatchLogDTO;
import com.reinsurance.dto.CedeoutProgrammeDTO;
import com.reinsurance.dto.CedeoutProgrammeLiabilityDTO;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.enums.BasicDataEnums.HandleStatus;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.mapper.DwsContHistoryMapper;
import com.reinsurance.service.ICedeoutBatchLogService;
import com.reinsurance.service.IDwsContHistoryService;
import com.reinsurance.service.IDwsReinsuPolicyLiabilityService;
import com.reinsurance.track.ContTrackAdapter;
import com.reinsurance.track.factory.ContTrackAdapterFactory;
import com.reinsurance.utils.CedeoutUtils;
import com.reinsurance.utils.ReinsuJsonUtil;
import com.reinsurance.utils.ReinsuObjectUtil;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@DataSource(DataSourceType.SLAVE)
public class DwsContHistoryServiceImpl implements IDwsContHistoryService {
	
	@Autowired
    private StarRocksConnector starRocksConnector;
	
	@Autowired
	private DwsContHistoryMapper dwsContHistoryMapper;
	
	@Autowired
	private ICedeoutBatchLogService cedeoutBatchLogService;
	
	@Autowired
	private IDwsReinsuPolicyLiabilityService dwsReinsuPolicyLiabilityService;
	
	@Override
	public void insertBatchDwsContHistory(String batchNo, Date batchDate, String trackStartDate, String trackEndDate) {
		try {
			List<String> edorTypes = Arrays.asList(CedeoutStrEnums.保全_犹退.getValue(), CedeoutStrEnums.保全_退保.getValue(), CedeoutStrEnums.保全_协退.getValue(), 
									CedeoutStrEnums.保全_加保.getValue(), CedeoutStrEnums.保全_复效.getValue(), CedeoutStrEnums.保全_新增险种.getValue(), CedeoutStrEnums.保全_回退.getValue());
			
			long start = System.currentTimeMillis();
			int insertRows = dwsContHistoryMapper.insertBatchDwsContHistoryFromCont(batchNo, batchDate, trackStartDate, trackEndDate);
			log.info("再保保单数据快照结束, batchNo:{}, insertRows:{}, costTime:{}", batchNo, insertRows, (System.currentTimeMillis() - start));
			
			start = System.currentTimeMillis();
			insertRows = dwsContHistoryMapper.insertBatchDwsContHistoryFromEdor(batchNo, batchDate, trackStartDate, trackEndDate, edorTypes);
			log.info("再保保全数据快照结束, batchNo:{}, insertRows:{}, costTime:{}", batchNo, insertRows, (System.currentTimeMillis() - start));
			
			start = System.currentTimeMillis();
			insertRows = dwsContHistoryMapper.insertBatchDwsContHistoryFromClaim(batchNo, batchDate, trackStartDate, trackEndDate);
			log.info("再保理赔数据快照结束, batchNo:{}, insertRows:{}, costTime:{}", batchNo, insertRows, (System.currentTimeMillis() - start));
			
			start = System.currentTimeMillis();
			insertRows = dwsContHistoryMapper.insertBatchDwsContHistoryFromExpired(batchNo, batchDate, trackStartDate, trackEndDate);
			log.info("再保满期数据快照结束, batchNo:{}, insertRows:{}, costTime:{}", batchNo, insertRows, (System.currentTimeMillis() - start));
			
			start = System.currentTimeMillis();
			insertRows = dwsContHistoryMapper.insertBatchDwsContHistoryFromInvalid(batchNo, batchDate, trackStartDate, trackEndDate);
			log.info("再保失效数据快照结束, batchNo:{}, insertRows:{}, costTime:{}", batchNo, insertRows, (System.currentTimeMillis() - start));
			
			this.edorSnapshotContLiability(batchNo);
		}catch(Exception e) {
			log.error("再保数据快照出错, batchNo:{}, trackEndDate:{}", batchNo, trackEndDate, e);
		}
	}
	
	@Override
	public int selectContAlreadyClamCountByExpiryDate(DwsContHistoryEntity claim) {
		return dwsContHistoryMapper.selectContAlreadyClamCountByExpiryDate(claim);
	}

	@Override
	public List<DwsContHistoryEntity> selectHistoryListByBusiType(String mysqlBaseName, Integer busiType, Integer handleStatus, Date endDate, Integer limit) {
		List<DwsContHistoryEntity> result = null;
		if(CedeoutEnums.业务类型_保全.getValue() == busiType) {
			result = dwsContHistoryMapper.selectEdorList(busiType, handleStatus, endDate, limit);
		}else if (CedeoutEnums.业务类型_理赔.getValue() == busiType) {
			result = dwsContHistoryMapper.selectCalimList(mysqlBaseName, busiType, handleStatus, endDate, limit);
		}else if(CedeoutEnums.业务类型_满期.getValue() == busiType) {
			result = dwsContHistoryMapper.selectExpiredList(busiType, handleStatus, endDate, limit);
		}else if(CedeoutEnums.业务类型_失效.getValue() == busiType) {
			result = dwsContHistoryMapper.selectInvalidList(busiType, handleStatus, endDate, limit);
		}else if(CedeoutEnums.业务类型_失效满期.getValue() == busiType) {
			List<Integer> busiTypes = Arrays.stream(CedeoutEnums.业务类型_失效满期.getName().split(",")).map(Integer::parseInt).collect(Collectors.toList());
			result = dwsContHistoryMapper.selectInvalidExpiredList(busiTypes, handleStatus, endDate, limit);
		}else {
			log.info("保单变化轨迹快照表业务类有误, busiType:{}, handleStatus:{}, limit:{}", busiType, handleStatus, limit);
		}
		return result;
	}

	@Override
	public Map<String, List<DwsContHistoryEntity>> selectEdorContReLiabilityByUniqueKeys(String mysqlBaseName, List<DwsContHistoryEntity> contHistoryList) {
		Map<String, List<DwsContHistoryEntity>> edorContLiabilityMap = MapUtil.newHashMap();
		List<String> uniqueKeyList = contHistoryList.stream()
				.filter(e -> CedeoutEnums.业务类型_保全.getValue() == e.getBusiType())
				.filter(e -> CedeoutUtils.edorIsCedeout(e.getEdorType())).map(DwsContHistoryEntity::getUniqueKey)
				.collect(Collectors.toList());
		if(CollUtil.isNotEmpty(uniqueKeyList)) {
			List<DwsContHistoryEntity> edorContLiabilityList = dwsContHistoryMapper.selectEdorContReLiabilityByUniqueKeys(mysqlBaseName, uniqueKeyList);
			if(CollUtil.isNotEmpty(edorContLiabilityList)) {
				edorContLiabilityMap = edorContLiabilityList.stream().collect(Collectors.groupingBy(DwsContHistoryEntity::getUniqueKey));
			}
		}
		return edorContLiabilityMap;
	}
	
	@Override
	public boolean updateBatchHistoryHandleStatus(List<Map<String, Object>> historyList) {
		StarRocksOperationResult operationResult = null;
    	try {
    		String jsonData = ReinsuJsonUtil.toJsonString(historyList);
    		String columnNames = "busi_type,unique_key,handle_status,handle_date,handle_error_num,handle_error_msg";
			operationResult = starRocksConnector.update("t_dws_cont_history", jsonData, columnNames);
			log.info("批量更新记录处理状态完成, starRocksResult:{}", ReinsuJsonUtil.toJsonString(operationResult));
			return ("success").equalsIgnoreCase(operationResult.getStatus()) ? true : false;
    	}catch(Exception e) {
    		log.error("starRocks更新记录处理状态失败, operationResult:{}", JsonUtil.toJSONString(operationResult));
    		return false;
    	}
	}
	
	@Override
	public void runTrackContHistoryLogic(CedeoutBatchLogDTO cedeoutBatchLog, VirtualFieldEntity dataBaseEntity, Map<String, Object> cedeoutConfigMap)throws Exception {
		String batchNo = cedeoutBatchLog.getBatchNo();
		List<Map<String, Object>> updatePolicyLiabilityList = new ArrayList<Map<String, Object>>();
		try {
			//将t_dws_cont_history匹配方案合并报转换后插入到t_dws_reinsu_policy_liability表中
			List<CedeoutProgrammeDTO> programmes = this.insertHistoryConvertRePolicyLiability(batchNo, dataBaseEntity.getMysqlBaseName(), cedeoutConfigMap);
			if(CollUtil.isEmpty(programmes)) {
				log.info("再保回溯方案任务执行结束(回溯方案再保责任匹配有误), batchNo:{}, Query:{}", batchNo);
				return;
			}
			//查询所有回溯方案涉及的业务总条数
			DwsContHistoryEntity dwsContHistoryQuery = new DwsContHistoryEntity();
			dwsContHistoryQuery.setBatchNo(batchNo);
			dwsContHistoryQuery.getParams().put("programmes", programmes);
			dwsContHistoryQuery.setHandleStatus(HandleStatus.未处理.getCode());
			dwsContHistoryQuery.setMysqlBaseName(dataBaseEntity.getMysqlBaseName());
			dwsContHistoryQuery.setDataWarehouseName(dataBaseEntity.getDataWarehouseName());
			int totalRows = dwsContHistoryMapper.selectDwsContReLiabilityCount(dwsContHistoryQuery);
			if(totalRows <= 0) {
				log.info("再保回溯方案任务执行结束(未查询到需要回溯的保单), batchNo:{}, Query:{}", batchNo, ReinsuJsonUtil.toJsonString(dwsContHistoryQuery));
				return;
			}
			//计算出总页数，将业务数据分批次（分页）进行处理
			final int pageSize = RsConstant.trackAdapterBatchSize;
			final int totalPage = (totalRows+pageSize-1)/pageSize;
			for(int pageNo=1; pageNo<=totalPage; pageNo++) {
				int startRows = (pageNo - 1) * pageSize;
				dwsContHistoryQuery.setPageSize(pageSize);
				dwsContHistoryQuery.setStartRows(startRows);
				try{
					int passCount = 0;
					int failCount = 0;
					List<DwsContHistoryEntity> contHistoryList = dwsContHistoryMapper.selectDwsContReLiabilityList(dwsContHistoryQuery);
					if(CollUtil.isEmpty(contHistoryList)) {
						log.info("再保回溯方案任务执行结束(未查询到需要回溯的保单), batchNo:{}, totalPage:{}, Query:{}", batchNo, totalPage, ReinsuJsonUtil.toJsonString(dwsContHistoryQuery));
						break;
					}
					Map<String, List<DwsContHistoryEntity>> edorContLiabilityMap = this.selectEdorContReLiabilityByUniqueKeys(dwsContHistoryQuery.getMysqlBaseName(), contHistoryList);
					for(DwsContHistoryEntity contHistory : contHistoryList) {//逐条处理业务
						String handleErrorMsg = "";
						int handleStatus = HandleStatus.处理成功.getCode();
						try {
							ContTrackAdapter contTrackAdapter = ContTrackAdapterFactory.getAdapter(contHistory.getBusiType());
							R<Map<String, Integer>> result = contTrackAdapter.processor(batchNo, cedeoutConfigMap, contHistory, edorContLiabilityMap.get(contHistory.getUniqueKey()));
							handleStatus = R.FAIL == result.getCode() ? HandleStatus.处理失败.getCode() : handleStatus;
							passCount += result.getData().get(RsConstant.passCount);
							failCount += result.getData().get(RsConstant.failCount);
						}catch(Exception e) {
							handleErrorMsg = "系统异常" + e.getMessage();
							handleStatus = HandleStatus.处理失败.getCode();
							log.error("再保回溯方案任务执行中(单笔出错), busiType:{}, uniqueKey:{}, 原因:", contHistory.getBusiType(), contHistory.getUniqueKey(), e);
						}
						if(contHistory.getBusiType() == CedeoutEnums.业务类型_新单.getValue() || contHistory.getBusiType() == CedeoutEnums.业务类型_续期.getValue()) {
							updatePolicyLiabilityList.add(ImmutableMap.of("id", contHistory.getId(), "handle_status", handleStatus, "handle_date", DateUtils.getNowDate(), "handle_error_msg", handleErrorMsg, "handle_error_num", contHistory.getHandleErrorNum() + 1));
						}
					}
					if((passCount > 0 || failCount > 0) && cedeoutBatchLog != null) {
						cedeoutBatchLog.setPassCount(passCount);
						cedeoutBatchLog.setFailCount(failCount);
			        	cedeoutBatchLogService.updateCedeoutBatchLogCount(cedeoutBatchLog);
					}
					log.info("再保回溯方案任务执行中(完成一页), batchNo:{}, totalPage:{}, pageNo:{}", batchNo, totalPage, pageNo);
				}catch(Exception e) {
					log.info("再保回溯方案任务处理出错, batchNo:{}, Query:{}, 原因:", batchNo,  ReinsuJsonUtil.toJsonString(dwsContHistoryQuery), e);
				}
			}
		}catch(Exception e) {
			throw e;
		}finally {
			dwsReinsuPolicyLiabilityService.updateBatchhDwsReinsuPolicyLiability(updatePolicyLiabilityList);
		}
	}
	
	
	/**
	 * 保全(需要分出)的保单数据快照
	 * @param batchNo
	 * @throws Exception
	 */
	private void edorSnapshotContLiability(String batchNo)throws Exception {
		long start = System.currentTimeMillis();
		List<Map<String, Object>> updateContHistoryList = new ArrayList<Map<String, Object>>();
		try {
			log.info("保全(需要分出)的保单数据快照开始, batchNo:{}", batchNo);
			int totalRows = dwsContHistoryMapper.selectWiatSubDataHistoryCount(CedeoutEnums.业务类型_保全.getValue(), HandleStatus.未处理.getCode());
			if(totalRows <= 0) {
				log.info("保全(需要分出)的保单数据快照结束(无数据), batchNo:{}", batchNo);
				return;
			}
			final int pageSize = RsConstant.edorTrackBatchSize;
			final int totalPage = (totalRows+pageSize-1)/pageSize;
			log.info("保全(需要分出)的保单数据快照分页处理中, batchNo:{}, totalPage:{}, totalRows:{}", batchNo, totalPage, totalRows);
			for(int pageNo=1; pageNo<=totalPage; pageNo++) {
				int startRows = (pageNo - 1) * pageSize;
				DwsContHistoryEntity dwsContHistoryQuery = new DwsContHistoryEntity(CedeoutEnums.业务类型_保全.getValue(), HandleStatus.未处理.getCode(), pageSize, startRows);
				try{
					List<DwsContHistoryEntity> wiatSubDataHistoryList = dwsContHistoryMapper.selectWiatSubDataHistoryList(dwsContHistoryQuery);
					if(CollUtil.isEmpty(wiatSubDataHistoryList)) {
						log.info("保全(需要分出)的保单数据快照(无数据), totalPage:{}, Query:{}", totalPage, ReinsuJsonUtil.toJsonString(dwsContHistoryQuery));
						break;
					}
					List<String> contNos = wiatSubDataHistoryList.stream().map(DwsContHistoryEntity::getContNo).distinct().collect(Collectors.toList());
					List<DwsContHistoryEntity> edorCauseContLiabilityList = dwsContHistoryMapper.selectEdorCauseContLiabilityList(contNos);
					Map<String, List<DwsContHistoryEntity>> edorCauseContLiabilityMap = MapUtil.newHashMap();
					if(CollUtil.isNotEmpty(edorCauseContLiabilityList)) {
						edorCauseContLiabilityMap = edorCauseContLiabilityList.stream().collect(Collectors.groupingBy(DwsContHistoryEntity::getContNo));
					}
					String remark = "";
					List<DwsEdorContLiabilityEntity> insertEdorContLiabilityList = new ArrayList<DwsEdorContLiabilityEntity>();
					for(DwsContHistoryEntity wiatSubDataHistory : wiatSubDataHistoryList) {
						Integer subTrackStatus = HandleStatus.处理成功.getCode();
						List<DwsContHistoryEntity> contLiabilityList = edorCauseContLiabilityMap.get(wiatSubDataHistory.getContNo());
						if(CollUtil.isEmpty(contLiabilityList)) {
							subTrackStatus = HandleStatus.处理失败.getCode(); remark = "未匹配到保单信息";
						}else {
							List<DwsEdorContLiabilityEntity> curentEdorContLiabilityList = ReinsuObjectUtil.convertList(contLiabilityList, DwsEdorContLiabilityEntity.class);
							if(CollUtil.isEmpty(curentEdorContLiabilityList) || contLiabilityList.size() != curentEdorContLiabilityList.size()) {
								subTrackStatus = HandleStatus.处理失败.getCode(); remark = "匹配保单有误";
							}else {
								curentEdorContLiabilityList.forEach(contLiability ->{
									contLiability.setCreateTime(DateUtils.getNowDate());
									contLiability.setUpdateTime(DateUtils.getNowDate());
									contLiability.setIsDel(CedeoutEnums.未删除.getValue());
									contLiability.setUniqueKey(wiatSubDataHistory.getUniqueKey());
								});
								insertEdorContLiabilityList.addAll(curentEdorContLiabilityList);
							}
						}
						updateContHistoryList.add(ImmutableMap.of("busi_type", wiatSubDataHistory.getBusiType(), "unique_key", wiatSubDataHistory.getUniqueKey(), "sub_track_status", subTrackStatus, "remark", remark));
					}
					String insertResultJson = "没有需要插入的数据";
					if(CollUtil.isNotEmpty(insertEdorContLiabilityList)) {
						StarRocksOperationResult starRocksResult = starRocksConnector.insert("t_dws_edor_cont_liability", ReinsuJsonUtil.toSnakeCaseJsonString(insertEdorContLiabilityList));
						insertResultJson = ReinsuJsonUtil.toJsonString(starRocksResult);
					}
					log.info("保全(需要分出)的保单数据快照完成一页, batchNo:{}, totalPage:{}, pageNo:{}, insertResult:{}", batchNo, totalPage, pageNo, insertResultJson);
				}catch(Exception e) {
					log.info("保全(需要分出)的保单数据快照出错一页, batchNo:{}, totalPage:{}, pageNo:{}, 原因:", batchNo, totalPage, pageNo, e);
				}
			}
			String columnNames = "busi_type,unique_key,sub_track_status,remark";
			StarRocksOperationResult starRocksResult = starRocksConnector.update("t_dws_cont_history", ReinsuJsonUtil.toJsonString(updateContHistoryList), columnNames);
			String updateResultJson = ReinsuJsonUtil.toJsonString(starRocksResult);
			log.info("保全(需要分出)的保单数据快照结束, batchNo:{}, updateRows:{}, costTime:{}, updateResultJson:{}", batchNo, updateContHistoryList.size(), (System.currentTimeMillis() - start), updateResultJson);
		}catch(Exception e) {
			throw e;
		}finally {
			if(CollUtil.isNotEmpty(updateContHistoryList)){
				String columnNames = "busi_type,unique_key,sub_track_status,remark";
				StarRocksOperationResult starRocksResult = starRocksConnector.update("t_dws_cont_history", ReinsuJsonUtil.toJsonString(updateContHistoryList), columnNames);
				String updateResultJson = ReinsuJsonUtil.toJsonString(starRocksResult);
				log.info("保全(需要分出)的保单数据快照结束, batchNo:{}, updateRows:{}, costTime:{}, updateResultJson:{}", batchNo, updateContHistoryList.size(), (System.currentTimeMillis() - start), updateResultJson);
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	private List<CedeoutProgrammeDTO> insertHistoryConvertRePolicyLiability(String batchNo, String mysqlBaseName, Map<String, Object> cedeoutConfigMap)throws Exception {
		try {
			long start = System.currentTimeMillis();
			Map<String, CedeoutProgrammeDTO> programmeMap = (Map<String, CedeoutProgrammeDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案信息.getValue());
			List<CedeoutProgrammeLiabilityDTO> programmeLiabilitys = (List<CedeoutProgrammeLiabilityDTO>)cedeoutConfigMap.get(CedeoutStrEnums.再保方案_方案责任.getValue());
			for(CedeoutProgrammeDTO programme : programmeMap.values()) {
				programme.setProgrammeLiabilityDTOList(programmeLiabilitys.stream().filter(l -> l.getProgrammeCode().equals(programme.getProgrammeCode())).collect(Collectors.toList()));
				if(CollUtil.isEmpty(programme.getProgrammeLiabilityDTOList())) {
					log.info("再保回溯方案任务执行中(方案未匹配到责任信息), batchNo:{}, programmeCode:{}", batchNo, programme.getProgrammeCode());
					continue;
				}
				DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityEntity = new DwsReinsuPolicyLiabilityEntity();
				dwsReinsuPolicyLiabilityEntity.setBatchNo(batchNo);
				dwsReinsuPolicyLiabilityEntity.setMysqlBaseName(mysqlBaseName);
				dwsReinsuPolicyLiabilityEntity.setContMonth(BigDecimal.ZERO.intValue());
				dwsReinsuPolicyLiabilityEntity.setCedeoutType(programme.getCedeoutType());
				dwsReinsuPolicyLiabilityEntity.setProgrammeCode(programme.getProgrammeCode());
				dwsReinsuPolicyLiabilityEntity.setBackTrackData(DataTrackType.回溯数据.getCode());
				dwsReinsuPolicyLiabilityEntity.getParams().put("liabilitys", programme.getProgrammeLiabilityDTOList());
				dwsReinsuPolicyLiabilityEntity.getParams().put(RsConstant.paramsEndDate, programme.getEndBusiOccurDate());
				dwsReinsuPolicyLiabilityEntity.getParams().put(RsConstant.paramsStartDate, programme.getStartBusiOccurDate());
				int insertRows = dwsReinsuPolicyLiabilityService.insertBatchReinsuPolicyLiabilityFromHistory(dwsReinsuPolicyLiabilityEntity);
				log.info("再保回溯方案任务执行中(完成一个方案的数据转换), batchNo:{}, programmeCode:{}, insertRows:{}", batchNo, programme.getProgrammeCode(), insertRows);
			}
			log.info("再保回溯方案任务执行中(完成所有方案的数据转换), batchNo:{}, costTime:{}", batchNo, (System.currentTimeMillis() - start));
			return programmeMap.values().stream().filter(p -> CollUtil.isNotEmpty(p.getProgrammeLiabilityDTOList())).collect(Collectors.toList());
		}catch(Exception e) {
			log.error("再保回溯方案任务执行中(数据转换)出错, batchNo:{}, 原因:", batchNo, e);
			throw e;
		}
	}
}
