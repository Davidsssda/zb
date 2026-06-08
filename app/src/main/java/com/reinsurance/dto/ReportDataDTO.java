package com.reinsurance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=true)
public class ReportDataDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 报表编码 */
    private String reportCode;

    /** 上级报表编码 */
    private String parentReportCode;

    /** 报表类型 */
    @Excel(name = "报表类型", dictType = "report_type")
    private String reportType;

    /** 报表名称 */
    @Excel(name = "报表名称")
    private String reportName;

    /** 账单开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "账单开始时间", dateFormat = "yyyy-MM-dd")
    private Date startDate;

    /** 账单截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "账单截止时间", dateFormat = "yyyy-MM-dd")
    private Date endDate;

    /** 推送状态，0=未推送,1=已推送 */
    private Integer pushStatus;

    /** 推送时间 */
    private Date pushDate;

    /** 报表文件地址 */
    private String reportDataPath;

    /** 险种编码 */
    private String riskCode;

    /** 险种编码名称 */
    private String riskName;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", dictType = "business_report_status")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

    private List<ReportDataDTO> children;

}
