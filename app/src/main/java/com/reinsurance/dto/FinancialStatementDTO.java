package com.reinsurance.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FinancialStatementDTO {

    /** 机构编码 */
    private String orgCode;

    /** 险种编码 */
    private String riskCode;

    /** 险种名称 */
    private String riskName;

    /** 应付在保费 */
    private BigDecimal repremiumPayable;

    /** 再保佣金 */
    private BigDecimal cedeoutCommission;

    /** 摊回理赔金 */
    private BigDecimal returnClaimAmount;

    /** 摊回满期金 */
    private BigDecimal returnExpiredGold;

}
