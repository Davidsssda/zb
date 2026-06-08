package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 费率数据对象
 * @author wuzichang
 * @date 2024-03-20
 */
@Data
public class CedeoutRateDataImportDTO {

    @Excel(name = "被保人实际年龄")
    private Long insuredAge;

    @Excel(name = "被保人性别 1:男,2:女")
    private Integer insuredSex;

    @Excel(name = "保单年度")
    private Long policyYear;

    @Excel(name = "费率值")
    private BigDecimal rateValue;

    @Excel(name = "费率单位")
    private BigDecimal rateUnit;

    @Excel(name = "销售方式")
    private String sellType;

    @Excel(name = "承保类型 0:一般体,1:标准体,2:优选体,3:优选+体")
    private Integer riskType;

    @Excel(name = "投保年龄")
    private Integer insuredAppAge;

    @Excel(name = "被保险人职业类别")
    private Integer insuredOccType;

    @Excel(name = "被保险人数量")
    private Integer insuredPeoples;

    @Excel(name = "预留字段1")
    private Long extends1;

    @Excel(name = "预留字段2")
    private String extends2;

    @Excel(name = "预留字段3")
    private BigDecimal extends3;
}
