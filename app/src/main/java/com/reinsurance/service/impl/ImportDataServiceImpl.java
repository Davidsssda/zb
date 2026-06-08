package com.reinsurance.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.exception.ServiceException;
import com.jd.lightning.common.utils.SecurityUtils;
import com.reinsurance.domain.ImportDataConfigEntity;
import com.reinsurance.domain.ImportDataLogDetailEntity;
import com.reinsurance.domain.ImportDataLogEntity;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.query.ImportDataConfigExportQuery;
import com.reinsurance.query.ImportDataConfigQuery;
import com.reinsurance.query.ImportDataLogDetailQuery;
import com.reinsurance.query.ImportDataLogQuery;
import com.reinsurance.utils.CustomExcelUtil;
import com.reinsurance.utils.ReinsuJsonUtil;
import com.reinsurance.dto.*;
import com.reinsurance.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.service.IImportDataService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;

/**
 * 导入导出数据配置Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Slf4j
@Service
public class ImportDataServiceImpl implements IImportDataService 
{
    @Autowired
    private ImportDataConfigMapper importDataConfigMapper;
    
    @Autowired
    private ImportDataLogMapper importDataLogMapper;
    
    @Autowired
    private ImportDataLogDetailMapper importDataLogDetailMapper;

    @Autowired
    private BasicDataMaintainMapper basicDataMaintainMapper;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private EntityMapper entityMapper;


    /**
     * 查询导入导出数据配置
     * 
     * @param id 导入导出数据配置主键
     * @return 导入导出数据配置
     */
    @Override
    public ImportDataConfigDTO selectImportDataConfigById(Long id)
    {
    	ImportDataConfigEntity importDataConfigEntity = importDataConfigMapper.selectImportDataConfigById(id);
    	return ReinsuObjectUtil.convertModel(importDataConfigEntity, ImportDataConfigDTO.class);
    }

    /**
     * 查询导入导出数据配置列表
     * 
     * @param importDataConfigQuery 导入导出数据配置
     * @return 导入导出数据配置
     */
    @Override
    public List<ImportDataConfigDTO> selectImportDataConfigList(ImportDataConfigQuery importDataConfigQuery)
    {
        List<ImportDataConfigEntity> importDataConfigEntitys = importDataConfigMapper.selectImportDataConfigList(importDataConfigQuery);
        return ReinsuObjectUtil.convertList(importDataConfigEntitys, ImportDataConfigDTO.class);
    }

    /**
     * 导出配置信息
     * @param importDataConfigQuery 参数
     * @param response 响应
     */
    @Override
    public void exportDataConfig(ImportDataConfigExportQuery importDataConfigQuery, HttpServletResponse response) {
        //根据id查主表
        List<ImportDataConfigEntity> idce = importDataConfigMapper.selectImportDataConfigByIds(importDataConfigQuery.getIds());
        if (CollectionUtil.isEmpty(idce)) {
            throw new ServiceException("未查询到配置信息，请联系管理员");
        }
        //汇总主表名称，查询主表和子表
        List<String> tableEnList = idce.stream().map(ImportDataConfigEntity::getMainTableName).collect(Collectors.toList());
        List<ImportDataConfigEntity> importDataConfigEntities = importDataConfigMapper.selectImportDataConfigByMainTableNames(tableEnList);
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(response.getOutputStream()).autoCloseStream(false).build();
            for (int i = 0; i < importDataConfigEntities.size(); i++) {
                ImportDataConfigEntity dataConfigEntity = importDataConfigEntities.get(i);
                String tableName = dataConfigEntity.getTableEn();
                String tableEntity = dataConfigEntity.getTableEntity();
                Object entity = ReflectUtil.newInstance(CustomExcelUtil.EXCEL_DTO_POS_PREFIX + tableEntity);
                ExcelConfigDTO excelConfig = CustomExcelUtil.getExcelEntityConfig(tableName, dataConfigEntity.getTableName(), entity, Excel.Type.EXPORT);
                WriteSheet writeSheet = EasyExcel.writerSheet(i, dataConfigEntity.getTableName())
                        .head(excelConfig.getHeadList())
                        .registerWriteHandler(CustomExcelUtil.excelStyle())
                        .registerWriteHandler(new CustomExcelUtil.CustomDataConfigColumnWidthStrategy(excelConfig.getHeadMapCN()))
                        .build();
                //指定表名查询导出数据 -> 查新增的数据
                importDataConfigQuery.setTableName(tableName);
                List<Map<String, Object>> dataList = basicDataMaintainMapper.selectDataConfigs(importDataConfigQuery);
                List<List<Object>> excelDataList = CollectionUtil.list(false);
                if (CollectionUtil.isNotEmpty(dataList)) {
                    excelDataList = CustomExcelUtil.fillExportData(excelConfig, dataList);
                }
                excelWriter.write(excelDataList, writeSheet);
            }
            excelWriter.finish();
        } catch (Exception e) {
            // 重置response
            response.reset();
            if (e instanceof ServiceException) {
                throw new ServiceException("导出配置信息异常，" + e.getMessage());
            }
            log.warn("导出配置信息异常：", e);
            throw new ServiceException("导出配置信息异常，请联系管理员");
        } finally {
            if (Objects.nonNull(excelWriter)) {
                excelWriter.finish();
            }
        }
    }

    /**
     * 导入配置信息
     * @param file 文件
     * @return 处理结果
     */
    @Override
    public Result importDataConfig(MultipartFile file) {
        return transactionTemplate.execute(status -> {
            try {
                //批次号，年月日 + 5位随机数
                String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
                EasyExcel.read(file.getInputStream(),
                        new CustomExcelUtil.CustomDataConfigDataListener(importDataConfigMapper, entityMapper,
                        batchNo, importDataLogMapper, importDataLogDetailMapper)).doReadAll();
            } catch (Exception e) {
                if (e instanceof ServiceException) {
                    throw new ServiceException("导入配置信息异常，" + e.getMessage());
                }
                log.warn("导入配置信息异常：", e);
                throw new ServiceException("导入配置信息异常，请联系管理员");
            }
            return Result.success("导入成功");
        });
    }

    /**
     * 新增导入导出数据配置
     * 
     * @param importDataConfigDTO 导入导出数据配置
     * @return 结果
     */
    @Override
    public int insertImportDataConfig(ImportDataConfigDTO importDataConfigDTO)
    {
    	ImportDataConfigEntity importDataConfigEntity = ReinsuObjectUtil.convertModel(importDataConfigDTO, ImportDataConfigEntity.class);
    	if(importDataConfigEntity.getCreateTime() == null) {
        	importDataConfigEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return importDataConfigMapper.insertImportDataConfig(importDataConfigEntity);
    }

    /**
     * 修改导入导出数据配置
     * 
     * @param importDataConfigDTO 导入导出数据配置
     * @return 结果
     */
    @Override
    public int updateImportDataConfig(ImportDataConfigDTO importDataConfigDTO)
    {
    	ImportDataConfigEntity importDataConfigEntity = ReinsuObjectUtil.convertModel(importDataConfigDTO, ImportDataConfigEntity.class);
    	if(importDataConfigEntity.getUpdateTime() == null) {
        	importDataConfigEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return importDataConfigMapper.updateImportDataConfig(importDataConfigEntity);
    }

    /**
     * 批量删除导入导出数据配置
     * 
     * @param ids 需要删除的导入导出数据配置主键
     * @return 结果
     */
    @Override
    public int deleteImportDataConfigByIds(Long[] ids)
    {
        return importDataConfigMapper.deleteImportDataConfigByIds(ids);
    }

    /**
     * 删除导入导出数据配置信息
     * 
     * @param id 导入导出数据配置主键
     * @return 结果
     */
    @Override
    public int deleteImportDataConfigById(Long id)
    {
        return importDataConfigMapper.deleteImportDataConfigById(id);
    }
    
    /**
     * 查询导入配置数据操作日志
     * 
     * @param id 导入配置数据操作日志主键
     * @return 导入配置数据操作日志
     */
    @Override
    public ImportDataLogDTO selectImportDataLogById(Long id)
    {
    	ImportDataLogEntity importDataLogEntity = importDataLogMapper.selectImportDataLogById(id);
    	return ReinsuObjectUtil.convertModel(importDataLogEntity, ImportDataLogDTO.class);
    }

    /**
     * 查询导入配置数据操作日志列表
     * 
     * @param importDataLogQuery 导入配置数据操作日志
     * @return 导入配置数据操作日志
     */
    @Override
    public List<ImportDataLogDTO> selectImportDataLogList(ImportDataLogQuery importDataLogQuery)
    {
    	List<ImportDataLogEntity> importDataLogEntitys = importDataLogMapper.selectImportDataLogList(importDataLogQuery);
    	return ReinsuObjectUtil.convertList(importDataLogEntitys, ImportDataLogDTO.class);
    }

    /**
     * 导出日志列表
     *
     * @param importDataLogQuery 导入配置数据操作日志
     * @return 导入配置数据操作日志集合
     */
    @Override
    public List<ImportDataLogDTO> exportImportDataLogList(ImportDataLogQuery importDataLogQuery) {
        List<ImportDataLogEntity> importDataLogEntitys = importDataLogMapper.selectImportDataLogList(importDataLogQuery);
        List<ImportDataLogDTO> importDataLogDTOS = CollectionUtil.list(false);
        if (CollectionUtil.isNotEmpty(importDataLogEntitys)) {
            List<String> batchNos = importDataLogEntitys.stream().map(ImportDataLogEntity::getBatchNo).collect(Collectors.toList());
            List<ImportDataLogDetailEntity> logDetails = importDataLogDetailMapper.selectImportDataLogDetailByBatchNos(batchNos);
            Map<String, List<ImportDataLogDetailEntity>> logDetailMap = logDetails.stream().collect(Collectors.groupingBy(ImportDataLogDetailEntity::getBatchNo));
            importDataLogDTOS = ReinsuObjectUtil.convertList(importDataLogEntitys, ImportDataLogDTO.class);
            for (ImportDataLogDTO importDataLogDTO : importDataLogDTOS) {
                if (!logDetailMap.containsKey(importDataLogDTO.getBatchNo())) {
                    continue;
                }
                List<ImportDataLogDetailEntity> entities = logDetailMap.get(importDataLogDTO.getBatchNo());
                StringJoiner tableEnSj = new StringJoiner(",");
                StringJoiner tableCnSj = new StringJoiner(",");
                for (ImportDataLogDetailEntity entity : entities) {
                    tableEnSj.add(entity.getTableEn());
                    tableCnSj.add(entity.getTableName());
                }
                importDataLogDTO.setInvolveTableEn(tableEnSj.toString());
                importDataLogDTO.setInvolveTableCn(tableCnSj.toString());
            }
        }
        return importDataLogDTOS;
    }

    /**
     * 新增导入配置数据操作日志
     * 
     * @param importDataLogDTO 导入配置数据操作日志
     * @return 结果
     */
    @Override
    public int insertImportDataLog(ImportDataLogDTO importDataLogDTO)
    {
    	ImportDataLogEntity importDataLogEntity = ReinsuObjectUtil.convertModel(importDataLogDTO, ImportDataLogEntity.class);
    	if(importDataLogEntity.getCreateTime() == null) {
        	importDataLogEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return importDataLogMapper.insertImportDataLog(importDataLogEntity);
    }

    /**
     * 修改导入配置数据操作日志
     * 
     * @param importDataLogDTO 导入配置数据操作日志
     * @return 结果
     */
    @Override
    public int updateImportDataLog(ImportDataLogDTO importDataLogDTO)
    {
    	ImportDataLogEntity importDataLogEntity = ReinsuObjectUtil.convertModel(importDataLogDTO, ImportDataLogEntity.class);
    	if(importDataLogEntity.getUpdateTime() == null) {
        	importDataLogEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return importDataLogMapper.updateImportDataLog(importDataLogEntity);
    }

    /**
     * 批量删除导入配置数据操作日志
     * 
     * @param ids 需要删除的导入配置数据操作日志主键
     * @return 结果
     */
    @Override
    public int deleteImportDataLogByIds(Long[] ids)
    {
        return importDataLogMapper.deleteImportDataLogByIds(ids);
    }

    /**
     * 删除导入配置数据操作日志信息
     * 
     * @param id 导入配置数据操作日志主键
     * @return 结果
     */
    @Override
    public int deleteImportDataLogById(Long id)
    {
        return importDataLogMapper.deleteImportDataLogById(id);
    }
    
    /**
     * 查询导入配置数据操作日志明细
     * 
     * @param id 导入配置数据操作日志明细主键
     * @return 导入配置数据操作日志明细
     */
    @Override
    public ImportDataLogDetailDTO selectImportDataLogDetailById(Long id)
    {
    	ImportDataLogDetailEntity importDataLogDetailEntity = importDataLogDetailMapper.selectImportDataLogDetailById(id);
    	return ReinsuObjectUtil.convertModel(importDataLogDetailEntity, ImportDataLogDetailDTO.class);
    }

    /**
     * 查询导入配置数据操作日志明细列表
     * 
     * @param importDataLogDetailQuery 导入配置数据操作日志明细
     * @return 导入配置数据操作日志明细
     */
    @Override
    public List<ImportDataLogDetailDTO> selectImportDataLogDetailList(ImportDataLogDetailQuery importDataLogDetailQuery)
    {
    	List<ImportDataLogDetailEntity> importDataLogDetailEntitys = importDataLogDetailMapper.selectImportDataLogDetailList(importDataLogDetailQuery);
    	return ReinsuObjectUtil.convertList(importDataLogDetailEntitys, ImportDataLogDetailDTO.class);
    }

    /**
     * 新增导入配置数据操作日志明细
     * 
     * @param importDataLogDetailDTO 导入配置数据操作日志明细
     * @return 结果
     */
    @Override
    public int insertImportDataLogDetail(ImportDataLogDetailDTO importDataLogDetailDTO)
    {
    	ImportDataLogDetailEntity importDataLogDetailEntity = ReinsuObjectUtil.convertModel(importDataLogDetailDTO, ImportDataLogDetailEntity.class);
    	if(importDataLogDetailEntity.getCreateTime() == null) {
        	importDataLogDetailEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return importDataLogDetailMapper.insertImportDataLogDetail(importDataLogDetailEntity);
    }

    /**
     * 修改导入配置数据操作日志明细
     * 
     * @param importDataLogDetailDTO 导入配置数据操作日志明细
     * @return 结果
     */
    @Override
    public int updateImportDataLogDetail(ImportDataLogDetailDTO importDataLogDetailDTO)
    {
    	ImportDataLogDetailEntity importDataLogDetailEntity = ReinsuObjectUtil.convertModel(importDataLogDetailDTO, ImportDataLogDetailEntity.class);
    	if(importDataLogDetailEntity.getUpdateTime() == null) {
        	importDataLogDetailEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return importDataLogDetailMapper.updateImportDataLogDetail(importDataLogDetailEntity);
    }

    /**
     * 批量删除导入配置数据操作日志明细
     * 
     * @param ids 需要删除的导入配置数据操作日志明细主键
     * @return 结果
     */
    @Override
    public int deleteImportDataLogDetailByIds(Long[] ids)
    {
        return importDataLogDetailMapper.deleteImportDataLogDetailByIds(ids);
    }

    /**
     * 删除导入配置数据操作日志明细信息
     * 
     * @param id 导入配置数据操作日志明细主键
     * @return 结果
     */
    @Override
    public int deleteImportDataLogDetailById(Long id)
    {
        return importDataLogDetailMapper.deleteImportDataLogDetailById(id);
    }

    /**
     * 验证成功
     * @param id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void validateSuccess(Long id) {
        //查询日志
        ImportDataLogEntity importDataLogEntity = importDataLogMapper.selectImportDataLogById(id);
        if (ObjectUtil.isNull(importDataLogEntity)) { throw new ServiceException("未找到数据"); }
        //若不是'待生效'，禁止操作
        if (!BasicDataEnums.DataConfigStatus.STATUS_0.getCode().equals(importDataLogEntity.getDataStatus())) {
            throw new ServiceException("该数据状态不是待生效，不能进行验证操作");
        }
        Date nowDate = DateUtils.getNowDate();
        //查询涉及表
        List<ImportDataLogDetailEntity> dataLogDetailEntities = importDataLogDetailMapper.selectImportDataLogDetailByBatchNo(importDataLogEntity.getBatchNo());
        for (ImportDataLogDetailEntity dataLogDetailEntity : dataLogDetailEntities) {
            ImportDataConfigEntity dataConfigEntity = importDataConfigMapper.selectImportDataConfigByTableName(dataLogDetailEntity.getTableName());
            if (ObjectUtil.isNull(dataConfigEntity)) {
                log.warn("验证成功，操作失败请检查表配置：{}", JSONUtil.toJsonStr(dataLogDetailEntity));
                throw new ServiceException("操作失败，请检查表配置");
            }
            //查询申请表数据
            List<Map<String, Object>> applyDataList = basicDataMaintainMapper.selectDataByCondition(dataConfigEntity.getTableEn() + "_apply", dataLogDetailEntity.getBatchNo());
            if (CollectionUtil.isEmpty(applyDataList)) {
                log.info("验证成功，未查询到申请表数据：{}", ReinsuJsonUtil.toJsonString(dataLogDetailEntity));
                //修改申请表数据 -> 已生效
                dataLogDetailEntity.setDataStatus(BasicDataEnums.DataConfigStatus.STATUS_1.getCode());
                dataLogDetailEntity.setEffectiveDate(nowDate);
                importDataLogDetailMapper.updateImportDataLogDetail(dataLogDetailEntity);
                continue;
            }
            //获取该表配置信息
            Object entity = ReflectUtil.newInstance(CustomExcelUtil.EXCEL_DTO_POS_PREFIX + dataConfigEntity.getTableEntity());
            ExcelConfigDTO excelConfig = CustomExcelUtil.getExcelEntityConfig(dataConfigEntity.getTableEn(), dataConfigEntity.getTableName(), entity, Excel.Type.IMPORT);
            List<List<String>> headList = excelConfig.getHeadList();
            Map<String, ExcelConfigDTO.ExcelHeadConfig> headMapCN = excelConfig.getHeadMapCN();
            //将申请表数据，插入到正式表
            List<String> columnNames = CollectionUtil.list(false);
            List<List<Object>> columnValues = ListUtils.newArrayListWithExpectedSize(CustomExcelUtil.BATCH_COUNT);
            for (Map<String, Object> applyData : applyDataList) {
                //构建插入的数据
                List<Object> vals = CollectionUtil.list(false);
                for (List<String> head : headList) {
                    ExcelConfigDTO.ExcelHeadConfig headConfig = headMapCN.get(head.get(0));
                    vals.add(applyData.get(headConfig.getHeadColumnName()));
                    //数据库字段名
                    if (columnNames.size() <= headList.size()) {
                        columnNames.add(headConfig.getHeadColumnName());
                    }
                }
                //字段添加批次号和修改人
                if (columnNames.size() <= headList.size()) {
                    columnNames.add("batch_no");
                    columnNames.add("update_by");
                }
                //数据添加批次号
                vals.add(dataLogDetailEntity.getBatchNo());
                //数据添加修改人
                vals.add(SecurityUtils.getUsername());
                columnValues.add(vals);
                if (columnValues.size() >= CustomExcelUtil.BATCH_COUNT) {
                    //保存数据
                    InsertBatchParamDTO insertBatchParams = new InsertBatchParamDTO();
                    insertBatchParams.setTableName(excelConfig.getTableNameEN());
                    insertBatchParams.setColumnNames(columnNames);
                    insertBatchParams.setColumnValues(columnValues);
                    entityMapper.insertBatch(insertBatchParams);
                    columnValues = ListUtils.newArrayListWithExpectedSize(CustomExcelUtil.BATCH_COUNT);
                }
            }
            //还有数据，需要继续插入
            if (CollectionUtil.isNotEmpty(columnValues)) {
                InsertBatchParamDTO insertBatchParams = new InsertBatchParamDTO();
                insertBatchParams.setTableName(excelConfig.getTableNameEN());
                insertBatchParams.setColumnNames(columnNames);
                insertBatchParams.setColumnValues(columnValues);
                entityMapper.insertBatch(insertBatchParams);
            }
            //修改申请表数据 -> 已生效
            dataLogDetailEntity.setDataStatus(BasicDataEnums.DataConfigStatus.STATUS_1.getCode());
            dataLogDetailEntity.setEffectiveDate(nowDate);
            importDataLogDetailMapper.updateImportDataLogDetail(dataLogDetailEntity);
        }
        //更新日志表状态
        importDataLogEntity.setDataStatus(BasicDataEnums.DataConfigStatus.STATUS_1.getCode());
        importDataLogEntity.setEffectiveDate(nowDate);
        importDataLogMapper.updateImportDataLog(importDataLogEntity);
    }

    /**
     * 验证回退
     * @param id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void validateBack(Long id) {
        //查询日志
        ImportDataLogEntity importDataLogEntity = importDataLogMapper.selectImportDataLogById(id);
        if (ObjectUtil.isNull(importDataLogEntity)) { throw new ServiceException("未找到数据"); }
        //若不是'已生效'，禁止操作
        if (!BasicDataEnums.DataConfigStatus.STATUS_1.getCode().equals(importDataLogEntity.getDataStatus())) {
            throw new ServiceException("该数据状态不是已生效，不能进行版本回退");
        }
        Date nowDate = DateUtils.getNowDate();
        //查询涉及表
        List<ImportDataLogDetailEntity> dataLogDetailEntities = importDataLogDetailMapper.selectImportDataLogDetailByBatchNo(importDataLogEntity.getBatchNo());
        for (ImportDataLogDetailEntity dataLogDetailEntity : dataLogDetailEntities) {
            ImportDataConfigEntity dataConfigEntity = importDataConfigMapper.selectImportDataConfigByTableName(dataLogDetailEntity.getTableName());
            if (ObjectUtil.isNull(dataConfigEntity)) {
                log.warn("版本回退，操作失败请检查表配置：{}", JSONUtil.toJsonStr(dataLogDetailEntity));
                throw new ServiceException("操作失败，请检查表配置");
            }
            //查询正式表数据
            List<Map<String, Object>> applyDataList = basicDataMaintainMapper.selectDataByCondition(dataConfigEntity.getTableEn(), dataLogDetailEntity.getBatchNo());
            if (CollectionUtil.isEmpty(applyDataList)) {
                log.info("版本回退，未查询到正式表数据：{}", ReinsuJsonUtil.toJsonString(dataLogDetailEntity));
                //修改申请表数据 -> 已回退
                dataLogDetailEntity.setDataStatus(BasicDataEnums.DataConfigStatus.STATUS_2.getCode());
                dataLogDetailEntity.setEffectiveDate(nowDate);
                importDataLogDetailMapper.updateImportDataLogDetail(dataLogDetailEntity);
                continue;
            }
            //删除正式表数据
            basicDataMaintainMapper.deleteDataByCondition(dataConfigEntity.getTableEn(), dataLogDetailEntity.getBatchNo());
            //修改申请表数据 -> 已回退
            dataLogDetailEntity.setDataStatus(BasicDataEnums.DataConfigStatus.STATUS_2.getCode());
            dataLogDetailEntity.setEffectiveDate(nowDate);
            importDataLogDetailMapper.updateImportDataLogDetail(dataLogDetailEntity);
        }
        //更新日志表状态
        importDataLogEntity.setDataStatus(BasicDataEnums.DataConfigStatus.STATUS_2.getCode());
        importDataLogEntity.setEffectiveDate(nowDate);
        importDataLogMapper.updateImportDataLog(importDataLogEntity);
    }

}
