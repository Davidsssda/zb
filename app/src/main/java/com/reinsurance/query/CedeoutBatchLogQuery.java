package com.reinsurance.query;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import com.jd.lightning.common.core.domain.BaseQuery;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保分出日志对象 t_cedeout_batch_log
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class CedeoutBatchLogQuery extends BaseQuery
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 执行方式（0=自动,1=手动） */
    private Integer calcType;

    /** 执行参数;手动执行时存储页面条件 */
    private String inputParams;

    /** 成功数 */
    private Integer passCount;

    /** 失败数 */
    private Integer failCount;

    /** 执行人 */
    private String executor;

    /** 执行状态（0=未开始,1=执行中,2=执行完成） */
    private Integer progress;

    /** 执行日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date executeDate;

    /** 状态（0=有效,1=无效） */
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;
    /**
     * 开始时间
     */
    private Date calcStartTime;

    /**
     * 结束时间
     */
    private Date calcEndTime;

    /**
     * 计算类型 1正常计算 2补提计算
     */
    private Integer dataCalcType;

    /**
     * 产品选择
     */
    private String riskCode;

    /**
     * 被保人号
     */
    private String insuredNo;

    /**
     * 回溯数据 （0:正常跑批数据，1：回溯产生的数据）
     */
    private Integer isBackTrack;
}
