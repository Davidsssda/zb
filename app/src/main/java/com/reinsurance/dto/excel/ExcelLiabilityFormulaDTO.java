package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 算法关联
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelLiabilityFormulaDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "险种编码")
    private String riskCode;

    @Excel(name = "险种名称")
    private String riskName;

    @Excel(name = "责任编码")
    private String liabilityCode;

    @Excel(name = "责任名称")
    private String liabilityName;

    @Excel(name = "公式编码")
    private String formulaCode;

    @Excel(name = "公式名称")
    private String formulaName;

    @Excel(name = "起始年龄")
    private Integer minAge;

    @Excel(name = "截止年龄")
    private Integer maxAge;

    @Excel(name = "起始保单年度")
    private Integer minPolicyYear;

    @Excel(name = "截止保单年度")
    private Integer maxPolicyYear;

    @Excel(name = "是否缴费期满", dictType = "liability_formula_payout_period_full")
    private Integer payendExpire;

    @Excel(name = "状态", dictType = "liability_formula_status")
    private Integer status;

}
