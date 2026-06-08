package com.reinsurance.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.reinsurance.mapper.DwsReinsuPolicyLiabilityMapper;
import com.jd.finance.common.dto.StarRocksOperationResult;
import com.jd.finance.common.util.StarRocksConnector;
import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.domain.DwsReinsuPolicyLiabilityEntity;
import com.reinsurance.enums.BasicDataEnums.HandleStatus;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.service.IDwsReinsuPolicyLiabilityService;
import com.reinsurance.utils.ReinsuJsonUtil;

import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 再保方案保单责任对象Service业务层处理
 *
 * @author admin
 * @date 2024-08-26
 */
@Slf4j
@Service
@DataSource(DataSourceType.SLAVE)
public class DwsReinsuPolicyLiabilityServiceImpl implements IDwsReinsuPolicyLiabilityService {
	
	@Autowired
    private StarRocksConnector starRocksConnector;
	
    @Autowired
    private DwsReinsuPolicyLiabilityMapper dwsReinsuPolicyLiabilityMapper;

    @Override
    public List<DwsReinsuPolicyLiabilityEntity> selectWaitReinsuPolicyLiabilityList(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityQuery) {
        return dwsReinsuPolicyLiabilityMapper.selectWaitReinsuPolicyLiabilityList(dwsReinsuPolicyLiabilityQuery);
    }

    @Override
	public DwsReinsuPolicyLiabilityEntity selectOneReinsuPolicyLiability(String polNo, int busiType, int contYear, int contMonth) {
    	DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityQuery = new DwsReinsuPolicyLiabilityEntity();
    	dwsReinsuPolicyLiabilityQuery.setPolNo(polNo);
    	dwsReinsuPolicyLiabilityQuery.setBusiType(busiType);
    	dwsReinsuPolicyLiabilityQuery.setContYear(contYear);
    	dwsReinsuPolicyLiabilityQuery.setContMonth(contMonth);
    	dwsReinsuPolicyLiabilityQuery.setIsDel(CedeoutEnums.未删除.getValue());
    	return dwsReinsuPolicyLiabilityMapper.selectOneReinsuPolicyLiability(dwsReinsuPolicyLiabilityQuery);
	}

	@Override
    public int insertBatchDwsReinsuPolicyLiabilityNew(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityEntity) {
    	return dwsReinsuPolicyLiabilityMapper.insertBatchDwsReinsuPolicyLiabilityNew(dwsReinsuPolicyLiabilityEntity);
    }

    @Override
	public int insertBatchDwsReinsuPolicyLiabilityRenewal(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityEntity) {
    	return dwsReinsuPolicyLiabilityMapper.insertBatchDwsReinsuPolicyLiabilityRenewal(dwsReinsuPolicyLiabilityEntity);
	}

	@Override
	public int insertBatchReinsuPolicyLiabilityFromHistory(DwsReinsuPolicyLiabilityEntity dwsReinsuPolicyLiabilityEntity) {
		return dwsReinsuPolicyLiabilityMapper.insertBatchReinsuPolicyLiabilityFromHistory(dwsReinsuPolicyLiabilityEntity);
	}

	@Override
	public boolean updateBatchhDwsReinsuPolicyLiability(Integer handleStatus, String handleErrorMsg, List<DwsReinsuPolicyLiabilityEntity> dwsReinsuPolicyLiabilityList) {
		try {
			dwsReinsuPolicyLiabilityList.forEach(dwsReinsuPolicyLiability -> {
				dwsReinsuPolicyLiability.setHandleStatus(handleStatus);
		        dwsReinsuPolicyLiability.setHandleDate(DateUtils.getNowDate());
		        if(HandleStatus.处理失败.getCode() == handleStatus) {
		        	dwsReinsuPolicyLiability.setHandleErrorMsg(handleErrorMsg);
		        	dwsReinsuPolicyLiability.setHandleErrorNum(dwsReinsuPolicyLiability.getHandleErrorNum() + 1);
		        }
			});
			String columnNames = "id,handle_status,handle_date,handle_error_num,handle_error_msg,update_by,update_time";
			StarRocksOperationResult starRocksResult = starRocksConnector.update("t_dws_reinsu_policy_liability", ReinsuJsonUtil.toSnakeCaseJsonString(dwsReinsuPolicyLiabilityList), columnNames);
			log.info("批量更新再保方案保单责任对象数据处理状态完成, starRocksResult:{}", ReinsuJsonUtil.toJsonString(starRocksResult));
			return ("success").equalsIgnoreCase(starRocksResult.getStatus()) ? true : false;
		} catch (Exception e) {
			log.error("批量更新再保方案保单责任对象数据处理状态出错, 错误原因", e);
			return false;
		}
	}

	@Override
	public boolean updateBatchhDwsReinsuPolicyLiability(List<Map<String, Object>> updatePolicyLiabilityList) {
		try {
			if(CollUtil.isNotEmpty(updatePolicyLiabilityList)){
				String columnNames = "id,handle_status,handle_date,handle_error_num,handle_error_msg";
				StarRocksOperationResult starRocksResult = starRocksConnector.update("t_dws_reinsu_policy_liability", ReinsuJsonUtil.toJsonString(updatePolicyLiabilityList), columnNames);
				log.info("批量更新再保方案保单责任对象数据处理状态完成, starRocksResult:{}", ReinsuJsonUtil.toJsonString(starRocksResult));
				return ("success").equalsIgnoreCase(starRocksResult.getStatus()) ? true : false;
			}
			return true;
		}catch(Exception e) {
			log.error("批量更新再保方案保单责任对象数据处理状态出错, 错误原因", e);
			return false;
		}
	}
	
}
