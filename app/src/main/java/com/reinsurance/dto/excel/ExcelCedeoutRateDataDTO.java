package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 费率维护详细信息
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutRateDataDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "费率表编码")
    private String rateCode;

    @Excel(name = "费率表类型", dictType = "rate_type")
    private Integer rateType;

    @Excel(name = "被保人实际年龄")
    private Long insuredAge;

    @Excel(name = "被保人性别", dictType = "sys_user_sex")
    private Integer insuredSex;

    @Excel(name = "保单年度")
    private Long policyYear;

    @Excel(name = "费率值")
    private BigDecimal rateValue;

    @Excel(name = "预留字段1")
    private Long extends1;

    @Excel(name = "预留字段2")
    private String extends2;

    @Excel(name = "预留字段3")
    private BigDecimal extends3;

    @Excel(name = "预留字段4")
    private String extends4;

    @Excel(name = "预留字段5")
    private String extends5;

}
