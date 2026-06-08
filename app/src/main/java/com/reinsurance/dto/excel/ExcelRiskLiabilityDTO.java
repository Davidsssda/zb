package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 险种责任信息
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelRiskLiabilityDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "险种编码")
    private String riskCode;

    @Excel(name = "险种名称")
    private String riskName;

    @Excel(name = "责任编码")
    private String liabilityCode;

    @Excel(name = "责任名称")
    private String liabilityName;

    @Excel(name = "险种渠道", dictType = "risk_liability_insurance_channel")
    private String saleChnl;

    @Excel(name = "是否分出", dictType = "risk_liability_is_cede_out")
    private Integer isCedeOut;

    @Excel(name = "是否纳入巨灾", dictType = "risk_liability_into_calamity")
    private Integer intoCalamity;

    @Excel(name = "准备金类型", dictType = "risk_liability_reserve_type")
    private Integer reserveType;

    @Excel(name = "期限类型", dictType = "risk_liability_period_type")
    private Integer periodType;

    @Excel(name = "产品类型", dictType = "risk_liability_product_type")
    private Integer productType;

    @Excel(name = "豁免类型", dictType = "risk_liability_exempt_type")
    private Integer exemptType;

    @Excel(name = "主附类型", dictType = "risk_liability_risk_type")
    private String riskType;

    @Excel(name = "业务类型", dictType = "risk_liability_business_type")
    private Integer businessType;

    @Excel(name = "再保计算频率", dictType = "risk_liability_rs_calc_frequency")
    private Integer rsCalcFrequency;

    @Excel(name = "税率")
    private BigDecimal taxRate;

    @Excel(name = "再保合同类型", dictType = "risk_liability_rs_contract_type")
    private Integer rsContractType;

    @Excel(name = "产品长短险标识", dictType = "risk_liability_period_flag")
    private Integer periodFlag;

    @Excel(name = "免赔类型", dictType = "risk_liability_deductible_type")
    private Integer deductibleType;

    @Excel(name = "理赔通知限额")
    private Integer claimNotifyLimit;

    @Excel(name = "理赔参与限额")
    private Integer claimInvolvedLimit;

    @Excel(name = "理赔次数")
    private Integer claimCount;

    @Excel(name = "是否主责任", dictType = "sys_yes_no")
    private String mainDuty;

    @Excel(name = "状态", dictType = "risk_liability_status")
    private Integer status;

}
