package com.reinsurance.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 * 导入导出数据配置对象 t_import_data_config
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Data
@ApiModel("配置信息导入导出--查询参数")
public class ImportDataConfigQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("表英文名")
    private String tableEn;

    @ApiModelProperty("表中文名")
    private String tableName;

    /** 是否删除 */
    private Integer isDel;

}
