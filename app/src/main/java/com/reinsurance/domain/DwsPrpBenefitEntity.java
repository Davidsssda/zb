package com.reinsurance.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保生存金信息对象 t_dws_prp_benefit
 *
 * @author admin
 * @date 2025-07-07
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsPrpBenefitEntity extends PrpBaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 自增主键 */
    @JsonProperty("Id")
    private Long Id;

    /** 交易编码 */
    @JsonProperty("TransactionNo")
    private String TransactionNo;

    /** 保险机构代码（唯一固定值：000166） */
    @JsonProperty("CompanyCode")
    private String CompanyCode;

    /** 团体保单号 */
    @JsonProperty("GrpPolicyNo")
    private String GrpPolicyNo;

    /** 团个性质（01=个险,02=团险,99=其他） */
    @JsonProperty("GPFlag")
    private String GPFlag;

    /** 个人保单号 */
    @JsonProperty("PolicyNo")
    private String PolicyNo;

    /** 个单保险险种号码 */
    @JsonProperty("ProductNo")
    private String ProductNo;

    /** 保单年度 */
    @JsonProperty("PolYear")
    private Integer PolYear;

    /** 产品编码 */
    @JsonProperty("ProductCode")
    private String ProductCode;

    /** 责任代码 */
    @JsonProperty("LiabilityCode")
    private String LiabilityCode;

    /** 责任名称 */
    @JsonProperty("LiabilityName")
    private String LiabilityName;

    /** 给付责任代码 */
    @JsonProperty("GetLiabilityCode")
    private String GetLiabilityCode;

    /** 给付责任名称 */
    @JsonProperty("GetLiabilityName")
    private String GetLiabilityName;

    /** 保险期限类型 */
    @JsonProperty("TermType")
    private String TermType;

    /** 领取序号 */
    @JsonProperty("WDNo")
    private String WDNo;

    /** 被保人客户号 */
    @JsonProperty("InsuredNo")
    private String InsuredNo;

    /** 被保人姓名 */
    @JsonProperty("InsuredName")
    private String InsuredName;

    /** 被保人性别 */
    @JsonProperty("InsuredSex")
    private String InsuredSex;

    /** 被保人证件类型 */
    @JsonProperty("InsuredCertType")
    private String InsuredCertType;

    /** 被保人证件编码 */
    @JsonProperty("InsuredCertNo")
    private String InsuredCertNo;

    /** 职业代码 */
    @JsonProperty("OccupationType")
    private String OccupationType;

    /** 投保年龄 */
    @JsonProperty("AppntAge")
    private Integer AppntAge;

    /** 当前年龄 */
    @JsonProperty("PreAge")
    private Integer PreAge;

    /** 给付日期 */
    @JsonProperty("BenefitDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date BenefitDate;

    /** 分出标记（0=未达到溢额线保单,1=分出保单） */
    @JsonProperty("SaparateFlag")
    private String SaparateFlag;

    /** 生存金类型 */
    @JsonProperty("BenefitClass")
    private String BenefitClass;

    /** 生存金领取金额 */
    @JsonProperty("BenefitAmount")
    private BigDecimal BenefitAmount;

    /** 到账日期 */
    @JsonProperty("EnterAccDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date EnterAccDate;

    /** 再保险合同号码 */
    @JsonProperty("ReInsuranceContNo")
    private String ReInsuranceContNo;

    /** 再保险公司代码 */
    @JsonProperty("ReinsurerCode")
    private String ReinsurerCode;

    /** 再保险公司名称 */
    @JsonProperty("ReinsurerName")
    private String ReinsurerName;

    /** 分保方式（1=溢额,2=成数,3=成数溢额混合,4=超赔） */
    @JsonProperty("ReinsurMode")
    private String ReinsurMode;

    /** 摊回金额 */
    @JsonProperty("BackBenefitAmount")
    private BigDecimal BackBenefitAmount;

    /** 摊回日期 */
    @JsonProperty("BackDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date BackDate;

    /** 货币代码 */
    @JsonProperty("Currency")
    private String Currency;

    /** 分保计算日期 */
    @JsonProperty("ReComputationsDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date ReComputationsDate;

    /** 账单归属日期 */
    @JsonProperty("AccountGetDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date AccountGetDate;

    /** 所属账单流水号 */
    @JsonProperty("AccTransNo")
    private String AccTransNo;

    /** 数据来源（0=系统,1=人工） */
    @JsonProperty("DataSource")
    private Integer DataSource;

    /** 推送状态（0=未推送,1=已推送） */
    @JsonProperty("PushStatus")
    private Integer PushStatus;

    /** 推送日期 */
    @JsonProperty("PushDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date PushDate;

    /** 推送人 */
    @JsonProperty("PushBy")
    private String PushBy;

    /** 备注 */
    @JsonProperty("Remark")
    private String Remark;

    /** 是否删除(0=未删除,1=已删除) */
    @JsonProperty("IsDel")
    private Integer IsDel;

}
