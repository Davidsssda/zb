/*** starRocks ***************************************************************************************/
alter table t_dws_reinsu_trade add column facultative_way tinyint(4) comment '临分方式(1=自留分保,2=合同分保,3=自定义方案)' after cedeout_type, add column bill_no varchar(64) comment '账单号' after bill_confirmer;


CREATE TABLE `t_dws_reinsu_settle_bill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT "主键自增",
  `bill_no` varchar(64) NOT NULL COMMENT "账单号",
  `company_code` varchar(64) NOT NULL COMMENT "再保公司编码",
  `company_name` varchar(256) NOT NULL COMMENT "再保公司名称",
  `contract_code` varchar(64) NOT NULL COMMENT "原始合同编码",
  `contract_name` varchar(256) NOT NULL COMMENT "原始合同名称",
  `account_start_date` date NOT NULL COMMENT "业务起始日期",
  `account_end_date` date NOT NULL COMMENT "业务截止日期",
  `actual_start_date` date NOT NULL COMMENT "账单实际起始日期",
  `actual_end_date` date NOT NULL COMMENT "账单实际截止日期",
  `settle_trade_no` varchar(64) NULL COMMENT "结算流水号",
  `settle_date` date NULL COMMENT "结算日期",
  `fund_trade_no` varchar(64) NULL COMMENT "资金交易流水号",
  `acc_voucher_no` varchar(64) NULL COMMENT "记账凭证号",
  `acc_voucher_date` date NULL COMMENT "凭证记账日期",
  `exchange_rate` decimal(20, 6) NOT NULL COMMENT "结算汇率",
  `currency` varchar(12) NOT NULL COMMENT "贷币代码",
  `confirm_status` tinyint(4) NOT NULL DEFAULT "0" COMMENT "确认状态(0=未确认, 1=已确认)",
  `confirm_date` datetime NULL COMMENT "确认日期",
  `confirmer` varchar(64) NULL COMMENT "确认人",
  `remark` varchar(128) NULL COMMENT "备注",
  `is_del` tinyint(4) NULL DEFAULT "0" COMMENT "是否删除(0=未删除,1=已删除)",
  `create_by` varchar(64) NULL COMMENT "创建人",
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "创建时间",
  `update_by` varchar(64) NULL COMMENT "修改人",
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "修改时间"
) ENGINE=OLAP 
PRIMARY KEY(`id`)
DISTRIBUTED BY HASH(`id`) BUCKETS 16 
PROPERTIES (
"compression" = "LZ4",
"enable_persistent_index" = "true",
"replicated_storage" = "true",
"replication_num" = "1"
);


CREATE TABLE `t_dws_regulatory_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT "自增主键",
  `type_code` tinyint(4) NOT NULL COMMENT "报表类型编码",
  `type_name` varchar(64) NOT NULL COMMENT "报表类型名称",
  `report_code` tinyint(4) NOT NULL COMMENT "报表编码",
  `report_name` varchar(64) NOT NULL COMMENT "报表名称",
  `report_year` int(11) NOT NULL COMMENT "所属年份",
  `push_status` tinyint(4) NOT NULL DEFAULT "0" COMMENT "推送状态（0=未推送,1=部分推送,2=全部推送）",
  `remark` varchar(128) NULL COMMENT "备注",
  `is_del` tinyint(4) NOT NULL DEFAULT "0" COMMENT "是否删除(0=未删除,1=已删除)",
  `create_by` varchar(64) NULL COMMENT "创建人",
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "创建时间",
  `update_by` varchar(64) NULL COMMENT "修改人",
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "修改时间"
) ENGINE=OLAP 
PRIMARY KEY(`id`)
DISTRIBUTED BY HASH(`id`) BUCKETS 16 
PROPERTIES (
"compression" = "LZ4",
"enable_persistent_index" = "true",
"replicated_storage" = "true",
"replication_num" = "1"
);


CREATE TABLE `T_DWS_EAST_ZBHTXXB` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT "自增主键",
  `LSH` varchar(64) NOT NULL COMMENT "流水号",
  `BXJGDM` varchar(64) NOT NULL COMMENT "保险机构代码（唯一固定值：000166）",
  `BXJGMC` varchar(256) NOT NULL COMMENT "保险机构名称（唯一固定值：弘康人寿保险股份有限公司）",
  `ZBXHTHM` varchar(64) NOT NULL COMMENT "再保险合同号码",
  `ZBXHTMC` varchar(256) NOT NULL COMMENT "再保险合同名称",
  `HTFL` varchar(64) NOT NULL COMMENT "合同分类（唯一固定值：分出合同）",
  `HTFYLX` varchar(64) NOT NULL COMMENT "合同附约类型（合同,附约）",
  `ZBXFYZHTH` varchar(64) NULL COMMENT "再保险附约主合同号",
  `HTZT` varchar(64) NOT NULL COMMENT "合同状态（有效,终止）",
  `JZZBHTBZ` varchar(64) NOT NULL COMMENT "巨灾再保合同标志（0=否,1=是）",
  `LFHTBZ` varchar(64) NOT NULL COMMENT "临分合同标志（0=否,1=是）",
  `HTQSRQ` varchar(64) NOT NULL COMMENT "合同签署日期",
  `HTSXQQ` varchar(64) NOT NULL COMMENT "合同生效起期",
  `HTSXZQ` varchar(64) NOT NULL COMMENT "合同生效止期",
  `HTLX` varchar(64) NOT NULL COMMENT "合同类型（唯一固定值：比例合同）",
  `ZBXGSDM` varchar(64) NOT NULL COMMENT "再保险公司代码",
  `ZBXGSMC` varchar(256) NOT NULL COMMENT "再保险公司名称",
  `YBXGSDM` varchar(64) NOT NULL COMMENT "原保险公司代码（唯一固定值：000166）",
  `YBXGSMC` varchar(256) NOT NULL COMMENT "原保险公司名称（唯一固定值：弘康人寿保险股份有限公司）",
  `ZBXJJR` varchar(64) NULL COMMENT "再保险经纪人",
  `CJRQ` varchar(64) NOT NULL COMMENT "采集日期",
  `SJBSPCH` varchar(8) NOT NULL COMMENT "数据报送批次号",
  `MANAGECOM` varchar(10) NOT NULL COMMENT "管理机构",
  `REPORT_YEAR` int(11) NOT NULL COMMENT "所属年份",
  `REPORT_MONTH` tinyint(4) NOT NULL COMMENT "所属月份",
  `ACCOUNT_PERIOD` varchar(64) NOT NULL COMMENT "所属账期",
  `DATA_SOURCE` tinyint(4) NOT NULL COMMENT "数据来源（0=系统,1=人工）",
  `PUSH_STATUS` tinyint(4) NOT NULL DEFAULT "0" COMMENT "推送状态（0=未推送,1=已推送）",
  `PUSH_DATE` date NULL COMMENT "推送日期",
  `PUSH_BY` varchar(64) NULL COMMENT "推送人",
  `REMARK` varchar(128) NULL COMMENT "备注",
  `IS_DEL` tinyint(4) NOT NULL DEFAULT "0" COMMENT "是否删除(0=未删除,1=已删除)",
  `CREATE_BY` varchar(64) NULL COMMENT "创建人",
  `CREATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "创建时间",
  `UPDATE_BY` varchar(64) NULL COMMENT "修改人",
  `UPDATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "修改时间"
) ENGINE=OLAP 
PRIMARY KEY(`ID`)
DISTRIBUTED BY HASH(`ID`) BUCKETS 16 
PROPERTIES (
"compression" = "LZ4",
"enable_persistent_index" = "true",
"replicated_storage" = "true",
"replication_num" = "1"
);


CREATE TABLE `T_DWS_EAST_ZBCPXXB` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT "自增主键",
  `LSH` varchar(64) NOT NULL COMMENT "流水号",
  `BXJGDM` varchar(64) NOT NULL COMMENT "保险机构代码（唯一固定值：000166）",
  `BXJGMC` varchar(256) NOT NULL COMMENT "保险机构名称（唯一固定值：弘康人寿保险股份有限公司）",
  `ZBXHTHM` varchar(64) NOT NULL COMMENT "再保险合同号码",
  `ZBXHTMC` varchar(256) NOT NULL COMMENT "再保险合同名称",
  `HTFYLX` varchar(64) NOT NULL COMMENT "合同附约类型（合同,附约）",
  `ZBXFYZHTH` varchar(64) NULL COMMENT "再保险附约主合同号",
  `XZBM` varchar(64) NOT NULL COMMENT "险种编码",
  `XZJC` varchar(128) NOT NULL COMMENT "险种简称",
  `TGXZ` varchar(64) NOT NULL COMMENT "团个性质（个人,团体）",
  `XL` varchar(64) NULL COMMENT "险类",
  `ZRDM` varchar(64) NOT NULL COMMENT "责任代码",
  `ZRMC` varchar(128) NOT NULL COMMENT "责任名称",
  `ZBXGSDM` varchar(64) NOT NULL COMMENT "再保险公司代码",
  `ZBXGSMC` varchar(256) NOT NULL COMMENT "再保险公司名称",
  `FBFS` varchar(64) NOT NULL COMMENT "分保方式（枚举值：溢额（YRT）；成数（YRT）；成数溢额混合（YRT）；共保；超赔；超额赔付率）",
  `BXQXLX` varchar(1024) NULL COMMENT "保险期限类型",
  `ZLE` varchar(32) NOT NULL COMMENT "自留额",
  `ZLBL` varchar(32) NOT NULL COMMENT "自留比例",
  `FBBL` varchar(32) NOT NULL COMMENT "分保比例",
  `ZBRCYFEBL` varchar(32) NOT NULL COMMENT "再保人参与份额比例",
  `CJRQ` varchar(64) NOT NULL COMMENT "采集日期",
  `SJBSPCH` varchar(8) NOT NULL COMMENT "数据报送批次号",
  `MANAGECOM` varchar(10) NOT NULL COMMENT "管理机构",
  `REPORT_YEAR` int(11) NOT NULL COMMENT "所属年份",
  `REPORT_MONTH` tinyint(4) NOT NULL COMMENT "所属月份",
  `ACCOUNT_PERIOD` varchar(64) NOT NULL COMMENT "所属账期",
  `DATA_SOURCE` tinyint(4) NOT NULL COMMENT "数据来源（0=系统,1=人工）",
  `PUSH_STATUS` tinyint(4) NOT NULL DEFAULT "0" COMMENT "推送状态（0=未推送,1=已推送）",
  `PUSH_DATE` date NULL COMMENT "推送日期",
  `PUSH_BY` varchar(64) NULL COMMENT "推送人",
  `REMARK` varchar(128) NULL COMMENT "备注",
  `IS_DEL` tinyint(4) NULL DEFAULT "0" COMMENT "是否删除(0=未删除,1=已删除)",
  `CREATE_BY` varchar(64) NULL COMMENT "创建人",
  `CREATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "创建时间",
  `UPDATE_BY` varchar(64) NULL COMMENT "修改人",
  `UPDATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "修改时间"
) ENGINE=OLAP 
PRIMARY KEY(`ID`)
DISTRIBUTED BY HASH(`ID`) BUCKETS 16 
PROPERTIES (
"compression" = "LZ4",
"enable_persistent_index" = "true",
"replicated_storage" = "true",
"replication_num" = "1"
);



CREATE TABLE `T_DWS_EAST_ZBZDXXB` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT "自增主键",
  `LSH` varchar(64) NOT NULL COMMENT "流水号",
  `BXJGDM` varchar(64) NOT NULL COMMENT "保险机构代码（唯一固定值：000166）",
  `BXJGMC` varchar(256) NOT NULL COMMENT "保险机构名称（唯一固定值：弘康人寿保险股份有限公司）",
  `ZDFL` varchar(64) NOT NULL COMMENT "账单分类（唯一固定值：分出账单）",
  `ZDBH` varchar(64) NOT NULL COMMENT "账单编号",
  `YTZDBZ` varchar(64) NOT NULL COMMENT "预提账单标志(0=否,1=是)",
  `ZDQQ` varchar(64) NOT NULL COMMENT "账单起期",
  `ZDZQ` varchar(64) NOT NULL COMMENT "账单止期",
  `ZBXGSDM` varchar(64) NOT NULL COMMENT "再保险公司代码",
  `ZBXGSMC` varchar(256) NOT NULL COMMENT "再保险公司名称",
  `YBXGSDM` varchar(64) NOT NULL COMMENT "原保险公司代码（唯一固定值：000166）",
  `YBXGSMC` varchar(256) NOT NULL COMMENT "原保险公司名称（唯一固定值：弘康人寿保险股份有限公司）",
  `XNHTBZ` varchar(64) NOT NULL COMMENT "虚拟合同标志",
  `ZBXHTHM` varchar(64) NOT NULL COMMENT "再保险合同号码",
  `ZBXHTMC` varchar(256) NOT NULL COMMENT "再保险合同名称",
  `FBF` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "分保费",
  `FBYJ` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "分保佣金",
  `THFBF` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "退回分保费",
  `THFBYJ` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "退回分保佣金",
  `THTBJ` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "摊回退保金",
  `THLPK` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "摊回理赔款",
  `THMQJ` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "摊回满期金",
  `THSCJ` decimal(20, 2) NOT NULL DEFAULT "0" COMMENT "摊回生存金",
  `JSZT` varchar(64) NOT NULL COMMENT "结算状态(未结算,已结算)",
  `JSRQ` varchar(64) NULL COMMENT "结算日期",
  `HBDM` varchar(64) NULL COMMENT "货币代码",
  `JSHL` decimal(20, 6) NULL COMMENT "结算汇率",
  `ZDJYLSBH` varchar(64) NULL COMMENT "账单交易流水编号",
  `CJRQ` varchar(64) NOT NULL COMMENT "采集日期",
  `SJBSPCH` varchar(8) NOT NULL COMMENT "数据报送批次号",
  `MANAGECOM` varchar(10) NOT NULL COMMENT "管理机构",
  `SETTLE_BILL_NO` varchar(64) NULL COMMENT "结算账单号",
  `IMPORT_STATUS` tinyint(4) NOT NULL DEFAULT "0" COMMENT "明细导入状态（0=未导入,1=已导入）",
  `REPORT_YEAR` int(11) NOT NULL COMMENT "所属年份",
  `REPORT_MONTH` tinyint(4) NOT NULL COMMENT "所属月份",
  `ACCOUNT_PERIOD` varchar(64) NOT NULL COMMENT "所属账期",
  `DATA_SOURCE` tinyint(4) NOT NULL COMMENT "数据来源（0=系统,1=人工）",
  `PUSH_STATUS` tinyint(4) NOT NULL DEFAULT "0" COMMENT "推送状态（0=未推送,1=已推送）",
  `PUSH_DATE` date NULL COMMENT "推送日期",
  `PUSH_BY` varchar(64) NULL COMMENT "推送人",
  `REMARK` varchar(128) NULL COMMENT "备注",
  `IS_DEL` tinyint(4) NULL DEFAULT "0" COMMENT "是否删除(0=未删除,1=已删除)",
  `CREATE_BY` varchar(64) NULL COMMENT "创建人",
  `CREATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "创建时间",
  `UPDATE_BY` varchar(64) NULL COMMENT "修改人",
  `UPDATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "修改时间"
) ENGINE=OLAP 
PRIMARY KEY(`ID`)
DISTRIBUTED BY HASH(`ID`) BUCKETS 16 
PROPERTIES (
"compression" = "LZ4",
"enable_persistent_index" = "true",
"replicated_storage" = "true",
"replication_num" = "1"
);



CREATE TABLE `T_DWS_EAST_BLZBBDMXB` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT COMMENT "自增主键",
  `BILL_LSH` varchar(64) NOT NULL COMMENT "账单流水号",
  `LSH` varchar(64) NULL COMMENT "流水号",
  `BXJGDM` varchar(64) NOT NULL COMMENT "保险机构代码（唯一固定值：000166）",
  `BXJGMC` varchar(256) NOT NULL COMMENT "保险机构名称（唯一固定值：弘康人寿保险股份有限公司）",
  `LFBDBZ` varchar(64) NOT NULL COMMENT "临分保单标志（0=否,1=是）",
  `XNHTBZ` varchar(64) NOT NULL COMMENT "虚拟合同标志（0=否,1=是）",
  `ZBXHTHM` varchar(64) NOT NULL COMMENT "再保险合同号码",
  `ZBXGSDM` varchar(64) NOT NULL COMMENT "再保险公司代码",
  `ZBXGSMC` varchar(256) NOT NULL COMMENT "再保险公司名称",
  `ZBHZYWBZ` varchar(64) NULL COMMENT "政保合作业务标志（0=否,1=是）",
  `BDTGXZ` varchar(64) NOT NULL COMMENT "保单团个性质（个人,团体）",
  `TTBDH` varchar(64) NULL COMMENT "团体保单号",
  `TDBXXZHM` varchar(64) NULL COMMENT "团单保险险种号码",
  `GRBDH` varchar(64) NOT NULL COMMENT "个人保单号",
  `GDBXXZHM` varchar(64) NOT NULL COMMENT "个单保险险种号码",
  `XZBM` varchar(64) NOT NULL COMMENT "险种编码",
  `ZRDM` varchar(64) NOT NULL COMMENT "责任代码",
  `ZRMC` varchar(128) NOT NULL COMMENT "责任名称",
  `ZRFL` varchar(64) NULL COMMENT "责任分类",
  `YWLX` varchar(64) NOT NULL COMMENT "业务类型(新契约；续期；保全；理赔；其他)",
  `BDND` int(11) NOT NULL COMMENT "保单年度",
  `FBFS` varchar(64) NULL COMMENT "分保方式（枚举值：溢额（YRT）；成数（YRT）；成数溢额混合（YRT）；共保；超赔；超额赔付率）",
  `FXBE` decimal(20, 4) NULL COMMENT "风险保额",
  `FBFXBE` decimal(20, 4) NULL COMMENT "分保风险保额",
  `ZLE` decimal(20, 4) NULL COMMENT "自留额",
  `FBBL` varchar(32) NULL COMMENT "分保比例(分保比例*100)",
  `ZBRCYFEBL` varchar(32) NULL COMMENT "再保人参与份额比例(接受份额*100)",
  `FBHTHJSBH` varchar(64) NULL COMMENT "分保或摊回计算编号",
  `FBF` decimal(20, 2) NULL COMMENT "分保费",
  `FBYJ` decimal(20, 2) NULL COMMENT "分保佣金",
  `THFBF` decimal(20, 2) NULL COMMENT "退回分保费",
  `THFBYJ` decimal(20, 2) NULL COMMENT "退回分保佣金",
  `THTBJ` decimal(20, 2) NULL COMMENT "摊回退保金",
  `THLPK` decimal(20, 2) NULL COMMENT "摊回理赔款",
  `PAH` varchar(64) NULL COMMENT "赔案号",
  `THMQJ` decimal(20, 2) NULL COMMENT "摊回满期金",
  `THSCJ` decimal(20, 2) NULL COMMENT "摊回生存金",
  `JSRQ` varchar(64) NULL COMMENT "计算日期",
  `HBDM` varchar(64) NULL COMMENT "货币代码",
  `BDZT` varchar(64) NULL COMMENT "保单状态",
  `BZ` varchar(64) NULL COMMENT "备注",
  `CJRQ` varchar(64) NOT NULL COMMENT "采集日期",
  `SJBSPCH` varchar(8) NOT NULL COMMENT "数据报送批次号",
  `MANAGECOM` varchar(10) NOT NULL COMMENT "管理机构",
  `DATA_SOURCE` tinyint(4) NOT NULL COMMENT "数据来源（0=系统,1=人工）",
  `PUSH_STATUS` tinyint(4) NOT NULL DEFAULT "0" COMMENT "推送状态（0=未推送,1=已推送）",
  `PUSH_DATE` date NULL COMMENT "推送日期",
  `PUSH_BY` varchar(64) NULL COMMENT "推送人",
  `REMARK` varchar(128) NULL COMMENT "备注",
  `IS_DEL` tinyint(4) NULL DEFAULT "0" COMMENT "是否删除(0=未删除,1=已删除)",
  `CREATE_BY` varchar(64) NULL COMMENT "创建人",
  `CREATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "创建时间",
  `UPDATE_BY` varchar(64) NULL COMMENT "修改人",
  `UPDATE_TIME` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT "修改时间"
) ENGINE=OLAP 
PRIMARY KEY(`ID`)
DISTRIBUTED BY HASH(`ID`) BUCKETS 16 
PROPERTIES (
"compression" = "LZ4",
"enable_persistent_index" = "true",
"replicated_storage" = "true",
"replication_num" = "1"
);


/*** mysql ***************************************************************************************/
create table t_risk_liability_period(
`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键自增',
`risk_code` varchar(32) NOT NULL COMMENT '险种编码',
`risk_name` varchar(128) NOT NULL COMMENT '险种名称',
`liability_code` varchar(32) NOT NULL COMMENT '责任编码',
`liability_name` varchar(128) NOT NULL COMMENT '责任名称',
`period_type_code` varchar(32) NOT NULL COMMENT '保险期限类型编码',
`period_type_name` varchar(128) NOT NULL COMMENT '保险期限类型名称',
`status` tinyint(1) DEFAULT '0' COMMENT '状态（0=有效,1=无效）',
`remark` varchar(128) NULL COMMENT '备注',
`is_del` tinyint(1) DEFAULT '0' COMMENT '是否删除（0=未删除,1=已删除）',
`create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
`update_by` varchar(64) DEFAULT NULL COMMENT '修改人',
`update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='险种责任保险期间关系表';


#险种责任信息添加字段
alter table t_risk_liability_apply rename column chaim_count to claim_count;
alter table t_risk_liability_track rename column chaim_count to claim_count;

alter table t_risk_liability add column ins_liability_type varchar(32) comment '责任分类' after main_duty, add column ins_product_type varchar(32) comment '保险产品大类' after main_duty, add column ins_gov_flag varchar(32) comment '政保合作业务标志(0=否, 1=是)' after main_duty;
alter table t_risk_liability_apply add column ins_liability_type varchar(32) comment '责任分类' after claim_count, add column ins_product_type varchar(32) comment '保险产品大类' after claim_count, add column ins_gov_flag varchar(32) comment '政保合作业务标志(0=否, 1=是)' after claim_count, add column  main_duty varchar(10) comment'是否主责任' after claim_count;
alter table t_risk_liability_track add column ins_liability_type varchar(32) comment '责任分类' after claim_count, add column ins_product_type varchar(32) comment '保险产品大类' after claim_count, add column ins_gov_flag varchar(32) comment '政保合作业务标志(0=否, 1=是)' after claim_count, add column  main_duty varchar(10) comment'是否主责任' after claim_count;

alter table t_risk_liability add column ins_liability_type_name varchar(128) comment '责任分类名称' after ins_liability_type, add column ins_product_type_name varchar(128) comment '保险产品大类名称' after ins_product_type;
alter table t_risk_liability_apply add column ins_liability_type_name varchar(128) comment '责任分类名称' after ins_liability_type, add column ins_product_type_name varchar(128) comment '保险产品大类名称' after ins_product_type;
alter table t_risk_liability_track add column ins_liability_type_name varchar(128) comment '责任分类名称' after ins_liability_type, add column ins_product_type_name varchar(128) comment '保险产品大类名称' after ins_product_type;

#再保合同增加字段
alter table t_cedeout_contract add column cedeout_type tinyint(4) comment '是否临分(0=否,1=是)' after contract_type;
alter table t_cedeout_contract_apply add column cedeout_type tinyint(4) comment '是否临分(0=否,1=是)' after contract_type;
alter table t_cedeout_contract_track add column cedeout_type tinyint(4) comment '是否临分(0=否,1=是)' after contract_type;

#修改现有合同
update t_cedeout_contract set cedeout_type=0 where id >0;


#新增系统参数
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time) values
('East报表报送数据保险公司代码', 'sys.east.ins.company.code', '000166', 'Y', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00'),
('East报表报送数据保险公司名称', 'sys.east.ins.company.name', '弘康人寿保险股份有限公司', 'Y', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00'),
('East监管报表管理机构', 'sys.east.ins.company.managecom', '8600', 'Y', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00');


#新增字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark) VALUES
('监管保险产品大类', 'regulator_product_type', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管责任分类', 'regulator_liability_type', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管保险期限类型', 'regulator_period_type', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('政保合作业务标志', 'regulator_ins_gov_flag', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管报表类型', 'regulator_report_type', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管East报表名称', 'regulator_report_type_2', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管报表年度推送状态', 'regulator_report_annual_push_status', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管账单类型', 'regulator_bill_type', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管账单来源', 'regulator_report_data_source', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管报表字段是否标志公共字典', 'regulator_report_column_flag', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管报表推送状态', 'regulator_report_push_status', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('账单确认导出明细字段列表', 'bill_export_column_list', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('账单确认导出追加账单字段', 'bill_export_append_field', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('分出摊回明细业务类型', 'busi_type', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('未来应交保费包含主险的附加险', 'unpay_premium_risk_code', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('再保合同险种分保方式', 'contract_risk_cedeout_way', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL),
('监管报表账单明细数据导入状态', 'bill_data_import_status', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', NULL);


#监管产品分类
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark) VALUES
(1, '人寿保险','13000','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '人寿保险-定期寿险','13100','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, '人寿保险-终身寿险','13200','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(4, '人寿保险-两全保险','13300','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(5, '人寿保险-两全保险-5年期以下两全保险（不含5年）','13310','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(6, '人寿保险-两全保险-5年期及以上两全保险（含5年）','13320','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(7, '年金保险','14000','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(8, '年金保险-普通年金保险','14100','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(9, '年金保险-养老年金保险','14200','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(10, '健康保险','15000','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(11, '健康保险-医疗保险','15100','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(12, '健康保险-医疗保险-费用补偿型医疗保险','15110','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(13, '健康保险-医疗保险-定额给付型医疗保险','15120','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(14, '健康保险-疾病保险','15200','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(15, '健康保险-疾病保险-重大疾病保险','15210','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(16, '健康保险-疾病保险-重大疾病保险-重大疾病保险（包含轻症）','15211','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(17, '健康保险-疾病保险-重大疾病保险-重大疾病保险（不含轻症）','15212','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(18, '健康保险-疾病保险-防癌保险','15220','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(19, '健康保险-疾病保险-轻症疾病保险','15230','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(20, '健康保险-疾病保险-其他疾病保险','15290','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(21, '健康保险-护理保险','15300','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(22, '健康保险-失能保险','15400','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(23, '健康保险-医疗意外保险','15500','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(24, '意外伤害保险','16000','regulator_product_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#监管责任分类
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '身故/全残','100','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '非意外身故/全残','110','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, '意外身故/全残','120','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(4, '疾病','200','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(5, '重症疾病','210','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(6, '中症疾病','220','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(7, '轻症疾病','230','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(8, '特定疾病','240','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(9, '医疗','300','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(10, '医疗津贴','310','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(11, '医疗费用','320','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(12, '护理','400','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(13, '失能','500','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(14, '其他','900','regulator_liability_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#监管保险期限类型
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '长期险定期（年）','0','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '长期险定期（岁）','1','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, '长期险定期（两可）','2','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(4, '长期险终身','3','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(5, '短期险短期','4','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(6, '短期险极短期','5','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(7, '主险缴费期','6','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(8, '与主险一致','7','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(9, '未知','8','regulator_period_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#政保合作业务标志
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '否','0','regulator_ins_gov_flag', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '是','1','regulator_ins_gov_flag', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#监管报表类型
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark) VALUES
(1, '统信数据报送', '0', 'regulator_report_type', NULL, 'default', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '中保信数据报送', '1', 'regulator_report_type', NULL, 'default', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, 'East数据报送', '2', 'regulator_report_type', NULL, 'default', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#East报表名称
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '再保合同信息表','0','regulator_report_type_2', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '再保产品信息表','1','regulator_report_type_2', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, '再保账单信息表','2','regulator_report_type_2', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#监管报表年度推送状态
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '未推送','0','regulator_report_annual_push_status', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '部分推送','1','regulator_report_annual_push_status', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, '全部推送','2','regulator_report_annual_push_status', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#监管账单类类型
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '实际','0','regulator_bill_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '预提','1','regulator_bill_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#监管账单推送状态
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '未推送','0','regulator_report_push_status', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '已推送','1','regulator_report_push_status', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#监管账单明细数据导状态
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '未导入','0','bill_data_import_status', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '已导入','1','bill_data_import_status', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#监管账单来源
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '系统','0','regulator_report_data_source', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '人工','1','regulator_report_data_source', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#监管报表字段是否标志公共字典
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '否','0','regulator_report_column_flag', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '是','1','regulator_report_column_flag', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#分出摊回明细业务类型
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '新单','0','busi_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '续期','1','busi_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, '保全','2','busi_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(4, '理赔','3','busi_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(5, '满期','4','busi_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(6, '失效','5','busi_type', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');

#账单字段字典映射关系
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(0, 'busi_type','busi_type','reinsu_trade_column_mapping_dict', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#账单确认导出明细字段列表
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark) VALUES 
(1,'数据类型','data_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2,'业务类型','busi_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3,'保单类型','cont_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(4,'业务发生日','busi_occur_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(5,'所属账期','account_period','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(6,'账单日期','account_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(7,'集体合同号码','grp_cont_no','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(8,'个单合同号码','cont_no','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(9,'险种号','pol_no','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(10,'主险险种号','main_pol_no','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(11,'销售渠道','sale_chnl_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(12,'销售方式','sell_type_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(13,'销售机构编码','sale_com_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(14,'销售机构名称','sale_com_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(15,'管理机构编码','manage_com_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(16,'管理机构名称','manage_com_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(17,'签单日期','sign_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(18,'保单年度','cont_year','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(19,'保单周年日','cont_anniversary','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(20,'保单状态','cont_app_flag','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(21,'险种编码','risk_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(22,'险种名称','risk_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(23,'险种状态','risk_app_flag','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(24,'生效日期','risk_vali_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(25,'主附险标识','sub_risk_flag','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(26,'一年期险种标志','risk_period','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(27,'险种类别','risk_type3','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(28,'保障计划','plan_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(29,'风险类型','pol_risk_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(30,'再保责任编码','liability_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(31,'再保责任名称','liability_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(32,'保险期间','insu_year','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(33,'保险期间单位','insu_year_flag','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(34,'缴费方式','pay_intv','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(35,'缴费期间','payend_year','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(36,'缴费期间单位','payend_year_flag','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(37,'险种是否已豁免','risk_free_flag','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(38,'总缴费期数','pay_periods','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(39,'已缴费期数','in_pay_periods','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(40,'未缴费期数','un_pay_periods','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(41,'应收未缴保费','un_pay_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(42,'保额','amount','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(43,'总保费','total_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(44,'基础保费','base_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(45,'加费','add_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(46,'加费评点','add_scale','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(47,'保费交至日期','pay_to_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(48,'交费终止日','pay_end_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(49,'累交保费','sum_pay_money','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(50,'累计加费','sum_add_money','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(51,'累计领取金额','sum_get_money','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(52,'现金价值','cash_value','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(53,'账户价值','insuacc_value','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(54,'被保险人客户号','insured_no','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(55,'被保险人姓名','insured_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(56,'被保险人证件类型','insured_id_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(57,'被保险人证件号码','insured_id_no','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(58,'被保险人性别','insured_sex','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(59,'被保险人出生日期','insured_birthday','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(60,'被保险人职业等级','insured_occ_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(61,'被保险人健康状况','insured_pass_flag','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(62,'被保险人投保年龄','insured_app_age','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(63,'再保缴费方式','rs_pay_intv','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(64,'是否临分','cedeout_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(65,'再保公司编码','company_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(66,'再保公司名称','company_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(67,'原合约编码','contract_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(68,'原主合约编码','main_contract_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(69,'接受份额','accept_copies','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(70,'累计风险保额方式','addup_amount_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(71,'累计风险保额编码','addup_risk_code','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(72,'累计风险保额名称','addup_risk_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(73,'风险保额','init_risk_amount','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(74,'分出保额','cedeout_amount','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(75,'自留额','self_amount','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(76,'分保比例','cedeout_scale','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(77,'自留比例','self_scale','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(78,'分出费率值','rate_data_value','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(79,'拆扣率值','dis_rate_data_value','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(80,'基础分保费','cedeout_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(81,'加费分保费','cedeout_add_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(82,'总分保费','cedeout_total_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(83,'分保佣金费率值','com_rate_data_value','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(84,'分保佣金','cedeout_commission','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(85,'增值税','added_tax','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(86,'准备金','reserves','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(87,'账单确认状态','bill_confirm_status','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(88,'账单确认日期','bill_confirm_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(89,'账单确认人','bill_confirmer','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(90,'终止原因','invalid_state_reason','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(91,'终止开始日期','invalid_start_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(92,'终止日期','risk_end_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(93,'保全生效日期','edor_validate','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(94,'退回基础分保费','return_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(95,'退回次标分保费','return_cb_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(96,'退回总分保费','return_total_premium','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(97,'退还佣金','return_commission','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(98,'是否调整过','adjust_status','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(99,'调整日期','adjust_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(100,'给付责任编码','get_duty_codes','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(101,'给付责任名称','get_duty_names','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(102,'赔案号','clm_no','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(103,'案件状态','clm_state','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(104,'理赔结论代码','clm_give_type','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(105,'赔付金额','clm_realpay','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(106,'出险日期','clm_acc_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(107,'报案日期','clm_rpt_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(108,'立案日期','clm_rgt_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(109,'结案日期','clm_case_end_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(110,'摊回理赔金','return_claim_amount','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(111,'出险原因代码','clm_accident_reason','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(112,'出险原因名称','clm_accident_reason','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(113,'事故发生日期','clm_accident_date','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(114,'出险结果1编码','clm_accresult_1','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(115,'出险结果2编码','clm_accresult_2','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(116,'出险结果1名称','clm_accresult_1_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(117,'出险结果2名称','clm_accresult_2_name','bill_export_column_list', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#账单确认导出追加账单字段
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark) VALUES 
(1,'交易流水编号','settleTradeNo','bill_export_append_field', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2,'资金流水编号','fundTradeNo','bill_export_append_field', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3,'结算日期','settleDate','bill_export_append_field', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(4,'记账凭证号','accVoucherNo','bill_export_append_field', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(5,'记账日期','accVoucherDate','bill_export_append_field', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(6,'账单确认状态','confirmStatus','bill_export_append_field', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#未来应交保费包含主险的附加险
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '弘康附加轻症B款疾病保险','521505','unpay_premium_risk_code', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '弘康附加豁免保险费定期寿险','421301','unpay_premium_risk_code', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');


#再保合同险种分保方式
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)VALUES
(1, '溢额（YRT）','0','contract_risk_cedeout_way', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(2, '成数（YRT）','1','contract_risk_cedeout_way', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(3, '成数溢额混合（YRT）','2','contract_risk_cedeout_way', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', ''),
(4, '共保','3','contract_risk_cedeout_way', '', '', 'N', '0', 'admin', '2025-03-31 17:00:00', 'admin', '2025-03-31 17:00:00', '');