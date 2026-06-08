package com.reinsurance.dto;

import java.math.BigDecimal;
import java.util.Date;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保结算账单对象
 *
 * @author admin
 * @date 2025-03-05
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsReinsuSettleBillDTO extends BaseDTO {
    
	private static final long serialVersionUID = 6021608611368930114L;

	/** 主键自增 */
    private Long id;

    /** 账单号 */
    @Excel(name = "账单号")
    private String billNo;

    /** 再保公司编码 */
    @Excel(name = "再保公司编码")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Add.class}, message = "再保公司编码不能为空")
    private String companyCode;

    /** 再保公司名称 */
    @Excel(name = "再保公司名称")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Add.class}, message = "再保公司名称不能为空")
    private String companyName;

    /** 原始合同编码 */
    @Excel(name = "原始合同编码")
    private String contractCode;

    /** 原始合同名称 */
    @Excel(name = "原始合同名称")
    private String contractName;

    /** 账单起始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "业务起始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Add.class}, message = "业务起始日期不能为空")
    private Date accountStartDate;

    /** 账单截止日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "业务截止日期", width = 30, dateFormat = "yyyy-MM-dd")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Add.class}, message = "业务截止日期不能为空")
    private Date accountEndDate;
    
    /**实际账单起始日期*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualStartDate;
    
    /**实际账单截止日期*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualEndDate;

    /** 结算流水号 */
    @Excel(name = "交易流水编号")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Update.class}, message = "交易流水编号不能为空")
    private String settleTradeNo;
    
    /** 结算日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结算日期", width = 30, dateFormat = "yyyy-MM-dd")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Update.class}, message = "结算日期不能为空")
    private Date settleDate;
    
    /**资金交易流水号*/
    @Excel(name = "资金交易流水号")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Update.class}, message = "资金交易流水号不能为空")
    private String fundTradeNo;
    
    /**记账凭证号*/
    @Excel(name = "记账凭证号")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Update.class}, message = "记账凭证号不能为空")
    private String accVoucherNo;
    
    /**凭证记账日期*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "记账日期", width = 30, dateFormat = "yyyy-MM-dd")
    @NotNull(groups = {DwsReinsuSettleBillDTO.Update.class}, message = "记账日期不能为空")
    private Date accVoucherDate;
    
    /** 结算汇率 */
    @Excel(name = "结算汇率")
    private BigDecimal exchangeRate;

    /** 贷币代码 */
    @Excel(name = "贷币代码")
    private String currency;

    /** 确认状态(0=未确认, 1=已确认) */
    @Excel(name = "确认状态(0=未确认, 1=已确认)")
    private Integer confirmStatus;

    /** 确认日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "确认日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date confirmDate;

    /** 确认人 */
    @Excel(name = "确认人")
    private String confirmer;

    /** 是否删除(0=未删除,1=已删除) */
    @Excel(name = "是否删除(0=未删除,1=已删除)")
    private Integer isDel;


    public interface Update {
    }
    public interface Add {
    }
}
