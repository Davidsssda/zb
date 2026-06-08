package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 费率维护
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutRateInfoDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "费率表编码")
    private String rateCode;

    @Excel(name = "费率表名称")
    private String rateName;

    @Excel(name = "费率表类型", dictType = "rate_type")
    private Integer rateType;

    @Excel(name = "导入状态", dictType = "cri_import_status")
    private Integer importStatus;

    @Excel(name = "状态", dictType = "rate_status")
    private Integer status;

}
