package com.reinsurance.dto;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 导入配置数据操作日志对象 t_import_data_log
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ImportDataLogDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    private Long id;

    @Excel(name = "批次号")
    private String batchNo;

    @Excel(name = "数据状态", dictType = "import_data_config_data_status")
    private Integer dataStatus;

    @Excel(name = "导入人姓名")
    private String importName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date effectiveDate;

    @Excel(name = "涉及表", width = 40)
    private String involveTableEn;

    @Excel(name = "涉及表名称", width = 40)
    private String involveTableCn;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

}
