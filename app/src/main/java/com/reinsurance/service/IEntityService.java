package com.reinsurance.service;

import java.util.List;

/**
 * 批量操作数据库，注意在外层控制事务
 */
public interface IEntityService {

    /**
     * 批量插入 - 自动获取表名(需满足代码生成规则)，默认没批插入800条
     * @param insertList 数据列表
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    <T> int insertBatch(List<T> insertList);

    /**
     * 批量插入 - 自动获取表名(需满足代码生成规则)
     * @param insertList 数据列表
     * @param splitCount 每次插入多少条
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    <T> int insertBatch(List<T> insertList, int splitCount);

    /**
     * 批量插入 - 指定表名，默认没批插入800条
     * @param insertList 数据列表
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    <T> int insertBatch(String tableName, List<T> insertList);

    /**
     * 批量插入 - 指定表名
     * @param tableName 表名
     * @param insertList 数据列表
     * @param splitCount 每次插入多少条
     * @return 受影响行数
     * @param <T> 实体泛型
     */
    <T> int insertBatch(String tableName, List<T> insertList, int splitCount);

}
