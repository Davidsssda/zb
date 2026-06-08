package com.reinsurance.domain;

import com.jd.lightning.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 导入导出数据配置对象 t_import_data_config
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ImportDataConfigEntity extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 表英文名 */
    private String tableEn;

    /** 表中文名 */
    private String tableName;

    /** 表对应实体名 */
    private String tableEntity;

    /** 是否主表 0否1是 */
    private Integer mainTable;

    /** 主表名称 */
    private String mainTableName;

    /** 状态（0=有效,1=无效） */
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

}
