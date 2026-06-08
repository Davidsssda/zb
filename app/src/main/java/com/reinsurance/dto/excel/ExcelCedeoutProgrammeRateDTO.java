package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 再保方案维护费率信息
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutProgrammeRateDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "再保公司编码")
    private String companyCode;

    @Excel(name = "再保公司名称")
    private String companyName;

    @Excel(name = "虚拟合同编码")
    private String virtualCode;

    @Excel(name = "方案ID")
    private Long programmeId;

    @Excel(name = "方案编码")
    private String programmeCode;

    @Excel(name = "分出保额下限")
    private BigDecimal minCedeoutAmount;

    @Excel(name = "分出保额上限")
    private BigDecimal maxCedeoutAmount;

    @Excel(name = "分出费率编码")
    private String cedeoutRateCode;

    @Excel(name = "佣金费率编码")
    private String commissionRateCode;

    @Excel(name = "折扣费率编码")
    private String disRateCode;

    @Excel(name = "状态", dictType = "re_programme_status")
    private Integer status;

}
