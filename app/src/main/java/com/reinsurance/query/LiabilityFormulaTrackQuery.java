package com.reinsurance.query;

import com.jd.lightning.common.core.domain.BaseQuery;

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
public class LiabilityFormulaTrackQuery extends BaseQuery
{
    private static final long serialVersionUID = 1L;

    /** 轨迹Id */
    private Long trackId;

    /** 业务表Id */
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    /** 险种编码 */
    private String riskCode;

    /** 险种名称 */
    private String riskName;

    /** 责任编码 */
    private String liabilityCode;

    /** 责任名称 */
    private String liabilityName;
    
    /**算法类型*/
    private String formulaType;

    /** 公式编码 */
    private String formulaCode;

    /** 公式名称 */
    private String formulaName;

    /** 起始年龄 */
    private Integer minAge;

    /** 截止年龄 */
    private Integer maxAge;

    /** 起始保单年度 */
    private Integer minPolicyYear;

    /** 截止保单年度 */
    private Integer maxPolicyYear;

    /** 是否缴费期满（0否,1=是） */
    private Integer payendExpire;

    /** 保障计划 */
    private String supportPlan;

    /** 状态（0=有效,1=无效） */
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

}
