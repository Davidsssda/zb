package com.reinsurance.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.jd.lightning.common.annotation.Excel;
import com.reinsurance.constant.converter.PayUnitConverter;
import com.reinsurance.constant.converter.SexConverter;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 准备金因子导入模板
 */
@Data
public class ReservesFactorImportDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "风险类型")
    @ExcelProperty(value = "风险类型")
    private String riskType;

    @Excel(name = "保障计划")
    @ExcelProperty(value = "保障计划")
    private String planCode;

    @Excel(name = "性别")
    @ExcelProperty(value = "性别", converter = SexConverter.class)
    private Integer insuredSex;

    @Excel(name = "投保年龄")
    @ExcelProperty("投保年龄")
    private Integer insuredAge;

    @Excel(name = "保险期间")
    @ExcelProperty("保险期间")
    private Integer insuYear;

    @Excel(name = "保险期间单位")
    @ExcelProperty(value = "保险期间单位", converter = PayUnitConverter.class)
    private String insuYearFlag;

    @Excel(name = "交费期间")
    @ExcelProperty("交费期间")
    private Integer payendYear;

    @Excel(name = "交费期间单位")
    @ExcelProperty(value = "交费期间单位", converter = PayUnitConverter.class)
    private String payendYearFlag;

    @Excel(name = "年缴保费(元)")
    @ExcelProperty("年缴保费(元)")
    private BigDecimal premium;

    @Excel(name = "保险金额(元)")
    @ExcelProperty("保险金额(元)")
    private BigDecimal amount;

    @Excel(name = "保单年度")
    @ExcelProperty("保单年度")
    private Integer policyYear;

    @Excel(name = "期初准备金(元)")
    @ExcelProperty("期初准备金(元)")
    private BigDecimal initReserve;

}
