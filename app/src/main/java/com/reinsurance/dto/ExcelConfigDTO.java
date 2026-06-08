package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

@Data
public class ExcelConfigDTO {

    /** 表名英文 */
    private String tableNameEN;

    /** 表名中文 */
    private String tableNameCN;

    /** 表头 */
    private List<List<String>> headList;

    /** 表头，key：中文，value：Excel注解相关配置 */
    private Map<String, ExcelHeadConfig> headMapCN;

    /** 表头配置 */
    @Data
    @AllArgsConstructor
    public static class ExcelHeadConfig {
        /** Excel注解 */
        private Excel excel;
        /** 表头中文 */
        private String headNameCN;
        /** 表头英文(实体字段名) */
        private String headNameEN;
        /** 表头英文(数据库字段名) */
        private String headColumnName;
        /** 实体字段 */
        private Field field;
    }

}
