package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报表模板明细DTO类
 *
 * @author admin
 * @date 2024-06-04
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ReportTemplateDetailDTO extends BaseDTO {
	
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 报表编码 */
    @Excel(name = "报表编码")
    private String reportCode;

    /** 报表名称 */
    @Excel(name = "报表名称")
    private String reportName;

    /** 字段名称 */
    @Excel(name = "字段名称")
    private String fieldName;

    /** 显示名称 */
    @Excel(name = "显示名称")
    private String headerName;

    /** 显示顺序 */
    @Excel(name = "显示顺序")
    private Long showOrder;
    
    /**统计逻辑（0=普通,1=分组,2=聚合）*/
    @Excel(name = "统计逻辑", readConverterExp = "0=普通,1=分组,2=聚合")
    private Integer statLogic;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    @Excel(name = "是否删除", readConverterExp = "0=未删除,1=已删除")
    private Integer isDel;

}
