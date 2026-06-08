package com.reinsurance.dto;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.annotation.Excel.Type;
import com.jd.lightning.common.core.domain.BaseDTO;
import com.reinsurance.enums.BasicDataEnums.ReportPushStatus;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * East再保产品信息对象
 *
 * @author admin
 * @date 2025-03-05
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsEastZbcpxxbDTO extends BaseDTO {
    
	private static final long serialVersionUID = -3672978776191992374L;

	/** 自增主键 */
    private Long id;

    /** 流水号 */
    @Excel(name = "流水号", type=Type.EXPORT)
    private String lsh;

    /** 保险机构代码（唯一固定值：000166） */
    @Excel(name = "保险机构代码")
    private String bxjgdm;

    /** 保险机构名称（唯一固定值：弘康人寿保险股份有限公司） */
    @Excel(name = "保险机构名称")
    private String bxjgmc;

    /** 再保险合同号码 */
    @Excel(name = "再保险合同号码")
    private String zbxhthm;

    /** 再保险合同名称 */
    @Excel(name = "再保险合同名称")
    private String zbxhtmc;

    /** 合同附约类型（合同,附约） */
    @Excel(name = "合同附约类型")
    private String htfylx;

    /** 再保险附约主合同号 */
    @Excel(name = "再保险附约主合同号")
    private String zbxfyzhth;

    /** 险种编码 */
    @Excel(name = "险种编码")
    private String xzbm;

    /** 险种简称 */
    @Excel(name = "险种简称")
    private String xzjc;

    /** 团个性质（个人,团体） */
    @Excel(name = "团个性质")
    private String tgxz;

    /** 险类 */
    @Excel(name = "险类")
    private String xl;

    /** 责任代码 */
    @Excel(name = "责任代码")
    private String zrdm;

    /** 责任名称 */
    @Excel(name = "责任名称")
    private String zrmc;

    /** 再保险公司代码 */
    @Excel(name = "再保险公司代码")
    private String zbxgsdm;

    /** 再保险公司名称 */
    @Excel(name = "再保险公司名称")
    private String zbxgsmc;

    /**分保序号*/
    @Excel(name = "分保序号")
    private String fbxh;
    
    /** 分保方式（枚举值：溢额（YRT）；成数（YRT）；成数溢额混合（YRT）；共保；超赔；超额赔付率） */
    @Excel(name = "分保方式")
    private String fbfs;

    /** 保险期限类型 */
    @Excel(name = "保险期限类型")
    private String bxqxlx;

    /** 自留额 */
    @Excel(name = "自留额")
    private String zle;

    /** 自留比例 */
    @Excel(name = "自留比例")
    private String zlbl;

    /** 分保比例 */
    @Excel(name = "分保比例")
    private String fbbl;

    /** 再保人参与份额比例 */
    @Excel(name = "再保人参与份额比例")
    private String zbrcyfebl;

    /** 采集日期 */
    @Excel(name = "采集日期")
    private String cjrq;
    
    /**数据报送批次号*/
    @Excel(name = "数据报送批次号", type=Type.EXPORT)
    private String sjbspch;
    
    /**管理机构*/
    @Excel(name = "管理机构", type=Type.EXPORT)
    private String managecom;

    /** 所属年份 */
    @Excel(name = "所属年份")
    private Integer reportYear;

    /** 所属月份 */
    @Excel(name = "所属月份")
    private Integer reportMonth;
    
    /** 所属账期 */
    private String accountPeriod;

    /** 数据来源（0=系统,1=人工） */
    @Excel(name = "数据来源", type=Type.EXPORT, dictType = "regulator_report_data_source")
    private Integer dataSource;

    /** 推送状态（0=未推送,1=已推送） */
    @Excel(name = "推送状态", type=Type.EXPORT, dictType = "regulator_report_push_status")
    private Integer pushStatus = ReportPushStatus.未推送.getCode();

    /** 推送日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "推送日期", type=Type.EXPORT, width = 30, dateFormat = "yyyy-MM-dd")
    private Date pushDate;

    /** 推送人 */
    @Excel(name = "推送人", type=Type.EXPORT)
    private String pushBy;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;
}
