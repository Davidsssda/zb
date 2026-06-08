package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 准备金因子
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelReservesFactorDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "险种编码")
    private String riskCode;

    @Excel(name = "因子类型", dictType = "reserves_factor_type")
    private String factorType;

    @Excel(name = "保障计划")
    private String planCode;

    @Excel(name = "风险类型")
    private String riskType;

    @Excel(name = "优选体标识")
    private Integer inusredMrtclst;

    @Excel(name = "性别", dictType = "sys_user_sex")
    private Integer insuredSex;

    @Excel(name = "投保年龄")
    private Integer insuredAge;

    @Excel(name = "保险期间")
    private Integer insuYear;

    @Excel(name = "保险期间单位", dictType = "insu_payend_year_flag")
    private String insuYearFlag;

    @Excel(name = "交费频率")
    private Integer payIntv;

    @Excel(name = "交费期间")
    private Integer payendYear;

    @Excel(name = "交费期间单位", dictType = "insu_payend_year_flag")
    private String payendYearFlag;

    @Excel(name = "保单年度")
    private Integer policyYear;

    @Excel(name = "年交保费(元)")
    private BigDecimal premium;

    @Excel(name = "保险金额(元)")
    private BigDecimal amount;

    @Excel(name = "期初准备金(元)")
    private BigDecimal initReserve;

    @Excel(name = "状态", dictType = "reserves_factor_status")
    private Integer status;

}
