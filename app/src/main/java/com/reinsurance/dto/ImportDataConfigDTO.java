package com.reinsurance.dto;

import com.jd.lightning.common.core.domain.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 导入导出数据配置对象 t_import_data_config
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Data
@ApiModel("配置信息导入导出--实体")
@EqualsAndHashCode(callSuper=true)
public class ImportDataConfigDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("表英文名")
    private String tableEn;

    @ApiModelProperty("表名称")
    private String tableName;

    @ApiModelProperty("实体名称")
    private String tableEntity;

    @ApiModelProperty("状态，字典：import_data_config_status")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;

}
