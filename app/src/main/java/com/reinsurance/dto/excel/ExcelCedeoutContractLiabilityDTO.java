package com.reinsurance.dto.excel;

import cn.hutool.core.date.DatePattern;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import com.reinsurance.utils.CustomExcelUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 原始合约信息维护险种责任关联
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutContractLiabilityDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "合同ID", args = {CustomExcelUtil.REPEAT})
    private Long contractId;

    @Excel(name = "合同编码", args = {CustomExcelUtil.REPEAT})
    private String contractCode;

    @Excel(name = "险种编码", args = {CustomExcelUtil.REPEAT})
    private String riskCode;

    @Excel(name = "责任编码", args = {CustomExcelUtil.REPEAT})
    private String liabilityCode;

    @Excel(name = "匹配开始日期", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date startDate;

    @Excel(name = "匹配结束日期", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date endDate;

    /** 分保方式 */
    @Excel(name = "分保方式", dictType = "re_cedeout_way")
    private Integer cedeoutWay;

    @Excel(name = "接受份额")
    private BigDecimal selfAmount;

    @Excel(name = "自留比例")
    private BigDecimal selfRatio;

    @Excel(name = "分出比例")
    private BigDecimal cedeoutRatio;

    /** 自留额线 */
    @Excel(name = "自留额线")
    private String retentionLine;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", dictType = "cedeout_contract_liability_status")
    private Integer status;

}
