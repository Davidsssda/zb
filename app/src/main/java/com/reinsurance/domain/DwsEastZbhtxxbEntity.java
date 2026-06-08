package com.reinsurance.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.jd.lightning.common.core.domain.BaseEntity;

/**
 * East再保合同信息对象 t_dws_east_zbhtxxb
 *
 * @author admin
 * @date 2025-03-05
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsEastZbhtxxbEntity extends BaseEntity
{
	
	private static final long serialVersionUID = -6972236553562833969L;

	/** 自增主键 */
    private Long id;

    /** 流水号 */
    private String lsh;

    /** 保险机构代码（唯一固定值：000166） */
    private String bxjgdm;

    /** 保险机构名称（唯一固定值：弘康人寿保险股份有限公司） */
    private String bxjgmc;

    /** 再保险合同号码 */
    private String zbxhthm;

    /** 再保险合同名称 */
    private String zbxhtmc;

    /** 合同分类（唯一固定值：分出合同） */
    private String htfl;

    /** 合同附约类型（合同,附约） */
    private String htfylx;

    /** 再保险附约主合同号 */
    private String zbxfyzhth;

    /** 合同状态（有效,终止） */
    private String htzt;

    /** 巨灾再保合同标志（0=否,1=是） */
    private String jzzbhtbz;

    /** 临分合同标志（0=否,1=是） */
    private String lfhtbz;

    /** 合同签署日期 */
    private String htqsrq;

    /** 合同生效起期 */
    private String htsxqq;

    /** 合同生效止期 */
    private String htsxzq;

    /** 合同类型（唯一固定值：比例合同） */
    private String htlx;

    /** 再保险公司代码 */
    private String zbxgsdm;

    /** 再保险公司名称 */
    private String zbxgsmc;

    /** 原保险公司代码（唯一固定值：000166） */
    private String ybxgsdm;

    /** 原保险公司名称（唯一固定值：弘康人寿保险股份有限公司） */
    private String ybxgsmc;

    /** 再保险经纪人 */
    private String zbxjjr;

    /** 采集日期 */
    private String cjrq;
    
    /**数据报送批次号*/
    private String sjbspch;
    
    /**管理机构*/
    private String managecom;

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
