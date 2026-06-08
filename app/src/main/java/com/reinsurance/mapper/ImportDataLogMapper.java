package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.ImportDataLogEntity;
import com.reinsurance.query.ImportDataLogQuery;

/**
 * 导入配置数据操作日志Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
public interface ImportDataLogMapper 
{
    /**
     * 查询导入配置数据操作日志
     * 
     * @param id 导入配置数据操作日志主键
     * @return 导入配置数据操作日志
     */
    public ImportDataLogEntity selectImportDataLogById(Long id);

    /**
     * 查询导入配置数据操作日志列表
     * 
     * @param importDataLogQuery 导入配置数据操作日志
     * @return 导入配置数据操作日志集合
     */
    public List<ImportDataLogEntity> selectImportDataLogList(ImportDataLogQuery importDataLogQuery);

    /**
     * 新增导入配置数据操作日志
     * 
     * @param importDataLog 导入配置数据操作日志
     * @return 结果
     */
    public int insertImportDataLog(ImportDataLogEntity importDataLog);

    /**
     * 修改导入配置数据操作日志
     * 
     * @param importDataLog 导入配置数据操作日志
     * @return 结果
     */
    public int updateImportDataLog(ImportDataLogEntity importDataLog);

    /**
     * 删除导入配置数据操作日志
     * 
     * @param id 导入配置数据操作日志主键
     * @return 结果
     */
    public int deleteImportDataLogById(Long id);

    /**
     * 批量删除导入配置数据操作日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteImportDataLogByIds(Long[] ids);
}
