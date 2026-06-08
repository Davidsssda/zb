package com.reinsurance.domain;

import java.math.BigDecimal;
import com.jd.lightning.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 准备金因子对象 t_reserves_factor
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ReservesFactorEntity extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    /** 险种编码 */
    private String riskCode;

    /** 因子类型 */
    private String factorType;

    /** 保障计划 */
    private String planCode;

    /** 风险类型(0=一般体,1=标准体,2=优选体,3=优选+体) */
    private String riskType;

    /** 是否优选体（0=次标体,1=标准体,2=优选体） */
    private Integer inusredMrtclst;

    /** 被保险人性别（0=男,1=女） */
    private Integer insuredSex;

    /** 被保险人年龄 */
    private Integer insuredAge;

    /** 保险期间 */
    private Integer insuYear;

    /** 保险期间单位（Y=年,A=岁） */
    private String insuYearFlag;

    /** 缴费频率（0=趸交,1=月交,12=年交） */
    private Integer payIntv;

    /** 缴费期间 */
    private Integer payendYear;

    /** 缴费期间单位（Y=年,A=岁） */
    private String payendYearFlag;

    /** 保单年度 */
    private Integer policyYear;

    /** 年交保费 */
    private BigDecimal premium;

    /** 保险金额 */
    private BigDecimal amount;

    /** 期初准备金 */
    private BigDecimal initReserve;

    /** 状态（0=有效,1=无效） */
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

}
