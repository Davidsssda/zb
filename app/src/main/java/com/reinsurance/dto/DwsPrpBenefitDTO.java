package com.reinsurance.dto;

import java.util.Date;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.annotation.Excel.Type;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;

/**
 * 再保生存金信息对象
 *
 * @author admin
 * @date 2025-07-07
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsPrpBenefitDTO extends PrpBaseDTO {
    
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @JsonProperty("Id")
    private Long Id;

    /** 交易编码 */
    @JsonProperty("TransactionNo")
    @Excel(name = "交易编码", type=Type.EXPORT)
    @Size(max = 28, message = "交易编码长度不能超过28个字符")
    private String TransactionNo;

    /** 保险机构代码（唯一固定值：000166） */
    @JsonProperty("CompanyCode")
    @Excel(name = "保险机构代码")
    @NotBlank(message = "保险机构代码不能为空")
    @Size(max = 6, message = "保险机构代码长度不能超过6个字符")
    private String CompanyCode;

    /** 团体保单号 */
    @JsonProperty("GrpPolicyNo")
    @Excel(name = "团体保单号")
    @Size(max = 50, message = "团体保单号长度不能超过50个字符")
    private String GrpPolicyNo;

    /** 团个性质（01=个险,02=团险,99=其他） */
    @JsonProperty("GPFlag")
    @Excel(name = "团个性质", dictType = "prp_gp_flag")
    @NotBlank(message = "团个性质不能为空")
    @Size(max = 2, message = "团个性质长度不能超过2个字符")
    private String GPFlag;

    /** 个人保单号 */
    @JsonProperty("PolicyNo")
    @Excel(name = "个人保单号")
    @NotBlank(message = "个人保单号不能为空")
    @Size(max = 50, message = "个人保单号长度不能超过50个字符")
    private String PolicyNo;

    /** 个单保险险种号码 */
    @JsonProperty("ProductNo")
    @Excel(name = "个单保险险种号码")
    @NotBlank(message = "个单保险险种号码不能为空")
    @Size(max = 50, message = "个单保险险种号码长度不能超过50个字符")
    private String ProductNo;

    /** 保单年度 */
    @JsonProperty("PolYear")
    @Excel(name = "保单年度")
    @NotNull(message = "保单年度不能为空")
    @Min(value = 1, message = "保单年度最小值为1")
    private Integer PolYear;

    /** 产品编码 */
    @JsonProperty("ProductCode")
    @Excel(name = "产品编码")
    @NotBlank(message = "产品编码不能为空")
    @Size(max = 50, message = "产品编码长度不能超过50个字符")
    private String ProductCode;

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
    @Size(max = 200, message = "责任名称长度不能超过200个字符")
    private String LiabilityName;

    /** 给付责任代码 */
    @JsonProperty("GetLiabilityCode")
    @Excel(name = "给付责任代码")
    @NotBlank(message = "给付责任代码不能为空")
    @Size(max = 50, message = "给付责任代码长度不能超过50个字符")
    private String GetLiabilityCode;

    /** 给付责任名称 */
    @JsonProperty("GetLiabilityName")
    @Excel(name = "给付责任名称")
    @NotBlank(message = "给付责任名称不能为空")
    @Size(max = 200, message = "给付责任名称长度不能超过200个字符")
    private String GetLiabilityName;

    /** 保险期限类型 */
    @JsonProperty("TermType")
    @Excel(name = "保险期限类型", dictType = "prp_term_type")
    @NotBlank(message = "保险期限类型不能为空")
    @Size(max = 2, message = "保险期限类型长度不能超过2个字符")
    private String TermType;

    /** 领取序号 */
    @JsonProperty("WDNo")
    @Excel(name = "领取序号")
    @NotBlank(message = "领取序号不能为空")
    @Size(max = 50, message = "领取序号长度不能超过50个字符")
    private String WDNo;

    /** 被保人客户号 */
    @JsonProperty("InsuredNo")
    @Excel(name = "被保人客户号")
    @NotBlank(message = "被保人客户号不能为空")
    @Size(max = 50, message = "被保人客户号长度不能超过50个字符")
    private String InsuredNo;

    /** 被保人姓名 */
    @JsonProperty("InsuredName")
    @Excel(name = "被保人姓名")
    @NotBlank(message = "被保人姓名不能为空")
    @Size(max = 500, message = "被保人姓名长度不能超过500个字符")
    private String InsuredName;

    /** 被保人性别 */
    @JsonProperty("InsuredSex")
    @Excel(name = "被保人性别", dictType = "sys_user_sex")
    @NotBlank(message = "被保人性别不能为空")
    @Size(max = 1, message = "被保人性别长度不能超过1个字符")
    private String InsuredSex;

    /** 被保人证件类型 */
    @JsonProperty("InsuredCertType")
    @Excel(name = "被保人证件类型", dictType = "appnt_insured_id_type")
    @NotBlank(message = "被保人证件类型不能为空")
    @Size(max = 3, message = "被保人证件类型长度不能超过3个字符")
    private String InsuredCertType;

    /** 被保人证件编码 */
    @JsonProperty("InsuredCertNo")
    @Excel(name = "被保人证件编码")
    @NotBlank(message = "被保人证件编码不能为空")
    @Size(max = 50, message = "被保人证件编码长度不能超过50个字符")
    private String InsuredCertNo;

    /** 职业代码 */
    @JsonProperty("OccupationType")
    @Excel(name = "职业代码")
    @NotBlank(message = "职业代码不能为空")
    @Size(max = 7, message = "职业代码长度不能超过7个字符")
    private String OccupationType;

    /** 投保年龄 */
    @JsonProperty("AppntAge")
    @Excel(name = "投保年龄")
    @NotNull(message = "投保年龄不能为空")
    @Min(value = 0, message = "投保年龄最小值为0")
    @Max(value = 150, message = "投保年龄最大值为150")
    private Integer AppntAge;

    /** 当前年龄 */
    @JsonProperty("PreAge")
    @Excel(name = "当前年龄")
    @NotNull(message = "当前年龄不能为空")
    @Min(value = 0, message = "当前年龄最小值为0")
    @Max(value = 150, message = "当前年龄最大值为150")
    private Integer PreAge;

    /** 给付日期 */
    @JsonProperty("BenefitDate")
    @Excel(name = "给付日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "给付日期不能为空")
    private Date BenefitDate;

    /** 分出标记（0=未达到溢额线保单,1=分出保单） */
    @JsonProperty("SaparateFlag")
    @Excel(name = "分出标记", dictType = "prp_saparate_flag")
    @NotBlank(message = "分出标记不能为空")
    @Size(max = 1, message = "分出标记长度不能超过1个字符")
    private String SaparateFlag;

    /** 生存金类型 */
    @JsonProperty("BenefitClass")
    @Excel(name = "生存金类型", dictType = "prp_benefit_class")
    @NotBlank(message = "生存金类型不能为空")
    @Size(max = 2, message = "生存金类型长度不能超过2个字符")
    private String BenefitClass;

    /** 生存金领取金额 */
    @JsonProperty("BenefitAmount")
    @Excel(name = "生存金领取金额")
    @NotNull(message = "生存金领取金额不能为空")
    @DecimalMin(value = "0", message = "生存金领取金额不能小于0")
    private BigDecimal BenefitAmount;

    /** 到账日期 */
    @JsonProperty("EnterAccDate")
    @Excel(name = "到账日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "到账日期不能为空")
    private Date EnterAccDate;

    /** 再保险合同号码 */
    @JsonProperty("ReInsuranceContNo")
    @Excel(name = "再保险合同号码")
    @NotBlank(message = "再保险合同号码不能为空")
    @Size(max = 50, message = "再保险合同号码长度不能超过50个字符")
    private String ReInsuranceContNo;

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

    /** 分保方式（1=溢额,2=成数,3=成数溢额混合,4=超赔） */
    @JsonProperty("ReinsurMode")
    @Excel(name = "分保方式", dictType = "prp_reinsu_mode")
    @NotBlank(message = "分保方式不能为空")
    @Size(max = 1, message = "分保方式长度不能超过1个字符")
    private String ReinsurMode;

    /** 摊回金额 */
    @JsonProperty("BackBenefitAmount")
    @Excel(name = "摊回金额")
    @NotNull(message = "摊回金额不能为空")
    @DecimalMin(value = "0", message = "摊回金额不能小于0")
    private BigDecimal BackBenefitAmount;

    /** 摊回日期 */
    @JsonProperty("BackDate")
    @Excel(name = "摊回日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "摊回日期不能为空")
    private Date BackDate;

    /** 货币代码 */
    @JsonProperty("Currency")
    @Excel(name = "货币代码")
    @NotBlank(message = "货币代码不能为空")
    @Size(max = 3, message = "货币代码长度不能超过3个字符")
    private String Currency;

    /** 分保计算日期 */
    @JsonProperty("ReComputationsDate")
    @Excel(name = "分保计算日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "分保计算日期不能为空")
    private Date ReComputationsDate;

    /** 账单归属日期 */
    @JsonProperty("AccountGetDate")
    @Excel(name = "账单归属日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "账单归属日期不能为空")
    private Date AccountGetDate;

    /** 所属账单流水号 */
    @JsonProperty("AccTransNo")
    @Excel(name = "所属账单流水号", type=Type.EXPORT)
    @NotBlank(message = "所属账单流水号不能为空")
    @Size(max = 64, message = "所属账单流水号长度不能超过64个字符")
    private String AccTransNo;

    /** 数据来源（0=系统,1=人工） */
    @JsonProperty("DataSource")
    @Excel(name = "数据来源", type=Type.EXPORT, dictType = "prp_data_source")
    @NotNull(message = "数据来源不能为空")
    private Integer DataSource;

    /** 推送状态（0=未推送,1=已推送） */
    @JsonProperty("PushStatus")
    @Excel(name = "推送状态", type=Type.EXPORT, dictType = "prp_push_status")
    @NotNull(message = "推送状态不能为空")
    private Integer PushStatus;

    /** 推送日期 */
    @JsonProperty("PushDate")
    @Excel(name = "推送日期", type=Type.EXPORT, width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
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

}
