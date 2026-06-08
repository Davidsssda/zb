package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 险种公式轨迹对象 t_liability_formula_track
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class LiabilityFormulaTrackDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 轨迹Id */
    private Long trackId;

    /** 业务表Id */
    private Long id;

    /** 批次号 */
    @Excel(name = "批次号")
    private String batchNo;

    /** 版本号 */
    @Excel(name = "版本号")
    private Long version;

    /** 险种编码 */
    @Excel(name = "险种编码")
    private String riskCode;

    /** 险种名称 */
    @Excel(name = "险种名称")
    private String riskName;

    /** 责任编码 */
    @Excel(name = "责任编码")
    private String liabilityCode;

    /** 责任名称 */
    @Excel(name = "责任名称")
    private String liabilityName;
    
    @Excel(name = "算法类型", dictType = "formula_type")
    private String formulaType;

    /** 公式编码 */
    @Excel(name = "公式编码")
    private String formulaCode;

    /** 公式名称 */
    @Excel(name = "公式名称")
    private String formulaName;

    /** 起始年龄 */
    @Excel(name = "起始年龄")
    private Long minAge;

    /** 截止年龄 */
    @Excel(name = "截止年龄")
    private Long maxAge;

    /** 起始保单年度 */
    @Excel(name = "起始保单年度")
    private Long minPolicyYear;

    /** 截止保单年度 */
    @Excel(name = "截止保单年度")
    private Long maxPolicyYear;

    /** 是否缴费期满（0否,1=是） */
    @Excel(name = "是否缴费期满", readConverterExp = "0=否,1=是")
    private Integer payendExpire;

    /** 保障计划 */
    @Excel(name = "保障计划")
    private String supportPlan;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    @Excel(name = "是否删除", readConverterExp = "0=未删除,1=已删除")
    private Integer isDel;

}
