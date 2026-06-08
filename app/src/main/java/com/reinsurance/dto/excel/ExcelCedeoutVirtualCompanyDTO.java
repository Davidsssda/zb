package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 再保虚拟合约公司关联信息
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutVirtualCompanyDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "虚拟合同ID")
    private Long virtualId;

    @Excel(name = "虚拟合同编码")
    private String virtualCode;

    @Excel(name = "再保公司ID")
    private Long companyId;

    @Excel(name = "再保公司编码")
    private String companyCode;

    @Excel(name = "分保比例")
    private BigDecimal cedeoutScale;

    @Excel(name = "状态", dictType = "re_virtual_status")
    private Integer status;

}
