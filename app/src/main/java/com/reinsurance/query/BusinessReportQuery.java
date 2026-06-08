package com.reinsurance.query;

import lombok.Data;

@Data
public class BusinessReportQuery {

    /** 报表类型 */
    private String reportType;

    /** 账单开始日期 */
    private String startDate;

    /** 账单结束日期 */
    private String endDate;

    /** 报表名称 */
    private String reportName;

}
