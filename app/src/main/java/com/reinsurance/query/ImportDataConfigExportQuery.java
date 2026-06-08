package com.reinsurance.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * 导入导出数据配置对象 t_import_data_config
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Data
@ApiModel("配置信息导入导出--导出参数")
public class ImportDataConfigExportQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键ID，可为空，查询不传，导出传")
    private List<Long> ids;

    @ApiModelProperty("操作用户，查询不传，导出传")
    @NotBlank(message = "操作用户不能为空，请选择")
    private String username;

    @ApiModelProperty("开始时间，查询不传，导出传")
    @NotBlank(message = "数据起止时间-开始时间不能为空，请选择")
    private String beginTime;

    @ApiModelProperty("结束时间，查询不传，导出传")
    @NotBlank(message = "数据起止时间-结束时间不能为空，请选择")
    private String endTime;

    /** 表名 */
    private String tableName;

    /** 是否删除 */
    private Integer isDel;

}
