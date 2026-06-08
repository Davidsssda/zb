package com.reinsurance.query;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseQuery;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 险种公式对象 t_liability_formula
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Data
@ApiModel("险种公式配置--查询参数")
@EqualsAndHashCode(callSuper=true)
public class LiabilityFormulaQuery extends BaseQuery
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    @ApiModelProperty("主键ID")
    private Long id;

    /** 批次号 */
    @ApiModelProperty("批次号")
    private String batchNo;

    /** 版本号 */
    @ApiModelProperty("版本号")
    private Long version;

    @ApiModelProperty("险种编码")
    private String riskCode;

    @ApiModelProperty("险种名称")
    private String riskName;

    @ApiModelProperty("责任编码")
    private String liabilityCode;

    @ApiModelProperty("责任名称")
    private String liabilityName;
    
    @ApiModelProperty("算法类型")
    private String formulaType;
    
    @ApiModelProperty("公式编码")
    private String formulaCode;

    @ApiModelProperty("公式名称")
    private String formulaName;

    @ApiModelProperty("起始年龄")
    private Integer minAge;

    @ApiModelProperty("截止年龄")
    private Integer maxAge;

    @ApiModelProperty("起始保单年度")
    private Integer minPolicyYear;

    @ApiModelProperty("截止保单年度")
    private Integer maxPolicyYear;

    @ApiModelProperty("是否缴费期满，字典：liability_formula_payout_period_full")
    private Integer payendExpire;

    @ApiModelProperty("保障计划")
    @Excel(name = "保障计划")
    private String supportPlan;

    @ApiModelProperty("状态，字典：liability_formula_status")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;
    
    /**以下字段只用于查询添加的属性*/
    private Integer policyYear;
    
    private Integer insuredBusiOccurredAge;

}
