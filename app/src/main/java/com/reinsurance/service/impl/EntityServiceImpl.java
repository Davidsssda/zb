package com.reinsurance.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.jd.lightning.common.exception.ServiceException;
import com.reinsurance.mapper.EntityMapper;
import com.reinsurance.dto.InsertBatchParamDTO;
import com.reinsurance.service.IEntityService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.mapping.ResultMapping;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EntityServiceImpl implements IEntityService {

    @Autowired
    private EntityMapper entityMapper;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    public static final String IS_DEL = "is_del";

    @Getter
    @AllArgsConstructor
    public enum Type {
        INSERT("insert", "新增"),
        UPDATE("update", "修改"),
        DELETE("delete", "删除"),
        ;
        private final String code;
        private final String desc;
    }

    /**
     * 批量插入 - 自动获取表名，默认没批插入800条
     * @param insertList 数据列表
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    @Override
    public <T> int insertBatch(List<T> insertList) {
        return insertBatch(insertList, 800);
    }

    /**
     * 批量插入
     * @param insertList 数据列表
     * @param splitCount 每次插入多少条
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    @Override
    public <T> int insertBatch(List<T> insertList, int splitCount) {
        if (CollectionUtil.isEmpty(insertList)) {return 0;}
        Class<?> entityClass = insertList.get(0).getClass();
        String className = entityClass.getSimpleName();
        if (StrUtil.isNotBlank(className)) {
            className = StrUtil.subBefore(className, "Entity", true);
            String tableName = "t_" + StrUtil.toSymbolCase(className, '_');
            return insertBatch(tableName, insertList, splitCount);
        }
        throw new ServiceException("批量插入失败，类名不符合规范，根据类名转换为表名失败，请手动指定表名");
    }

    /**
     * 批量插入 - 指定表名，默认没批插入800条
     * @param insertList 数据列表
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    @Override
    public <T> int insertBatch(String tableName, List<T> insertList) {
        return insertBatch(tableName, insertList, 800);
    }

    /**
     * 批量插入 - 指定表名
     * @param tableName 表名
     * @param insertList 数据列表
     * @param splitCount 每次插入多少条
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    @Override
    public <T> int insertBatch(String tableName, List<T> insertList, int splitCount) {
        List<InsertBatchParamDTO> insertBatchParams = insertParamHandler(tableName, insertList, splitCount);
        int insertBatchCount = 0;
        for (InsertBatchParamDTO insertBatchParam : insertBatchParams) {
            int insertCount = entityMapper.insertBatch(insertBatchParam);
            insertBatchCount += insertCount;
        }
        return insertBatchCount;
    }

    /**
     * 批量插入参数处理
     * @param insertList 待插入集合
     * @param tableName 表名
     * @return 参数
     * @param <T> 实体
     */
    private <T> List<InsertBatchParamDTO> insertParamHandler(String tableName, List<T> insertList, int splitCount) {
        Class<?> entityClass = insertList.get(0).getClass();
        //实体和数据库字段映射
        List<InsertBatchParamDTO.FieldParams> fieldParamList = getColumnNames(entityClass, Type.INSERT.getCode());
        if (CollectionUtil.isEmpty(fieldParamList)) {
            throw new ServiceException("批量插入失败，获取实体与数据库字段映射失败，请检查mapper.xml中是否包含resultMap映射关系");
        }
        List<InsertBatchParamDTO> resultList = new ArrayList<>(splitCount);
        if (insertList.size() > splitCount) {
            //待插入的数据条数 > 分割条数，则拆分数据插入
            List<List<T>> splitList = CollectionUtil.split(insertList, splitCount);
            for (List<T> sl : splitList) {
                InsertBatchParamDTO insertBatchParam = getInsertBatchParam(tableName, sl, fieldParamList);
                resultList.add(insertBatchParam);
            }
        } else {
            InsertBatchParamDTO insertBatchParam = getInsertBatchParam(tableName, insertList, fieldParamList);
            resultList.add(insertBatchParam);
        }
        return resultList;
    }

    /**
     * 获取实体字段和数据库字段映射(新增时除is_del字段)
     * @param entityClass 实体
     * @return 字段映射
     */
    private List<InsertBatchParamDTO.FieldParams> getColumnNames(Class<?> entityClass, String type) {
        Configuration configuration = sqlSessionFactory.getConfiguration();
        String simpleName = entityClass.getSimpleName();
        if (StrUtil.isBlank(simpleName)) {
            throw new ServiceException("class名称有误，请检查");
        }
        String id = StrUtil.replaceLast(simpleName, "Entity", "Result");
        ResultMap resultMap = configuration.getResultMap(id);
        if (ObjectUtil.isNull(resultMap)) {
            throw new ServiceException("请检查mapper.xml中是否包含resultMap映射");
        }
        List<InsertBatchParamDTO.FieldParams> fieldParamList = CollectionUtil.list(false);
        List<ResultMapping> resultMappings = resultMap.getResultMappings();
        for (ResultMapping mapping : resultMappings) {
            String property = mapping.getProperty();
            String column = mapping.getColumn();
            //新增跳过is_del字段
            if (Type.INSERT.getCode().equals(type) && IS_DEL.equals(column)) {
                continue;
            }
            fieldParamList.add(new InsertBatchParamDTO.FieldParams(column, property));
        }
        return fieldParamList;
    }

    /**
     * 获取列值
     * @param insertList 待插入的数据
     * @param fieldParams 列名集合
     * @return 列值
     */
    private static <T> List<List<Object>> getColumnValues(List<T> insertList, List<InsertBatchParamDTO.FieldParams> fieldParams) {
        List<List<Object>> columnValues = CollectionUtil.list(false);
        for (T entity : insertList) {
            List<Object> values = CollectionUtil.list(false);
            for (InsertBatchParamDTO.FieldParams fieldParam : fieldParams) {
                Object columnValue = getColumnValue(fieldParam.getFieldName(), entity.getClass(), entity);
                values.add(columnValue);
            }
            columnValues.add(values);
        }
        return columnValues;
    }

    /**
     * 调用get方法获取实体的值
     * @param fieldName 字段名称
     * @param clazz 实体
     * @param entity 实体
     * @return 字段值
     */
    private static <T> Object getColumnValue(String fieldName, Class<?> clazz, T entity) {
        try {
            return new PropertyDescriptor(fieldName, clazz).getReadMethod().invoke(entity, null);
        } catch (Exception e) {
            log.warn("批量插入时获取字段【{}】值异常，", fieldName, e);
        }
        return null;
    }

    /**
     * 获取批量插入参数
     * @param tableName 表名称
     * @param insertList 待插入数据列表
     * @param fieldParamList 字段里欸包
     * @return 批量插入参数
     */
    private <T> InsertBatchParamDTO getInsertBatchParam(String tableName, List<T> insertList, List<InsertBatchParamDTO.FieldParams> fieldParamList) {
        InsertBatchParamDTO resultDTO = new InsertBatchParamDTO();
        resultDTO.setTableName(tableName);
        //数据库字段
        List<String> columnNames = fieldParamList.stream()
                .map(InsertBatchParamDTO.FieldParams::getColumnName).collect(Collectors.toList());
        resultDTO.setColumnNames(columnNames);
        //字段对应的值
        List<List<Object>> columnValues = getColumnValues(insertList, fieldParamList);
        resultDTO.setColumnValues(columnValues);
        return resultDTO;
    }

}
