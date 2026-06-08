package com.reinsurance.dto;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.annotation.Excel.Type;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;

/**
 * 保单登记再保产品信息对象
 *
 * @author admin
 * @date 2025-06-26
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsPrpProductDTO extends PrpBaseDTO {
    
    private static final long serialVersionUID = 1L;

    /** 自增主键 */
    @JsonProperty("Id")
    private Long Id;

    /** 交易编码 */
    @JsonProperty("TransactionNo")
    @Excel(name = "交易编码", type=Type.EXPORT)
    @NotBlank(message = "交易编码不能为空")
    @Size(max = 28, message = "交易编码长度不能超过28个字符")
    private String TransactionNo;

    /** 保险机构代码（唯一固定值：000166） */
    @JsonProperty("CompanyCode")
    @Excel(name = "保险机构代码")
    @NotBlank(message = "保险机构代码不能为空")
    @Size(max = 6, message = "保险机构代码长度不能超过6个字符")
    private String CompanyCode;

    /** 再保险合同号码 */
    @JsonProperty("ReInsuranceContNo")
    @Excel(name = "再保险合同号码")
    @NotBlank(message = "再保险合同号码不能为空")
    @Size(max = 100, message = "再保险合同号码长度不能超过100个字符")
    private String ReInsuranceContNo;

    /** 再保险合同名称 */
    @JsonProperty("ReInsuranceContName")
    @Excel(name = "再保险合同名称")
    @NotBlank(message = "再保险合同名称不能为空")
    @Size(max = 500, message = "再保险合同名称长度不能超过500个字符")
    private String ReInsuranceContName;

    /** 再保险合同简称 */
    @JsonProperty("ReInsuranceContTitle")
    @Excel(name = "再保险合同简称")
    @NotBlank(message = "再保险合同简称不能为空")
    @Size(max = 500, message = "再保险合同简称长度不能超过500个字符")
    private String ReInsuranceContTitle;

    /** 再保险附约主合同号 */
    @JsonProperty("MainReInsuranceContNo")
    @Excel(name = "再保险附约主合同号")
    @NotBlank(message = "再保险附约主合同号不能为空")
    @Size(max = 50, message = "再保险附约主合同号长度不能超过50个字符")
    private String MainReInsuranceContNo;

    /** 合同附约类型（1=主合同,2=附约） */
    @JsonProperty("ContOrAmendmentType")
    @Excel(name = "合同附约类型", dictType = "prp_contract_type")
    @NotBlank(message = "合同附约类型不能为空")
    @Size(max = 1, message = "合同附约类型长度不能超过1个字符")
    private String ContOrAmendmentType;

    /** 产品编码 */
    @JsonProperty("ProductCode")
    @Excel(name = "产品编码")
    @NotBlank(message = "产品编码不能为空")
    @Size(max = 50, message = "产品编码长度不能超过50个字符")
    private String ProductCode;

    /** 产品名称 */
    @JsonProperty("ProductName")
    @Excel(name = "产品名称")
    @NotBlank(message = "产品名称不能为空")
    @Size(max = 500, message = "产品名称长度不能超过500个字符")
    private String ProductName;

    /** 团个性质（01=个险,02=团险,99=其他） */
    @JsonProperty("GPFlag")
    @Excel(name = "团个性质", dictType = "prp_gp_flag")
    @NotBlank(message = "团个性质不能为空")
    @Size(max = 2, message = "团个性质长度不能超过2个字符")
    private String GPFlag;

    /** 险类代码 */
    @JsonProperty("ProductType")
    @Excel(name = "险类代码", dictType = "regulator_product_type")
    @NotBlank(message = "险类代码不能为空")
    @Size(max = 5, message = "险类代码长度不能超过5个字符")
    private String ProductType;

    /** 责任代码 */
    @JsonProperty("LiabilityCode")
    @Excel(name = "责任代码")
    @NotBlank(message = "责任代码不能为空")
    @Size(max = 50, message = "责任代码长度不能超过50个字符")
    private String LiabilityCode;

    /** 责任名称 */
    @JsonProperty("LiabilityName")
    @Excel(name = "责任名称")
    @NotBlank(message = "责任名称不能为空")
    @Size(max = 50, message = "责任名称长度不能超过50个字符")
    private String LiabilityName;

    /** 再保险公司代码 */
    @JsonProperty("ReinsurerCode")
    @Excel(name = "再保险公司代码")
    @NotBlank(message = "再保险公司代码不能为空")
    @Size(max = 100, message = "再保险公司代码长度不能超过100个字符")
    private String ReinsurerCode;

    /** 再保险公司名称 */
    @JsonProperty("ReinsurerName")
    @Excel(name = "再保险公司名称")
    @NotBlank(message = "再保险公司名称不能为空")
    @Size(max = 500, message = "再保险公司名称长度不能超过500个字符")
    private String ReinsurerName;

    /** 再保人参与份额比例 */
    @JsonProperty("ReinsuranceShare")
    @Excel(name = "再保人参与份额比例")
    @DecimalMin(value = "0", message = "自留额不能小于0")
    private BigDecimal ReinsuranceShare;

    /** 分保方式（1=溢额,2=成数,3=成数溢额混合,4=超赔） */
    @JsonProperty("ReinsurMode")
    @Excel(name = "分保方式", dictType = "prp_reinsu_mode")
    @NotBlank(message = "分保方式不能为空")
    @Size(max = 1, message = "分保方式长度不能超过1个字符")
    private String ReinsurMode;

    /** 再保类型（01=事故超赔,02=修正共保方式,03=共保方式,04=风险保费方式,05=赔付率超赔,06=损失终止,07=险位超赔） */
    @JsonProperty("ReInsuranceType")
    @Excel(name = "再保类型", dictType = "prp_reinsu_class")
    @NotBlank(message = "再保类型不能为空")
    @Size(max = 2, message = "再保类型长度不能超过2个字符")
    private String ReInsuranceType;

    /** 保险期限类型（10=长期险,11=定期(年),12=定期(岁),13=定期(两可),14=终身,20=短期险,21=短期,22=极短期,30=主险缴费期,90=未知） */
    @JsonProperty("TermType")
    @Excel(name = "保险期限类型", dictType = "prp_term_type")
    @NotBlank(message = "保险期限类型不能为空")
    @Size(max = 2, message = "保险期限类型长度不能超过2个字符")
    private String TermType;

    /** 自留额 */
    @JsonProperty("RetentionAmount")
    @Excel(name = "自留额")
    @NotNull(message = "自留额不能为空")
    @DecimalMin(value = "0", message = "自留额不能小于0")
    private BigDecimal RetentionAmount;

    /** 自留比例 */
    @JsonProperty("RetentionPercentage")
    @Excel(name = "自留比例")
    @NotNull(message = "自留比例不能为空")
    @DecimalMin(value = "0", message = "自留比例不能小于0")
    private BigDecimal RetentionPercentage;

    /** 分保比例 */
    @JsonProperty("QuotaSharePercentage")
    @Excel(name = "分保比例")
    @NotNull(message = "分保比例不能为空")
    @DecimalMin(value = "0", message = "分保比例不能小于0")
    private BigDecimal QuotaSharePercentage;

    /** 所属年份 */
    @JsonProperty("ReportYear")
    @Excel(name = "所属年份")
    @NotNull(message = "所属年份不能为空")
    private Integer ReportYear;

    /** 所属月份 */
    @JsonProperty("ReportMonth")
    @Excel(name = "所属月份")
    @NotNull(message = "所属月份不能为空")
    @Min(value = 1, message = "所属月份最小值为1")
    @Max(value = 12, message = "所属月份最大值为12")
    private Integer ReportMonth;

    /** 所属账期 */
    @JsonProperty("AccountPeriod")
    @Excel(name = "所属账期", type=Type.EXPORT)
    @NotBlank(message = "所属账期不能为空")
    @Size(max = 64, message = "所属账期长度不能超过64个字符")
    private String AccountPeriod;

    /** 数据来源（0=系统,1=人工） */
    @JsonProperty("DataSource")
    @Excel(name = "数据来源", type=Type.EXPORT, dictType = "regulator_report_data_source")
    @NotNull(message = "数据来源不能为空")
    private Integer DataSource;

    /** 推送状态（0=未推送,1=已推送） */
    @JsonProperty("PushStatus")
    @Excel(name = "推送状态", type=Type.EXPORT, dictType = "regulator_report_push_status")
    @NotNull(message = "推送状态不能为空")
    private Integer PushStatus;

    /** 推送日期 */
    @JsonProperty("PushDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "推送日期", type=Type.EXPORT, width = 30, dateFormat = "yyyy-MM-dd")
    private Date PushDate;

    /** 推送人 */
    @JsonProperty("PushBy")
    @Excel(name = "推送人", type=Type.EXPORT)
    @Size(max = 64, message = "推送人长度不能超过64个字符")
    private String PushBy;

    /** 备注 */
    @JsonProperty("Remark")
    @Excel(name = "备注")
    @Size(max = 128, message = "备注长度不能超过128个字符")
    private String Remark;

    /** 是否删除(0=未删除,1=已删除) */
    @JsonProperty("IsDel")
    private Integer IsDel;
}
