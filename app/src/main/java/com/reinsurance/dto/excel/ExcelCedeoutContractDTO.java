package com.reinsurance.dto.excel;

import cn.hutool.core.date.DatePattern;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;

/**
 * 原始合约信息维护
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutContractDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "再保公司编码")
    private String companyCode;

    @Excel(name = "合同编码")
    private String contractCode;

    @Excel(name = "合同号")
    private String contractNo;

    @Excel(name = "合同名称")
    private String contractName;

    @Excel(name = "合同简称")
    private String contractAbbr;

    @Excel(name = "签订日期", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date signDate;

    @Excel(name = "生效日期", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date effectiveDate;

    @Excel(name = "失效日期", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date expiredDate;

    @Excel(name = "合同类型", dictType = "re_contract_type")
    private Integer contractType;

    @Excel(name = "主合同id")
    private Long mainContractId;

    @Excel(name = "主合同编码")
    private String mainContractCode;

    @Excel(name = "电子版合同地址")
    private String filePath;

    @Excel(name = "状态", dictType = "cedeout_contract_status")
    private Integer status;

}
