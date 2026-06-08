package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 累计风险保额维护
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutLiabilityDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "累计风险编码")
    private String addupRiskCode;

    @Excel(name = "累计风险名称")
    private String addupRiskName;

    @Excel(name = "状态", dictType = "cedeout_liability_status")
    private Integer status;

}
