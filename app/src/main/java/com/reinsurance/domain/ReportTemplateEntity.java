package com.reinsurance.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

import com.jd.lightning.common.core.domain.BaseEntity;

/**
 * 报表模板对象 t_report_template
 *
 * @author admin
 * @date 2024-06-04
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ReportTemplateEntity extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 报表编码 */
    private String reportCode;

    /** 报表类型 */
    private String reportType;

    /** 报表名称 */
    private String reportName;

    /** 报表数据类型(1分出、2保全、3理赔) */
    private Integer reportDataType;

    /** 统计方式（0=聚合,1=明细） */
    private Integer statMethod;

    /** 状态（0=有效,1=无效） */
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;


}
