package com.reinsurance.query;

import com.jd.lightning.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=true)
public class ReportDataQuery extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 报表编码 */
    private String reportCode;

    /** 上级报表编码 */
    private String parentReportCode;

    /** 报表名称 */
    private String reportName;

    /** 报表类型 */
    private String reportType;

    /** 报表类型 - 查询全部时使用 */
    private List<String> reportTypes;

    /** 账单开始时间 */
    private Date startDate;

    /** 账单截止时间 */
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
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

}
