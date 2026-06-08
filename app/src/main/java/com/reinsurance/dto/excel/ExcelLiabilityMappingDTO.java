package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保责任映射
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelLiabilityMappingDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "险种编码")
    private String riskCode;

    @Excel(name = "核心责任编码")
    private String lisLiabilityCode;

    @Excel(name = "核心责任名称")
    private String lisLiabilityName;

    @Excel(name = "再保责任编码")
    private String rsLiabilityCode;

    @Excel(name = "再保责任名称")
    private String rsLiabilityName;

    @Excel(name = "理赔责任编码")
    private String clLiabilityCode;

    @Excel(name = "理赔责任名称")
    private String clLiabilityName;

    @Excel(name = "监管责任编码")
    private String supLiabilityCode;

    @Excel(name = "监管责任名称")
    private String supLiabilityName;

    @Excel(name = "状态", dictType = "rlm_status")
    private Integer status;

}
