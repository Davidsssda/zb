package com.reinsurance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.reinsurance.domain.ReservesFactorEntity;
import com.reinsurance.dto.ReservesFactorImportDTO;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.service.IEntityService;
import java.util.Date;
import java.util.List;

/**
 * 准备金因子导入处理
 */
public class ReservesFactorImportImpl implements ReadListener<ReservesFactorImportDTO> {

    private static final int BATCH_COUNT = 2000;
    /** 待插入的数据 */
    private List<ReservesFactorEntity> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);

    private IEntityService entityService;
    private String riskCode;
    private String factorType;
    private Date nowDate;
    private String username;

    public ReservesFactorImportImpl(String riskCode, String factorType, Date nowDate, String username, IEntityService entityService) {
        this.riskCode = riskCode;
        this.factorType = factorType;
        this.nowDate = nowDate;
        this.username = username;
        this.entityService = entityService;
    }

    /**
     * 这个每一条数据解析都会来调用
     * @param factorImportDTO    one row value. It is same as {@link AnalysisContext#readRowHolder()}
     * @param context analysis context
     */
    @Override
    public void invoke(ReservesFactorImportDTO factorImportDTO, AnalysisContext context) {
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        ReservesFactorEntity reservesFactor = BeanUtil.copyProperties(factorImportDTO, ReservesFactorEntity.class);
        reservesFactor.setBatchNo(batchNo);
        reservesFactor.setVersion(0L);
        reservesFactor.setRiskCode(riskCode);
        reservesFactor.setFactorType(factorType);
        reservesFactor.setStatus(BasicDataEnums.Status.STATUS_0.getCode());
        reservesFactor.setCreateBy(username);
        reservesFactor.setCreateTime(nowDate);
        reservesFactor.setUpdateBy(username);
        reservesFactor.setUpdateTime(nowDate);
        cachedDataList.add(reservesFactor);
        if (cachedDataList.size() >= BATCH_COUNT) {
            entityService.insertBatch(cachedDataList);
            cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
        }
    }

    /**
     * 所有数据解析完成了 都会来调用
     * @param context
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (cachedDataList.size() > 0) {
            entityService.insertBatch(cachedDataList);
        }
    }

}
