package com.reinsurance.dto;

import java.math.BigDecimal;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 准备金因子申请对象 t_reserves_factor_apply
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ReservesFactorApplyDTO extends BaseDTO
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

    /** 险种编码 */
    @Excel(name = "险种编码")
    private String riskCode;

    @Excel(name = "因子类型", dictType = "reserves_factor_type")
    private String factorType;

    @Excel(name = "保障计划")
    private String planCode;

    @Excel(name = "风险类型")
    private String riskType;

    /** 是否优选体（0=次标体,1=标准体,2=优选体） */
    @Excel(name = "是否优选体", readConverterExp = "0=次标体,1=标准体,2=优选体")
    private Integer inusredMrtclst;

    /** 被保险人性别（0=男,1=女） */
    @Excel(name = "被保险人性别", readConverterExp = "0=男,1=女")
    private Integer insuredSex;

    /** 被保险人年龄 */
    @Excel(name = "被保险人年龄")
    private Long insuredAge;

    /** 保险期间 */
    @Excel(name = "保险期间")
    private Long insuYear;

    /** 保险期间单位（Y=年,A=岁） */
    @Excel(name = "保险期间单位", readConverterExp = "Y=年,A=岁")
    private String insuYearFlag;

    /** 缴费频率（0=趸交,1=月交,12=年交） */
    @Excel(name = "缴费频率", readConverterExp = "0=趸交,1=月交,12=年交")
    private Integer payIntv;

    /** 缴费期间 */
    @Excel(name = "缴费期间")
    private Long payendYear;

    /** 缴费期间单位（Y=年,A=岁） */
    @Excel(name = "缴费期间单位", readConverterExp = "Y=年,A=岁")
    private String payendYearFlag;

    /** 保单年度 */
    @Excel(name = "保单年度")
    private Long policyYear;

    /** 年交保费 */
    @Excel(name = "年交保费")
    private BigDecimal premium;

    /** 保险金额 */
    @Excel(name = "保险金额")
    private BigDecimal amount;

    /** 期初准备金 */
    @Excel(name = "期初准备金")
    private BigDecimal initReserve;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    @Excel(name = "是否删除", readConverterExp = "0=未删除,1=已删除")
    private Integer isDel;

}
