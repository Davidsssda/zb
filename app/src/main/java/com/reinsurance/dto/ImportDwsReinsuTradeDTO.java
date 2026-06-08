package com.reinsurance.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.core.domain.BaseDTO;
import com.reinsurance.enums.CedeoutEnums;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 再保分出摊回明细对象 t_dws_reinsu_trade
 *
 * @author admin
 * @date 2024-04-18
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ImportDwsReinsuTradeDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;
    
    /** 批次号 */
    private String batchNo;

    /** 业务类型(0=新单,1=续期,2=保全,3=理赔,4=满期,5=保单失效) */
    @ExcelProperty(value = "业务类型")
    private Integer busiType;

    /** 数据类型(0=分出,1=摊回) */
    private Integer dataType = CedeoutEnums.数据类型_分出.getValue();

    /** 保单类型(1=个险,2=团险) */
    private Integer contType = CedeoutEnums.保单类型_个单.getValue();
    
    /**数据复制标识（0=源数据,1=复制数据）*/
    private Integer dataCopy = CedeoutEnums.数据_原始.getValue();
    
    /**数据组号（同一张保单、同一被险保人、同一再保责任）分出多家再保公司时的组号*/
    private String dataGroupNo;

    /**业务发生日*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "业务发生日")
    private Date busiOccurDate;

    /** 提数日期 */
    private Date getDate;

    /** 提数时间 */
    private String getTime;

    /** 所属账期 */
    @ExcelProperty(value = "所属账期")
    private Integer accountPeriod;

    /** 账单日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "账单日期")
    private Date accountDate;

    /** 集体合同号码 */
    @ExcelProperty(value = "集体合同号码")
    private String grpContNo;

    /** 个单合同号码 */
    @ExcelProperty(value = "个单合同号码")
    private String contNo;

    /** 险种号 */
    @ExcelProperty(value = "险种号")
    private String polNo;

    /** 主险险种号 */
    @ExcelProperty(value = "主险险种号")
    private String mainPolNo;

    /** 销售渠道编码 */
    @ExcelProperty(value = "销售渠道")
    private String saleChnl;

    /** 销售方式编码 */
    @ExcelProperty(value = "销售方式")
    private String sellType;
    
    /** 销售机构编码 */
    @ExcelProperty(value = "销售机构编码")
    private String saleComCode;
    
    /** 销售机构名称 */
    @ExcelProperty(value = "销售机构名称")
    private String saleComName;
    
    /** 代理机构编码 */
    @ExcelProperty(value = "代理机构编码")
    private String agentComCode;
    
    /** 代理机构名称 */
    @ExcelProperty(value = "代理机构名称")
    private String agentComName;
    
    /** 管理机构编码 */
    @ExcelProperty(value = "管理机构编码")
    private String manageComCode;
    
    /** 管理机构名称 */
    @ExcelProperty(value = "管理机构名称")
    private String manageComName;
    
    /** 签单日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "签单日期")
    private Date signDate;

    /** 签单时间 */
    @ExcelProperty(value = "签单时间")
    private String signTime;

    /** 保单年度 */
    @ExcelProperty(value = "保单年度")
    private Integer contYear;

    /** 保单周年日 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "保单周年日")
    private Date contAnniversary;
    
    /** 上一保单周年日 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date previousContAnniversary;
    
    /** 保单状态(1=有效,4=失效) */
    private Integer contAppFlag;
    
    /** 险种状态(1=有效,4=失效) */
    private Integer riskAppFlag;
    
    /** 险种编码 */
    @ExcelProperty(value = "险种编码")
    private String riskCode;

    /** 险种名称 */
    @ExcelProperty(value = "险种名称")
    private String riskName;

    /** 生效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "生效日期")
    private Date riskValiDate;

    /** 保险终止日 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "终止日期")
    private Date riskEndDate;
    
    /** 主附险标识(M=主险,S=附加险) */
    @ExcelProperty(value = "主附险标识")
    private String subRiskFlag;

    /** 一年期险种标志(L=长险,M=一年期险,S=极短期险) */
    @ExcelProperty(value = "一年期险种标志")
    private String riskPeriod;
    
    /** 险种类别(1=传统险,2=分红险,3=投连险,4=万能险)*/
    @ExcelProperty(value = "险种类别")
    private String riskType3;
    
    /** 保障计划*/
    @ExcelProperty(value = "保障计划")
    private String planCode;
    
    /**风险类型(0=一般体,1=标准体,2=优选体,3=优选+体)*/
    @ExcelProperty(value = "风险类型")
    private String polRiskType;
    
    /** 给付责任编码(多个之间用逗号分隔) */
    @ExcelProperty(value = "给付责任编码")
    private String getDutyCodes;

    /** 给付责任名称(多个之间用逗号分隔) */
    @ExcelProperty(value = "给付责任名称")
    private String getDutyNames;

    /** 再保责任编码 */
    @ExcelProperty(value = "再保责任编码")
    private String liabilityCode;

    /** 再保责任名称 */
    @ExcelProperty(value = "再保责任名称")
    private String liabilityName;

    /** 保险期间 */
    @ExcelProperty(value = "保险期间")
    private Integer insuYear;

    /** 保险期间单位(Y=年, M=月, D=日, A=岁) */
    @ExcelProperty(value = "保险期间单位")
    private String insuYearFlag;

    /** 缴费频率(0=趸交, 1=月交, 2=不定期交, 3=季交, 6=半年交, 12=年交) */
    @ExcelProperty(value = "缴费方式")
    private Integer payIntv;

    /** 缴费期间 */
    @ExcelProperty(value = "缴费期间")
    private Integer payendYear;

    /** 缴费期间单位(Y=年, M=月, D=日, A=岁) */
    @ExcelProperty(value = "缴费期间单位")
    private String payendYearFlag;

    /** 险种是否已豁免(0=未豁免,1=已豁免) */
    @ExcelProperty(value = "险种是否已豁免")
    private Integer riskFreeFlag;

    /** 总缴费期数 */
    @ExcelProperty(value = "总缴费期数")
    private Integer payPeriods;

    /** 已缴费期数 */
    @ExcelProperty(value = "已缴费期数")
    private Integer inPayPeriods;

    /** 未缴费期数 */
    @ExcelProperty(value = "未缴费期数")
    private Integer unPayPeriods;
    
    /** 应收未缴保费（未缴期数*单次保费） */
    @ExcelProperty(value = "应收未缴保费")
    private BigDecimal unPayPremium;

    /** 保额 */
    @ExcelProperty(value = "保额")
    private BigDecimal amount;

    /** 基础保费 */
    @ExcelProperty(value = "基础保费")
    private BigDecimal basePremium;

    /** 加费评点 */
    @ExcelProperty(value = "加费评点")
    private BigDecimal addScale;
    
    /** 加费 */
    @ExcelProperty(value = "加费")
    private BigDecimal addPremium;

    /** 总保费 */
    @ExcelProperty(value = "总保费")
    private BigDecimal totalPremium;
    
    /** 保费交至日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "保费交至日期")
    private Date payToDate;

    /** 交费终止日 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "交费终止日")
    private Date payEndDate;

    /** 累交保费 */
    @ExcelProperty(value = "累交保费")
    private BigDecimal sumPayMoney;

    /** 累计追加保费 */
    @ExcelProperty(value = "累计追加保费")
    private BigDecimal sumAddMoney;

    /** 累计领取金额 */
    @ExcelProperty(value = "累计领取金额")
    private BigDecimal sumGetMoney;

    /** 现金价值 */
    @ExcelProperty(value = "现金价值")
    private BigDecimal cashValue;

    /** 账户价值 */
    @ExcelProperty(value = "账户价值")
    private BigDecimal insuaccValue;

    /** 投保人客户号 */
    @ExcelProperty(value = "投保人客户号")
    private String appntNo;

    /** 投保人姓名 */
    @ExcelProperty(value = "投保人姓名")
    private String appntName;

    /** 投保人证件类型 */
    @ExcelProperty(value = "投保人证件类型")
    private String appntIdType;

    /** 投保人证件号码 */
    @ExcelProperty(value = "投保人证件号码")
    private String appntIdNo;

    /** 投保人性别(0=男,1=女) */
    @ExcelProperty(value = "投保人性别")
    private Integer appntSex;

    /** 投保人出生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "投保人出生日期")
    private Date appntBirthday;

    /** 投保人职业等级 */
    @ExcelProperty(value = "投保人职业等级")
    private String appntOccType;

    /** 投保人职业代码 */
    @ExcelProperty(value = "投保人职业代码")
    private String appntOccCode;

    /** 被保险人客户号 */
    @ExcelProperty(value = "被保险人客户号")
    private String insuredNo;

    /** 被保险人姓名 */
    @ExcelProperty(value = "被保险人姓名")
    private String insuredName;

    /** 被保险人证件类型 */
    @ExcelProperty(value = "被保险人证件类型")
    private String insuredIdType;

    /** 被保险人证件号码 */
    @ExcelProperty(value = "被保险人证件号码")
    private String insuredIdNo;

    /** 被保险人性别(0=男,1=女) */
    @ExcelProperty(value = "被保险人性别")
    private Integer insuredSex;

    /** 被保险人出生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ExcelProperty(value = "被保险人出生日期")
    private Date insuredBirthday;

    /** 被保险人职业等级 */
    @ExcelProperty(value = "被保险人职业等级")
    private String insuredOccType;

    /** 被保险人职业代码 */
    @ExcelProperty(value = "被保险人职业代码")
    private String insuredOccCode;

    /** 被保险人健康状况(4=次标体, 9=标体) */
    @ExcelProperty(value = "被保险人健康状况")
    private Integer insuredPassFlag;

    /** 被保险人投保年龄 */
    @ExcelProperty(value = "被保险人投保年龄")
    private Integer insuredAppAge;

    /** 再保缴费方式(12=年交) */
    @ExcelProperty(value = "再保缴费方式")
    private Integer rsPayIntv;

    /** 分出计算状态(0=未计算,1=成功,2=失败,3=忽略) */
    private Integer calcStatus;

    /** 分出计算方式(0=自动,1=手动) */
    private Integer calcType = CedeoutEnums.执行方式_手动.getValue();

    /** 是否临分(0=否,1=是) */
    @ExcelProperty(value = "是否临分")
    private Integer cedeoutType;

    /** 分出次数 */
    private Integer cedeoutCount = BigDecimal.ONE.intValue();
    
    /** 再保公司编码 */
    @ExcelProperty(value = "再保公司编码")
    private String companyCode;

    @ExcelProperty(value = "再保公司名称")
    private String companyName;
    
    /**再保合约号*/
    @ExcelProperty(value = "原合约编码")
    private String contractCode;
    
    /**再保主合约号*/
    @ExcelProperty(value = "原主约编码")
    private String mainContractCode;
    
    /**再保合约名称*/
    @ExcelProperty(value = "原合约名称")
    private String contractName;
    
    /**再保主合约名称*/
    @ExcelProperty(value = "原主约名称")
    private String mainContractName;

    /** 分出模式（0=净保费,1=毛保费） */
    @ExcelProperty(value = "分出模式")
    private Integer cedeoutMode;

    /** 分出方式（0=溢额,1=成数,2=混合） */
    @ExcelProperty(value = "分保方式")
    private Integer cedeoutWay;
    
    /** 累计风险保额方式（0=不累计,1=责任层累计,2=险种层累计） */
    @ExcelProperty(value = "累计风险保额方式")
    private Integer addupAmountType;
    
    /** 风险保额编码 */
    @ExcelProperty(value = "累计风险编码")
    private String addupRiskCode;
    
    /** 风险保额名称 */
    @ExcelProperty(value = "累计风险名称")
    private String addupRiskName;
    
    /**初始化风险保额*/
    @ExcelProperty(value = "风险保额")
    private BigDecimal initRiskAmount;
    
    /** 期初法定责任准备金 */
    @ExcelProperty(value = "准备金")
    private BigDecimal reserves;

    /** 占用风险保额 */
    @ExcelProperty(value = "占用风险保额")
    private BigDecimal occupyRiskAmount;
    
    /** 分出保额 */
    @ExcelProperty(value = "分出保额")
    private BigDecimal cedeoutAmount;
    
    /** 实际自留额 */
    @ExcelProperty(value = "自留额")
    private BigDecimal selfAmount;
    
    /**接受份额*/
    @ExcelProperty(value = "接受份额")
    private BigDecimal acceptCopies;
    
    /** 分保比例 */
    @ExcelProperty(value = "分保比例")
    private BigDecimal cedeoutScale;
    
    /** 自留比例 */
    @ExcelProperty(value = "自留比例")
    private BigDecimal selfScale;
    
    /** 分保费率值 */
    @ExcelProperty(value = "分保费率值")
    private BigDecimal rateDataValue;

    /** 分出费率乘积 = 分出费率值 * 拆扣率值 */
    private BigDecimal cedeoutRateDataValue;

    /** 佣金费率值 */
    @ExcelProperty(value = "佣金费率值")
    private BigDecimal comRateDataValue;

    /** 拆扣率值 */
    @ExcelProperty(value = "拆扣率值")
    private BigDecimal disRateDataValue;
    
    /** 基础分保费 */
    @ExcelProperty(value = "基础分保费")
    private BigDecimal cedeoutPremium;
    
    /** 加费分保费 */
    @ExcelProperty(value = "加费分保费")
    private BigDecimal cedeoutAddPremium;
    
    /** 分出总保费 */
    @ExcelProperty(value = "总分保费")
    private BigDecimal cedeoutTotalPremium;

    /** 分保佣金 */
    @ExcelProperty(value = "分保佣金")
    private BigDecimal cedeoutCommission;
    
    /** 增值税税率 */
    @ExcelProperty(value = "增值税税率")
    private BigDecimal taxRate;
    
    /** 增值税 */
    @ExcelProperty(value = "增值税")
    private BigDecimal addedTax;

    /** 摊回状态（0=未摊回,1=已摊回,2=已终止） */
    private Integer returnStatus = CedeoutEnums.摊回状态_已终止.getValue();

    /** 是否调整过(0=否,1=是) */
    private Integer adjustStatus = CedeoutEnums.否.getValue();
    
    /**账单确认状态(0=未确认, 1=已确认)*/
    private Integer billConfirmStatus = CedeoutEnums.是.getValue();
    
    /**账单确认日期*/
    private Date billConfirmDate;
    
    /**账单确认人*/
    private String billConfirmer;

    /** 状态(0=有效,1=无效) */
    private Integer status = CedeoutEnums.状态_有效.getValue();

    /** 是否删除(0=未删除,1=已删除) */
    private Integer isDel = CedeoutEnums.未删除.getValue();
}
