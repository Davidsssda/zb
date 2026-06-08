package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.ImportDataLogDetailEntity;
import com.reinsurance.query.ImportDataLogDetailQuery;
import org.apache.ibatis.annotations.Param;

/**
 * 导入配置数据操作日志明细Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
public interface ImportDataLogDetailMapper 
{
    /**
     * 查询导入配置数据操作日志明细
     * 
     * @param id 导入配置数据操作日志明细主键
     * @return 导入配置数据操作日志明细
     */
    public ImportDataLogDetailEntity selectImportDataLogDetailById(Long id);

    /**
     * 查询导入配置数据操作日志明细列表
     * 
     * @param importDataLogDetailQuery 导入配置数据操作日志明细
     * @return 导入配置数据操作日志明细集合
     */
    public List<ImportDataLogDetailEntity> selectImportDataLogDetailList(ImportDataLogDetailQuery importDataLogDetailQuery);

    /**
     * 新增导入配置数据操作日志明细
     * 
     * @param importDataLogDetail 导入配置数据操作日志明细
     * @return 结果
     */
    public int insertImportDataLogDetail(ImportDataLogDetailEntity importDataLogDetail);

    /**
     * 修改导入配置数据操作日志明细
     * 
     * @param importDataLogDetail 导入配置数据操作日志明细
     * @return 结果
     */
    public int updateImportDataLogDetail(ImportDataLogDetailEntity importDataLogDetail);

    /**
     * 删除导入配置数据操作日志明细
     * 
     * @param id 导入配置数据操作日志明细主键
     * @return 结果
     */
    public int deleteImportDataLogDetailById(Long id);

    /**
     * 批量删除导入配置数据操作日志明细
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteImportDataLogDetailByIds(Long[] ids);

    /**
     * 根据批次号查询详情
     * @param batchNos
     * @return
     */
    List<ImportDataLogDetailEntity> selectImportDataLogDetailByBatchNos(@Param("batchNos") List<String> batchNos);

    /**
     * 根据批次号查询详情
     * @param batchNos
     * @return
     */
    default List<ImportDataLogDetailEntity> selectImportDataLogDetailByBatchNo(String batchNos) {
        ImportDataLogDetailQuery importDataLogDetailQuery = new ImportDataLogDetailQuery();
        importDataLogDetailQuery.setBatchNo(batchNos);
        return selectImportDataLogDetailList(importDataLogDetailQuery);
    }

}
