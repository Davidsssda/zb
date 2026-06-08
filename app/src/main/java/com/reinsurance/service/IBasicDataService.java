package com.reinsurance.service;

import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.domain.CoreLmriskAppProdEntity;

import java.math.BigDecimal;
import java.util.List;

public interface IBasicDataService {

    /**
     * 根据险种编码查询核心险种信息
     * @param riskcode 险种编码
     * @return 核心险种信息
     */
    CoreLmriskAppProdEntity queryCoreLmriskappProd(String riskcode);
    
    /**
     * 获取核心系统险种基本信息
     * @param coreLmriskAppProdEntity
     * @return
     */
    List<CoreLmriskAppProdEntity> selectCoreLmriskappProdList(CoreLmriskAppProdEntity coreLmriskAppProdEntity);
    
    /**
     * 计算保单账户价值
     * @param riskType 险种类型
     * @param busiType 业务类型
     * @param contNo	保单号
     * @return
     */
    BigDecimal calculateContInsuaccValue(String riskType, Integer busiType, String contNo);
    
    /**
     * 刷新视图
     * @param viewName
     * @param secretKey
     * @return
     */
    Result refreshView(String viewName, String secretKey);
    
    /**
     * 执行查询
     * @param sql
     * @return
     */
    Result slaveQuerySQL(final String sql);
    
    /**
     * 执行查询
     * @param sql
     * @return
     */
    Result masterQuerySQL(final String sql);
}
