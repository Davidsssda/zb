package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保公司信息维护银行信息
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutCompanyBankDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "公司编码")
    private String companyCode;

    @Excel(name = "交易方名称")
    private String tradeName;

    @Excel(name = "账户编码")
    private String accountCode;

    @Excel(name = "交易方区域编码")
    private String tradeRegionCode;

    @Excel(name = "交易方银行编码")
    private String tradeBankCode;

    @Excel(name = "交易方开户银行名称")
    private String tradeBankName;

    @Excel(name = "联行号编码")
    private String interbankCode;

    @Excel(name = "状态", dictType = "cedeout_company_bank_status")
    private Integer status;

}
