package com.reinsurance.constant;

/**
 * 常量类
 * @author wzcking
 *
 */
public class RsConstant {

	/**分出记录复制为摊回记录时忽略的属性值*/
	public static final String[] return_copy_cedeout_ignore_fields = new String [] {
	   "id", "batchNo", "busiType", "dataType", "dataCopy", "getDate", "getTime", "accountPeriod", "accountDate", "busiOccurDate",
	   "invalidStateType", "invalidStateReason", "invalidStartDate", "edorAcceptNo", "edorNo", "edorType", "edorState", "edorGetMoney", "edorGetInterest", "edorAppDate",
	   "edorValidate", "edorConfDate", "edorConfTime", "edorMakeDate", "clmNo", "clmState", "clmGiveType", "clmStandpay", "clmRealpay", "clmAccDate", "clmRptDate", 
	   "clmRgtDate", "clmCaseEndDate", "clmEnterAccDate", "clmFeeSum", "clmFeeType", "clmBalTypeDesc", "clmSubFeeType", "clmSubBalTypeDesc", "clmDefoGrade;", 
	   "clmDefoGradeName", "clmDefoType", "clmDefoName", "clmHospitalName", "clmInHospitalDate", "clmOutHospitalDate", "clmAccidentDate", "clmAccidentReason", 
	   "clmMakeDate", "calcStatus", "calcType", "calcFailCode", "occupyRiskAmount", "releaseRiskAmount", "rateCode", "rateDataId", 
	   "rateDataValue", "comRateCode", "comRateDataId", "comRateDataValue", "disRateCode", "disRateDataId", "disRateDataValue", "returnStatus", "returnDate", 
	   "adjustBatchNo", "adjustDate", "adjuster", "adjustReason", "billConfirmStatus", "billConfirmDate", "billConfirmer", "billNo"};
	
	public static final String[] edor_copy_cedeout_fields = new String [] {"busiType", "getDate", "getTime", "accountPeriod", "accountDate", "busiOccurDate", 
			"edorAcceptNo", "edorNo", "edorType", "edorState", "edorGetMoney", "edorGetInterest", "edorAppDate", "edorValidate", "edorConfDate", "edorConfTime", "edorMakeDate"};
	
	public static final String [] src_cedeout_copy_ignore_fields = new String [] {"dataCopy", "companyCode", "companyName", "acceptCopies", "contractCode", "contractName", "mainContractCode", "mainContractName", 
			"rateCode", "rateDataId", "rateDataValue", "comRateCode", "comRateDataId", "comRateDataValue", "disRateCode", "disRateDataId", "disRateDataValue", "cedeoutRateDataValue", "calcStatus", "calcFailCode"};

	public static final String prp_currency = "156";

	public static final String rmb = "CNY";
	
	public static final String failCount = "failCount";
	
	public static final String passCount = "passCount";
	
	/**默认操作员*/
	public static final String defaultOperator = "system";
	
	/**w保单回溯处理器每批次查询的条数*/
	public static final int trackAdapterBatchSize = 500;
	
	/**保全(需要分出)的保单数据快照每批次查询的条数*/
	public static final int edorTrackBatchSize = 100;
	
	/**保险期间：终身*/
	public static final int insuYear106 = 106;
	
	/**保险期间：终身*/
	public static final int insuYear1000 = 1000;
	
	public static final String splicing = "#";
	
	/**保单失效/终止时保单所有险种的险种号*/
	public static final String ALL_POLNO = "000000";
	
	/**查询条件起始时间params的key值*/
	public static final String paramsStartDate = "startDate";
	
	/**查询条件截止时间params的key值*/
	public static final String paramsEndDate = "endDate";
	
	/**再保计算逻辑定时任务每个批次处理数据的上限*/
	public static final String jobLimitRows = "sys.job.limitRows";
	
	/**生成再保交易数据定时任务每个批次处理数据的上限*/
	public static final String jobOnceMaxRows = "sys.job.OnceMaxRows";
	
	/**必须匹配准备金的险种编码字典key值*/
	public static final String mustHaveReservesRiskCode = "must_reserves_factor_riskcode";
	
	/**匹配准备金添加保障计划的险种编码字典key值*/
	public static final String reservesPlanCode = "reserves_plancode_riskcode";
	
	/**匹配准备金添加风险类型的险种编码字典key值*/
	public static final String reservesRiskType = "reserves_risktype_riskcode";
	
	/**折扣率特殊销售方式字典key值*/
	public static final String disRateSpecialSelltype = "special_disrate_selltype";
	
	/**折扣率特殊险种字典key值*/
	public static final String disRateSpecialRiskCode = "special_disrate_riskcode";
	
	/**普通渠道销售方式（非特殊渠道）*/
	public static final String ordinarySellType = "";
	
	/**再保报表可选项字典key*/
	public static final String rsReportColumnDictTypeKey= "rs_report_column_list";
	
	/**trade表字段与字典映射的字典key值*/
	public static final String tradeColumnMappingDict = "reinsu_trade_column_mapping_dict";
	
	/**匹配费率添加被保险人投保年龄的险种编码字典key值*/
	public static final String rateInsuredAppAge = "rate_insuredappage_riskcode";
	
	/**匹配费率添加风险类型的险种编码字典key值*/
	public static final String rateRiskType = "rate_risktype_riskcode";

	/**费率添加被保险人职业类别的险种编码*/
	public static final String rateInsuredOccType = "rate_insured_occ_type_riskcode";
	
	/**需要计算复利保额的险种编码字典key*/
	public static final String interestAmountRiskCode = "compound_interest";
	
	/**保单数据快照起始日期*/
	public static final String contTraceStartDate = "sys.trace.start.date";
	
	/**不需要匹配费率/折扣率/佣金率的给付责任字典key值*/
	public static final String ignoreRateGetDutyCode = "ignore_rate_getdutycode";
	
	/**再保mysql的catalog名称*/
	public static final String mysqlBaseName = "sys.mysql.database.name";
	
	/**数仓的实例名称*/
	public static final String dataWarehouseName = "sys.datawarehouse.name";

	/**理赔摊回固定公式开关*/
	public static final String claimReturnFixedFormulaSwitch = "sys.claim.return.fixed.formula.switch";
	
	/**账单确认导出明细字段的字典key*/
	public static final String billExportColumnDictTypeKey = "bill_export_column_list";
	
	/**账单确认导出追加账单字段的字典key*/
	public static final String billExportColumnAppendKey = "bill_export_append_field";
	
	/**East报表报送数据保险公司代码*/
	public static final String eastReportInsCompanyCode = "sys.east.ins.company.code";
	
	/**East报表报送数据保险公司名称*/
	public static final String eastReportInsCompanyName = "sys.east.ins.company.name";
	
	/**East报表报送数据管理机构代码*/
	public static final String eastReportInsManageCom = "sys.east.ins.company.managecom";
	
	/**再保合同附约类型的字典key*/
	public static final String reContractType = "re_contract_type";
	
	/**再保合同状态的字典key*/
	public static final String reContractStatus = "cedeout_contract_status";
	
	/**East报表产品分类的字典key*/
	public static final String regulatorProductType = "regulator_product_type";
	
	/**East报表责任分类的字典key*/
	public static final String regulatorLiabilityType = "regulator_liability_type";
	
	/**计算未来应缴保费特殊险种的字典key*/
	public static final String unpayPremiumRiskCode = "unpay_premium_risk_code";
}
