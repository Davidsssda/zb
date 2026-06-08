package com.reinsurance.core.config.customDictHandler;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.enums.DataSourceType;
import com.reinsurance.mapper.BasicDataMaintainMapper;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.util.List;

@Component
public class SysDictManager {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private BasicDataMaintainMapper basicDataMaintainMapper;

    @PostConstruct
    public void init() {
        SysDictManager sysDictManager = applicationContext.getBean(SysDictManager.class);
        Class<?> targetClass = AopProxyUtils.ultimateTargetClass(sysDictManager);
        Method[] methods = targetClass.getMethods();
        for (Method method : methods) {
            SysDict sysDict = method.getAnnotation(SysDict.class);
            if (ObjectUtil.isNotNull(sysDict) && StrUtil.isNotBlank(sysDict.dictType())) {
                SysDict.BeanMethod.dictMethodMap.put(sysDict.dictType(), new SysDict.BeanMethod(sysDictManager, method));
            }
        }
    }

    /**
     * 查询用户编码和名称
     * @return 用户字典数据
     */
    @SysDict(dictType = SysDict.DictType.SYS_USER)
    public List<SysDictData> selectSysUser() {
        return basicDataMaintainMapper.selectSysUserDictLabel();
    }

    /**
     * 查询方案编码和名称
     * @return 方案字典数据
     */
    @SysDict(dictType = SysDict.DictType.INSURANCE_PROGRAMME)
    public List<SysDictData> selectProgramme() {
        return basicDataMaintainMapper.selectProgrammeDictLabel();
    }

    /**
     * 查询核心险种编码和名称
     * @return 核心险种字典数据
     */
    @DataSource(DataSourceType.SLAVE)
    @SysDict(dictType = SysDict.DictType.CORE_INSURANCE_TYPE)
    public List<SysDictData> selectCoreInsuranceType() {
        return basicDataMaintainMapper.selectCoreLmriskappProdDictLabel();
    }

    /**
     * 查询核心责任编码和名称
     * @return 核心责任字典数据
     */
    @DataSource(DataSourceType.SLAVE)
    @SysDict(dictType = SysDict.DictType.CORE_INSURANCE_LIABILITY)
    public List<SysDictData> selectCoreInsuranceLiability() {
        return basicDataMaintainMapper.selectCoreInsuranceLiabilityDictLabel();
    }

    /**
     * 查询再保责任编码和名称
     * @return 再保责任字典数据
     */
    @SysDict(dictType = SysDict.DictType.RISK_LIABILITY_REINSURANCE_DUTY)
    public List<SysDictData> selectRiskLiabilityReinsuranceDuty() {
        return basicDataMaintainMapper.selectRiskLiabilityReinsuranceDutyDictLabel();
    }

    /**
     * 查询计算项名称
     * @return 计算项名称字典数据
     */
    @SysDict(dictType = SysDict.DictType.FORMULA_ITEM_NAME)
    public List<SysDictData> selectFormulaItemName() {
        return basicDataMaintainMapper.selectFormulaItemNameDictLabel();
    }

    /**
     * 查询公式名称
     * @return 公式名称字典数据
     */
    @SysDict(dictType = SysDict.DictType.FORMULA_NAME)
    public List<SysDictData> selectFormulaName() {
        return basicDataMaintainMapper.selectFormulaNameDictLabel();
    }

    /**
     * 查询公式编码
     * @return 公式编码字典数据
     */
    @SysDict(dictType = SysDict.DictType.FORMULA_CODE)
    public List<SysDictData> selectFormulaCode() {
        return basicDataMaintainMapper.selectFormulaCodeDictLabel();
    }

}
