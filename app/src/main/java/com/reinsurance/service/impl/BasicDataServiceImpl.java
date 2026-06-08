package com.reinsurance.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.sign.Md5Utils;
import com.reinsurance.domain.CoreLmriskAppProdEntity;
import com.reinsurance.enums.BasicDataEnums.CoreRiskType;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.mapper.BasicDataMaintainMapper;
import com.reinsurance.service.IBasicDataService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BasicDataServiceImpl implements IBasicDataService {

    @Autowired
    private BasicDataMaintainMapper basicDataMaintainMapper;

    /**
     * 根据险种编码查询核心险种信息
     * @param riskcode 险种编码
     * @return 核心险种信息
     */
    @Override
    @DataSource(DataSourceType.SLAVE)
    public CoreLmriskAppProdEntity queryCoreLmriskappProd(String riskcode) {
        return basicDataMaintainMapper.selectCoreLmriskappProd(riskcode);
    }
    
    /**
     * 获取核心系统险种基本信息
     * @param coreLmriskAppProdEntity
     * @return 
     */
    @Override
    @DataSource(DataSourceType.SLAVE)
    public List<CoreLmriskAppProdEntity> selectCoreLmriskappProdList(CoreLmriskAppProdEntity coreLmriskAppProdEntity) {
        return basicDataMaintainMapper.selectCoreLmriskappProdList(coreLmriskAppProdEntity);
    }

    @Override
    @DataSource(DataSourceType.SLAVE)
	public BigDecimal calculateContInsuaccValue(String riskType, Integer busiType, String contNo) {
		if(StringUtils.isEmpty(riskType) || StringUtils.isEmpty(contNo) || busiType == null) {
			return BigDecimal.ZERO;
		}
		BigDecimal insuaccValue = null;
		if(CoreRiskType.TYPE_3.getCode().equals(riskType)) {
			if(CedeoutEnums.业务类型_新单.getValue().equals(busiType)) {
				insuaccValue = basicDataMaintainMapper.selectContInsuaccValue(contNo);
			} else {
				insuaccValue = basicDataMaintainMapper.selectInvestContInsuaccValue(contNo);
			}
		}else if(CoreRiskType.TYPE_4.getCode().equals(riskType)) {
			insuaccValue = basicDataMaintainMapper.selectContInsuaccValue(contNo);
		}
		return Optional.ofNullable(insuaccValue).map(v -> v.setScale(2, RoundingMode.HALF_UP)).orElse(BigDecimal.ZERO);
	}
    
    @DataSource(DataSourceType.SLAVE)
    public Result refreshView(String viewName, String secretKey) {
    	if(StringUtils.isEmpty(secretKey) || StringUtils.isEmpty(viewName)) {
			return Result.error("参数非法(param null)");
		}
    	if(!secretKey.equalsIgnoreCase(Md5Utils.hash(viewName))){
			return Result.error("参数非法(500)");
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return Result.error("参数非法(404)");
		}
		String queryId = basicDataMaintainMapper.refreshView(viewName);
		return Result.success("成功", queryId);
    }
    
    @DataSource(DataSourceType.SLAVE)
    public Result slaveQuerySQL(final String sql) {
    	if(StringUtils.isEmpty(sql)) {
			return Result.error("参数非法(param null)");
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return Result.error("参数非法(404)");
		}
		String tempSql = sql.toLowerCase();
		if (tempSql.startsWith("drop") || tempSql.startsWith("delete") || tempSql.startsWith("truncate")
				|| (tempSql.startsWith("alter table") && tempSql.contains("drop"))) {
			return Result.error("参数非法(500)");
		}
		List<Map<String, Object>> result = basicDataMaintainMapper.executeQuerySQL(sql);
		return Result.success("成功", result);
    }
    
    @DataSource(DataSourceType.MASTER)
    public Result masterQuerySQL(final String sql) {
    	if(StringUtils.isEmpty(sql)) {
			return Result.error("参数非法(param null)");
		}
		if(!SecurityUtils.isAdmin(SecurityUtils.getUserId())) {
			return Result.error("参数非法(404)");
		}
		String tempSql = sql.toLowerCase();
		if (tempSql.startsWith("drop") || tempSql.startsWith("delete") || tempSql.startsWith("truncate")
				|| (tempSql.startsWith("alter table") && tempSql.contains("drop"))) {
			return Result.error("参数非法(500)");
		}
		List<Map<String, Object>> result = basicDataMaintainMapper.executeQuerySQL(sql);
		return Result.success("成功", result);
    }
}
