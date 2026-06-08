package com.reinsurance.dto;

import java.util.List;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报表模板DTO类
 *
 * @author admin
 * @date 2024-06-04
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ReportTemplateDTO extends BaseDTO {
	
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

     /** 报表编码 */
    @Excel(name = "报表编码")
    private String reportCode;

    /** 报表类型 */
    @Excel(name = "报表类型")
    private String reportType;

    /** 报表名称 */
    @Excel(name = "报表名称")
    private String reportName;

    /** 报表数据类型(1分出、2保全、3理赔) */
    @Excel(name = "报表数据类型(1分出、2保全、3理赔)")
    private Integer reportDataType;

    /** 统计方式（0=聚合,1=明细） */
    @Excel(name = "统计方式", readConverterExp = "0=聚合,1=明细")
    private Integer statMethod;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    @Excel(name = "是否删除", readConverterExp = "0=未删除,1=已删除")
    private Integer isDel;
    
    /**模板选中列的集合*/
    private List<ReportTemplateDetailDTO> checkedColumnList;


}
