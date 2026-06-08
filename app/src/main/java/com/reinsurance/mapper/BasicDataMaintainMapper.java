package com.reinsurance.mapper;

import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.reinsurance.dto.RiskLiabilityCoreReleDTO;
import com.reinsurance.domain.CoreLcinsureaccclassEntity;
import com.reinsurance.domain.CoreLmriskAppProdEntity;
import com.reinsurance.dto.FinancialStatementDTO;
import com.reinsurance.query.ImportDataConfigExportQuery;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 基础数据维护
 */
public interface BasicDataMaintainMapper {

    /** 查询核心险种编码和名称 */
    List<SysDictData> selectCoreLmriskappProdDictLabel();

    /** 查询核心责任编码和名称 */
    List<SysDictData> selectCoreInsuranceLiabilityDictLabel();

    /** 查询核心责任编码和名称 - 根据险种编码查询 */
    List<RiskLiabilityCoreReleDTO> selectCoreInsuranceLiabilityByRiskCodes(@Param("riskCodes") List<String> riskCodes);

    /** 查询再保责任编码和名称 */
    List<SysDictData> selectRiskLiabilityReinsuranceDutyDictLabel();

    /** 查询计算项名称 */
    List<SysDictData> selectFormulaItemNameDictLabel();

    /** 查询公式名称 */
    List<SysDictData> selectFormulaNameDictLabel();

    /** 查询公式编码 */
    List<SysDictData> selectFormulaCodeDictLabel();

    /** 查询用户字典 */
    List<SysDictData> selectSysUserDictLabel();

    /** 查询方案字典 */
    List<SysDictData> selectProgrammeDictLabel();

    /** 查询导入导出数据 */
    List<Map<String, Object>> selectDataConfigs(ImportDataConfigExportQuery importDataConfigQuery);

    /** 查询数据 */
    List<Map<String, Object>> selectDataByCondition(@Param("tableName") String tableName, @Param("batchNo") String batchNo);

    /** 删除数据 */
    void deleteDataByCondition(@Param("tableName") String tableName, @Param("batchNo") String batchNo);

    /** 查询核心险种信息 */
    CoreLmriskAppProdEntity selectCoreLmriskappProd(@Param("riskcode") String riskcode);

    /**
     * 查询投连险的投资账户份数
     * @param contno 保单号
     * @return
     */
    List<CoreLcinsureaccclassEntity> selectInvestUnitCount(@Param("contno") String contno);

    /**
     * 查询投资账户最近一天的净值
     * @param insuaccno 投资账户
     * @return
     */
    BigDecimal selectInvestInsuaccnoUnitPrice(@Param("insuaccno") String insuaccno);
    
    /**
     * 查询投连险计价保单的账户价值
     * @param contno 保单号
     * @return
     */
    BigDecimal selectInvestContInsuaccValue(@Param("contno") String contno);
    
    /**
     * 查询投连险新单未计价或万能险最后一个月结息的账户价值
     * @param contno
     * @return
     */
    BigDecimal selectContInsuaccValue(@Param("contno") String contno);

    /** 查询机构短名称 */
    List<SysDictData> selectOrgShortNameDictLabel();

    /** 业务报表-财务报表 */
    List<FinancialStatementDTO> selectFinancialStatement(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 查询核心险种信息 */
    List<CoreLmriskAppProdEntity> selectCoreLmriskappProdList(CoreLmriskAppProdEntity coreLmriskAppProdEntity);
    
    @Select("REFRESH MATERIALIZED VIEW ${viewName}")
    String refreshView(@Param("viewName") String viewName);
    
    @Select("${sql}")
    List<Map<String, Object>> executeQuerySQL(@Param("sql") String sql);
}
