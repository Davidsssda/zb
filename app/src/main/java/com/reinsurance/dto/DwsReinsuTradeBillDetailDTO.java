package com.reinsurance.dto;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 账单查询结果对象
 * @author wzcking
 * @date 2024-05-29 11:03:12
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsReinsuTradeBillDetailDTO extends BaseDTO {
	
	private static final long serialVersionUID = -3425624736864908539L;

	/** 主键自增 */
	@Excel(name = "数据编码", sort = 1)
    private Long id;
    
	/** 再保公司编码 */
    @Excel(name = "再保公司编码", sort = 2)
    private String companyCode;

    @Excel(name = "再保公司名称", sort = 3)
    private String companyName;
    
    /** 所属账期 */
    @Excel(name = "所属账期", sort = 4)
    private Integer accountPeriod;
    
    /** 个单合同号码 */
    @Excel(name = "保单号", sort = 5)
    private String contNo;
    
    /** 险种编码 */
    @Excel(name = "险种编码", sort = 7)
    private String riskCode;

    /** 险种名称 */
    @Excel(name = "险种名称", sort = 8)
    private String riskName;
    
    /** 再保责任编码 */
    @Excel(name = "再保责任编码", sort = 9)
    private String liabilityCode;

    /** 再保责任名称 */
    @Excel(name = "再保责任名称", sort = 10)
    private String liabilityName;
    
    /** 保单类型(1=个险,2=团险) */
    private Integer contType;
    
    /** 业务类型(0=新单,1=续期,2=保全,3=理赔,4=满期,5=保单失效) */
    @Excel(name = "业务类型", readConverterExp = "0=新单,1=续期,2=保全,3=理赔,4=满期,5=终止", sort = 11)
    private Integer busiType;

    /** 基础分保费 */
    @Excel(name = "基础分保费", sort = 12)
    private BigDecimal cedeoutPremium;
    
    /** 加费分保费 */
    @Excel(name = "加费分保费", sort = 13)
    private BigDecimal cedeoutAddPremium;
    
    /**分出总再保费*/
    private BigDecimal cedeoutTotalPremium;
    
    /** 分保佣金 */
    @Excel(name = "分保佣金", sort = 14)
    private BigDecimal cedeoutCommission;
    
    /** 退回分保费 */
    @Excel(name = "退回分保费", sort = 15)
    private BigDecimal returnPremium;

    /** 退回次标再保费 */
    @Excel(name = "退回次标再保费", sort = 16)
    private BigDecimal returnCbPremium;
    
    /**退回总再保费*/
    private BigDecimal returnTotalPremium;
    
    /** 退还佣金 */
    @Excel(name = "退还佣金", sort = 17)
    private BigDecimal returnCommission;
    
    /** 摊回理赔金 */
    @Excel(name = "摊回理赔金", sort = 18)
    private BigDecimal returnClaimAmount;

    /** 摊回满期金 */
    @Excel(name = "摊回满期金", sort = 19)
    private BigDecimal returnExpiredGold;
    
    /** 账单日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "账单日期", width = 30, dateFormat = "yyyy-MM-dd", sort = 20)
    private Date accountDate;
    
    /**账单确认状态(0=未确认, 1=已确认)*/
    @Excel(name = "确认状态", readConverterExp = "0=未确认,1=已确认", sort = 21)
    private Integer billConfirmStatus;
    
    /**账单确认日期*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "操作日期", width = 30, dateFormat = "yyyy-MM-dd", sort = 22)
    private Date billConfirmDate;
    
    /**账单确认人*/
    @Excel(name = "操作人", sort = 23)
    private String billConfirmer;
    
    /**备注*/
    private String remark;
    
    /** 调整原因 */
    @Excel(name = "调整原因", sort = 24)
    private String adjustReason;

    /** 险种号 */
    private String polNo;
    
    /** 被保险人客户号 */
    private String insuredNo;

    /** 被保险人姓名 */
    private String insuredName;
    
    /** 分出保额 */
    private BigDecimal cedeoutAmount;
    
    /** 状态(0=有效,1=无效) */
    private Integer status;
    
    /** 计算状态(0=未计算,1=成功,2=失败,3=忽略) */
    private Integer calcStatus;
    
    /** 调整批次号 */
    private String adjustBatchNo;
    
    /** 是否调整过(0=否,1=是) */
    private Integer adjustStatus;
    
    /** 调整时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date adjustDate;
    
    /** 调整人 */
    private String adjuster;
    
    /** 分出方式（0=溢额,1=成数,2=混合） */
    private Integer cedeoutWay;
    
}
