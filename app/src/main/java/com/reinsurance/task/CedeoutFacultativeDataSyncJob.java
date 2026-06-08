package com.reinsurance.task;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.CedeoutFacultativeEntity;
import com.reinsurance.domain.DwsPolicyEntity;
import com.reinsurance.domain.LiabilityMappingEntity;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.mapper.CedeoutFacultativeMapper;
import com.reinsurance.mapper.LiabilityMappingMapper;
import com.reinsurance.query.CedeoutFacultativeQuery;
import com.reinsurance.query.LiabilityMappingQuery;
import com.reinsurance.service.IDwsPolicyService;
import com.reinsurance.service.IEntityService;
import com.reinsurance.utils.ReinsuJsonUtil;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 临分数据同步
 */
@Slf4j
@Component("cedeoutFacultativeDataSyncJob")
public class CedeoutFacultativeDataSyncJob {

    @Autowired
    private LiabilityMappingMapper liabilityMappingMapper;

    @Autowired
    private IDwsPolicyService dwsPolicyService;

    @Autowired
    private CedeoutFacultativeMapper cedeoutFacultativeMapper;

    @Autowired
    private IEntityService entityService;

    public void run() {
        try {
        	Date startDate = DateUtil.yesterday();
        	Date endDate = DateUtil.yesterday();
        	this.handler(startDate, endDate);
        } catch (Exception e) {
            log.error("同步临分数据，异常:", e);
        }
    }

    public void handler(Date startDate, Date endDate) {
        Map<String, Object> params = MapUtil.newHashMap();
        params.put(RsConstant.paramsStartDate, startDate);
        params.put(RsConstant.paramsEndDate, endDate);
        DwsPolicyEntity dwsPolicyEntity = new DwsPolicyEntity();
        dwsPolicyEntity.setCedeoutType(BasicDataEnums.CedeoutFacultative.STATUS_1.getCode());
        dwsPolicyEntity.setParams(params);
        //查询新单中临分数据
        List<DwsPolicyEntity> dwsPolicyEntities = dwsPolicyService.selectDwsPolicyList(dwsPolicyEntity);
        if (CollectionUtil.isEmpty(dwsPolicyEntities)) {
            log.warn("同步临分数据，新单中没有要同步的数据，跳过");
            return;
        }
        //查询再保责任映射
        LiabilityMappingQuery liabilityMappingQuery = new LiabilityMappingQuery();
        liabilityMappingQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        List<LiabilityMappingEntity> liabilityMappingEntities = liabilityMappingMapper.selectLiabilityMappingList(liabilityMappingQuery);
        if (CollectionUtil.isEmpty(liabilityMappingEntities)) {
            log.warn("同步临分数据，未查询到再保责任映射数据，跳过");
            return;
        }
        //映射，key：险种编码+给付责任编码，value：映射信息
        Map<String, LiabilityMappingEntity> mappingMap = liabilityMappingEntities.stream()
                .collect(Collectors.toMap(k -> k.getRiskCode() + "_" + k.getLisLiabilityCode(), Function.identity(), (v1, v2) -> v1));
        //批次号
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        String admin = "admin";
        Date nowDate = DateUtils.getNowDate();
        //合并数据
        Map<String, List<CedeoutFacultativeEntity>> insertMap = MapUtil.newHashMap();
        for (DwsPolicyEntity policyEntity : dwsPolicyEntities) {
            if (StrUtil.isBlank(policyEntity.getGetDutyCode()) || "0".equals(policyEntity.getGetDutyCode())) {
                log.warn("同步临分数据，数据中给付责任编码异常，跳过：{}", ReinsuJsonUtil.toJsonString(policyEntity));
                continue;
            }
            String mappingKey = policyEntity.getRiskCode() + "_" + policyEntity.getGetDutyCode();
            if (!mappingMap.containsKey(mappingKey)) {
                log.warn("同步临分数据，未找到再保责任映射，跳过：{}", ReinsuJsonUtil.toJsonString(policyEntity));
                continue;
            }
            //再保映射
            LiabilityMappingEntity liabilityMappingEntity = mappingMap.get(mappingKey);
            //保单唯一键，保单号+险种号+被保人客户号+再保责任编码
            String key = policyEntity.getContNo() + "_" + policyEntity.getPolNo() + "_" + policyEntity.getInsuredIdNo() + "_" + liabilityMappingEntity.getRsLiabilityCode();
            //合并数据
            List<CedeoutFacultativeEntity> insertList = insertMap.get(key);
            if (ObjectUtil.isNull(insertList)) {
                insertList = CollectionUtil.list(false);
                insertMap.put(key, insertList);
            }
            CedeoutFacultativeEntity cedeoutFacultative = new CedeoutFacultativeEntity();
            cedeoutFacultative.setBatchNo(batchNo);
            cedeoutFacultative.setVersion(0L);
            cedeoutFacultative.setInsuredNo(policyEntity.getInsuredNo());
            cedeoutFacultative.setInsuredName(policyEntity.getInsuredName());
            cedeoutFacultative.setContNo(policyEntity.getContNo());
            cedeoutFacultative.setRiskCode(policyEntity.getRiskCode());
            cedeoutFacultative.setCoreConclusion(policyEntity.getCoreConclusion());
            cedeoutFacultative.setEm(policyEntity.getReinsuAddScale());
            cedeoutFacultative.setCalcStatus(BasicDataEnums.CedeoutFacultativeCalcStatus.STATUS_1.getCode());
            cedeoutFacultative.setDataStatus(BasicDataEnums.CedeoutFacultativeDataStatus.STATUS_1.getCode());
            cedeoutFacultative.setStatus(CedeoutEnums.状态_有效.getValue());
            cedeoutFacultative.setCreateBy(admin);
            cedeoutFacultative.setGetDutyCode(policyEntity.getGetDutyCode());
            cedeoutFacultative.setCreateTime(nowDate);
            cedeoutFacultative.setUpdateBy(admin);
            cedeoutFacultative.setUpdateTime(nowDate);
            cedeoutFacultative.setContMakeDate(policyEntity.getContMakeDate());
            cedeoutFacultative.setLiabilityCode(liabilityMappingEntity.getRsLiabilityCode());   //再保责任编码
            insertList.add(cedeoutFacultative);
        }
        //查询历史临分数据，防止重复
        CedeoutFacultativeQuery cedeoutFacultativeQuery = new CedeoutFacultativeQuery();
        cedeoutFacultativeQuery.setParams(params);
        List<CedeoutFacultativeEntity> cedeoutFacultativeEntities = cedeoutFacultativeMapper.selectCedeoutFacultativeList(cedeoutFacultativeQuery);
        //重复性校验，转为Set
        Set<String> repeatSet = cedeoutFacultativeEntities.stream().map(k -> k.getContNo() + "_" + k.getInsuredNo() + "_" + k.getRiskCode() + "_" + k.getLiabilityCode()).collect(Collectors.toSet());
        //合并数据
        List<CedeoutFacultativeEntity> insertList = CollectionUtil.list(false);
        for (List<CedeoutFacultativeEntity> cfList : insertMap.values()) {
            //多条数据，除了给付责任编码不一样，其余都是一样的，所以取第一条即可
            CedeoutFacultativeEntity cf = cfList.get(0);
            //检查数据是否存在
            if (repeatSet.contains(cf.getContNo() + "_" + cf.getInsuredNo() + "_" + cf.getRiskCode() + "_" + cf.getLiabilityCode())) {
                log.warn("同步临分数据，发现重复数据：{}", ReinsuJsonUtil.toJsonString(cf));
                continue;
            }
            String getDutyCodes = cfList.stream().map(CedeoutFacultativeEntity::getGetDutyCode).filter(StrUtil::isNotBlank).collect(Collectors.joining(","));
            cf.setGetDutyCode(getDutyCodes);
            insertList.add(cf);
        }
        if (CollectionUtil.isNotEmpty(insertList)) {
            entityService.insertBatch(insertList);
        }
        log.info("同步临分数据，完毕");
    }

}
