package com.reinsurance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
public class InsertBatchParamDTO {

    /** 表名 */
    private String tableName;

    /** 列名 */
    private List<String> columnNames;

    /** 值  */
    private List<List<Object>> columnValues;

    @Data
    @AllArgsConstructor
    public static class FieldParams {
        /** 数据库字段名 */
        private String columnName;
        /** 实体类字段名 */
        private String FieldName;
    }

}
