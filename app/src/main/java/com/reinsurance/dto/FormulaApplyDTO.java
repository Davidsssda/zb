package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 计算公式申请对象 t_formula_apply
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class FormulaApplyDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 批次号 */
    @Excel(name = "批次号")
    private String batchNo;

    /** 版本号 */
    @Excel(name = "版本号")
    private Long version;

    /** 算法大类 */
    @Excel(name = "算法大类")
    private Integer formulaBigType;

    /** 算法类型 */
    @Excel(name = "算法类型")
    private String formulaType;

    @Excel(name = "分出模式", dictType = "re_cedeout_mode")
    private Integer cedeoutMode;

    @Excel(name = "交费方式", dictType = "re_pay_intv")
    private String payIntv;

    @Excel(name = "再保项目", dictType = "formula_reinsurance_project")
    private Integer reinsuranceProject;

    @Excel(name = "分保方式", dictType = "re_cedeout_way")
    private Integer cedeoutWay;

    @Excel(name = "业务类型", dictType = "risk_liability_business_type")
    private Integer busiType;

    @Excel(name = "公式名称")
    private String formulaName;

    @Excel(name = "公式编码")
    private String formulaCode;

    @ApiModelProperty("公式")
    private String formulaValue;

    @Excel(name = "公式描述")
    private String formulaDesc;

    @Excel(name = "公式")
    private String formulaText;

    @ApiModelProperty("公式富文本")
    private String formulaRichText;

    @Excel(name = "状态", dictType = "formula_status")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;

}
