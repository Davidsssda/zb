package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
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
@ApiModel("险种公式配置--实体")
@EqualsAndHashCode(callSuper=true)
public class LiabilityFormulaDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("版本号")
    private Long version;

    @ApiModelProperty("险种编码")
    @Excel(name = "险种编码")
    private String riskCode;

    @ApiModelProperty("险种名称")
    @Excel(name = "险种名称")
    private String riskName;

    @ApiModelProperty("责任编码")
    @Excel(name = "责任编码")
    private String liabilityCode;

    @ApiModelProperty("责任名称")
    @Excel(name = "责任名称")
    private String liabilityName;
    
    @ApiModelProperty("公式编码")
    @Excel(name = "公式编码")
    private String formulaCode;

    @ApiModelProperty("算法大类")
    @Excel(name = "算法大类", readConverterExp = "1=风险保额计算, 2=理赔摊回计算, 3=其他")
    private Integer formulaBigType;

    @ApiModelProperty("算法类型")
    @Excel(name = "算法类型", dictType = "formula_type")
    private String formulaType;

    @ApiModelProperty("公式名称")
    @Excel(name = "公式名称")
    private String formulaName;

    @ApiModelProperty("公式")
    @Excel(name = "公式")
    private String formulaText;

    @ApiModelProperty("起始年龄")
    @Excel(name = "起始年龄")
    private Integer minAge;

    @ApiModelProperty("截止年龄")
    @Excel(name = "截止年龄")
    private Integer maxAge;

    @ApiModelProperty("起始保单年度")
    @Excel(name = "起始保单年度")
    private Integer minPolicyYear;

    @ApiModelProperty("截止保单年度")
    @Excel(name = "截止保单年度")
    private Integer maxPolicyYear;

    @ApiModelProperty("是否缴费期满，字典：liability_formula_payout_period_full")
    @Excel(name = "是否缴费期满", readConverterExp = "0=否,1=是")
    private Integer payendExpire;

    @ApiModelProperty("保障计划")
    @Excel(name = "保障计划")
    private String supportPlan;

    @ApiModelProperty("状态，字典：liability_formula_status")
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;

}
