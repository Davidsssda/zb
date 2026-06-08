package com.reinsurance.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.core.domain.BaseEntity;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.enums.CedeoutEnums;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
public class DwsClaimEntity extends BaseEntity {
	
	private static final long serialVersionUID = 8817369744674088873L;
	
	/** 业务类型(0=新单,1=续期,2=保全,3=理赔,4=满期,5=失效) */
    private Integer busiType = CedeoutEnums.业务类型_理赔.getValue();
    
    /** 数据类型(0=分出,1=摊回) */
    private Integer dataType = CedeoutEnums.数据类型_摊回.getValue();

    /** 保单类型(1=个险,2=团险) */
    private Integer contType = CedeoutEnums.保单类型_个单.getValue();

    /** 提数日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date getDate = DateUtils.getNowDate();

    /** 提数时间 */
    private String getTime = DateUtils.getTime().substring(11);

    /** 所属账期 */
    private Integer accountPeriod = Integer.valueOf(DateUtils.dateTime().substring(0, 6));

    /** 账单日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date accountDate = DateUtils.getNowDate();
    
    /**唯一键*/
    private String uniqueKey;
    
    /** 个单合同号码 */
    private String contNo;

    /** 险种号 */
    private String polNo;
    
    /** 被保险人号 */
    private String insuredNo;

    /** 险种编码 */
    private String riskCode;
    
    /** 险种名称 */
    private String riskName;
    
    /** 主附险标识(M=主险,S=附加险) */
    private String subRiskFlag;

    /** 一年期险种标志(L=长险,M=一年期险,S=极短期险) */
    private String riskPeriod;

    /** 核心责任编码 */
    private String dutyCode;

    /** 核心责任名称 */
    private String dutyName;
    
    /** 给付责任编码 */
    private String getDutyCode;

    /** 给付责任名称 */
    private String getDutyName;
    
    /**再保责任编码*/
    private String liabilityCode;
    
    /**再保责任名称*/
    private String liabilityName;
    
    /**最大理赔次数*/
    private Integer clmCountLimit;
    
    /** 业务发生日(clmCaseEndDate) */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date busiOccurDate;
    
    /** 业务发生时间(busiOccurDate + clmMakeTime) */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date busiOccurTime;
    
    /** 赔案号 */
    private String clmNo;
    
    /** 赔案号 */
    private String clmRgtNo;
    
    /** 赔案号 */
    private String clmCaseNo;
    
    /** 案件状态(10=报案,20=立案,30=审核,35=预付,40=审批,50=结案,60=完成,70=关闭) */
    private String clmState;

    /** 理算金额 */
    private BigDecimal clmStandpay;
    
    /** 预付金额 */
    private BigDecimal clmBeforepay;
    
    /** 结算金额 */
    private BigDecimal clmBalancepay;

    /** 赔付金额 */
    private BigDecimal clmRealpay;
    
    /** 理赔结论代码(0=正常给付,1=部分给付,2=拒付,3=公司撤案,4=客户撤案) */
    private String clmGiveType;
    
    /** 理赔结论名称 */
    private String clmGiveTypeDesc;
    
    /** 事故发生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmAccidentDate;

    /** 出险日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmAccDate;

    /** 报案日 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmRptDate;

    /** 立案日 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmRgtDate;

    /** 结案日 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmCaseEndDate;

    /** 赔款给付日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmEnterAccDate;

    /** 调查费 */
    private BigDecimal clmFeeSum;
    
    /** 出险原因代码(1=意外,2=疾病,9=其它) */
    private String clmAccidentReason;
    
    /** 出险结果1 */
    private String clmAccresult1;
    
    /** 出险结果2 */
    private String clmAccresult2;
    
    /** 出险结果1名称 */
    private String clmAccresult1Name;
    
    /** 出险结果2名称 */
    private String clmAccresult2Name;

    /**  */
    private String clmFeeFinaType;
    
    /** 伤残程度编码 */
    private String clmDefoType;
    
    /** 伤残等级编码 */
    private String clmDefoGrade;

    /** 伤残程度 */
    private String clmDefoName;
    
    /** 伤残等级 */
    private String clmDefoGradeName;
    
    /** 结算业务类型 */
    private String clmFeeType;

    /** 结算业务类型名称 */
    private String clmBalTypeDesc;

    /** 结算业务子类型 */
    private String clmSubFeeType;

    /** 结算业务子类型名称 */
    private String clmSubBalTypeDesc;

    /** 医院编码 */
    private String clmHospitalCode;
    
    /** 医院名称 */
    private String clmHospitalName;

    /** 住院日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmInHospitalDate;

    /** 出院日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmOutHospitalDate;

    /** 理赔创建日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date clmMakeDate;

    /** 理赔创建时间 */
    private String clmMakeTime;

}
