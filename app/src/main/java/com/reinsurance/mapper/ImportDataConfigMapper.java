package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.ImportDataConfigEntity;
import com.reinsurance.query.ImportDataConfigQuery;
import org.apache.ibatis.annotations.Param;

/**
 * 导入导出数据配置Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
public interface ImportDataConfigMapper 
{
    /**
     * 查询导入导出数据配置
     * 
     * @param id 导入导出数据配置主键
     * @return 导入导出数据配置
     */
    public ImportDataConfigEntity selectImportDataConfigById(Long id);

    /**
     * 查询导入导出数据配置
     *
     * @param ids 参数
     * @return 导入导出数据配置
     */
    public List<ImportDataConfigEntity> selectImportDataConfigByIds(@Param("ids") List<Long> ids);

    /**
     * 查询导入导出数据配置列表
     * 
     * @param importDataConfigQuery 导入导出数据配置
     * @return 导入导出数据配置集合
     */
    public List<ImportDataConfigEntity> selectImportDataConfigList(ImportDataConfigQuery importDataConfigQuery);

    /**
     * 新增导入导出数据配置
     * 
     * @param importDataConfig 导入导出数据配置
     * @return 结果
     */
    public int insertImportDataConfig(ImportDataConfigEntity importDataConfig);

    /**
     * 修改导入导出数据配置
     * 
     * @param importDataConfig 导入导出数据配置
     * @return 结果
     */
    public int updateImportDataConfig(ImportDataConfigEntity importDataConfig);

    /**
     * 删除导入导出数据配置
     * 
     * @param id 导入导出数据配置主键
     * @return 结果
     */
    public int deleteImportDataConfigById(Long id);

    /**
     * 批量删除导入导出数据配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteImportDataConfigByIds(Long[] ids);

    /**
     * 查询导入导出数据配置
     *
     * @param tableName 表的中文名称
     * @return 导入导出数据配置集合
     */
    public ImportDataConfigEntity selectImportDataConfigByTableName(@Param("tableName") String tableName);

    /**
     * 根据表名查询
     * @param tableEnList 主表名集合
     * @return 数据配置
     */
    List<ImportDataConfigEntity> selectImportDataConfigByMainTableNames(@Param("tableEnList") List<String> tableEnList);

}
