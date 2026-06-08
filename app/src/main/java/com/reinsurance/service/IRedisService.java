package com.reinsurance.service;

import java.util.List;

import com.reinsurance.enums.BasicDataEnums.RedisKeyModule;

/**
 * redis服务类
 */
public interface IRedisService {
    
    /**
     * 获取一个唯一的编码
     * @param module	功能模块（@{@linkplain com.reinsurance.enums.BasicDataEnums.RedisKeyModule}中定义）
     * @return
     */
    String getUniqueCode(RedisKeyModule module);
    
    /**
     * 获取一个唯一的编码
     * @param module	功能模块（@{@linkplain com.reinsurance.enums.BasicDataEnums.RedisKeyModule}中定义）
     * @return
     */
    String getUniqueCode(String keySuffix, RedisKeyModule module);
    
    /**
     * 获取一批唯一的编码
     * @param module	功能模块（@{@linkplain com.reinsurance.enums.BasicDataEnums.RedisKeyModule}中定义）
     * @param keySuffix	redis的Key的一部分（结尾）
     * @param number	个数
     * @return
     */
    List<String> getUniqueCodes(RedisKeyModule module, String keySuffix, Integer number);
    
    /**
     * 删除一个redis key
     * @param module
     * @return
     */
    boolean deleteByKey(RedisKeyModule module);
}
