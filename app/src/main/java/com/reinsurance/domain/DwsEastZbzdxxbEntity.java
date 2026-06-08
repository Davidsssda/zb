package com.reinsurance.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.jd.lightning.common.core.domain.BaseEntity;

/**
 * East再保账单信息对象 t_dws_east_zbzdxxb
 *
 * @author admin
 * @date 2025-03-05
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsEastZbzdxxbEntity extends BaseEntity
{
	
	private static final long serialVersionUID = 5508759271333624891L;

	/** 自增主键 */
    private Long id;

    /** 流水号 */
    private String lsh;

    /** 保险机构代码（唯一固定值：000166） */
    private String bxjgdm;

    /** 保险机构名称（唯一固定值：弘康人寿保险股份有限公司） */
    private String bxjgmc;

    /** 账单分类（唯一固定值：分出账单） */
    private String zdfl;

    /** 账单编号 */
    private String zdbh;

    /** 预提账单标志(0=否,1=是) */
    private String ytzdbz;

    /** 账单起期 */
    private String zdqq;

    /** 账单止期 */
    private String zdzq;

    /** 再保险公司代码 */
    private String zbxgsdm;

    /** 再保险公司名称 */
    private String zbxgsmc;

    /** 原保险公司代码（唯一固定值：000166） */
    private String ybxgsdm;

    /** 原保险公司名称（唯一固定值：弘康人寿保险股份有限公司） */
    private String ybxgsmc;

    /** 虚拟合同标志(0=否,1=是) */
    private String xnhtbz;

    /** 再保险合同号码 */
    private String zbxhthm;

    /** 再保险合同名称 */
    private String zbxhtmc;

    /** 分保费 */
    private BigDecimal fbf;

    /** 分保佣金 */
    private BigDecimal fbyj;

    /** 退回分保费 */
    private BigDecimal thfbf;

    /** 退回分保佣金 */
    private BigDecimal thfbyj;

    /** 摊回退保金 */
    private BigDecimal thtbj;

    /** 摊回理赔款 */
    private BigDecimal thlpk;

    /** 摊回满期金 */
    private BigDecimal thmqj;

    /** 摊回生存金 */
    private BigDecimal thscj;

    /** 结算状态(未结算,已结算) */
    private String jszt;

    /** 结算日期 */
    private String jsrq;

    /** 货币代码 */
    private String hbdm;

    /** 结算汇率 */
    private BigDecimal jshl;

    /** 账单交易流水编号 */
    private String zdjylsbh;

    /** 采集日期 */
    private String cjrq;
    
    /**数据报送批次号*/
    private String sjbspch;
    
    /**管理机构*/
    private String managecom;
    
    /**结算账单号*/
    private String settleBillNo;
    
    /**明细导入状态(0=未导入,1=已导入)*/
    private Integer importStatus;
    
    /** 所属年份 */
    private Integer reportYear;
    
    /** 所属月份 */
    private Integer reportMonth;

    /** 所属账期 */
    private String accountPeriod;

    /** 数据来源（0=系统,1=人工） */
    private Integer dataSource;

    /** 推送状态（0=未推送,1=已推送） */
    private Integer pushStatus;

    /** 推送日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date pushDate;

    /** 推送人 */
    private String pushBy;
    
    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

}
