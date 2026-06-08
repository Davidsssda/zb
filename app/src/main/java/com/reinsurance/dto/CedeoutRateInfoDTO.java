package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 费率信息对象 t_cedeout_rate_info
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class CedeoutRateInfoDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    @NotNull(groups = {CedeoutRateInfoDTO.Update.class}, message = "主键ID不能为空")
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    /** 费率表编码 */
    @Excel(name = "费率表编码")
    private String rateCode;

    /** 费率表名称 */
    @Excel(name = "费率表名称")
    @NotNull(groups = {CedeoutRateInfoDTO.Update.class, CedeoutRateInfoDTO.Add.class}, message = "费率表名称不能为空")
    @Length(min = 2, max = 20)
    private String rateName;

    /** 费率表类型（1=佣金率表,2=折扣率,3=费率,4=生命表) */
    @NotNull(groups = {CedeoutRateInfoDTO.Update.class, CedeoutRateInfoDTO.Add.class}, message = "费率表类型不能为空")
    @Excel(name = "费率表类型", dictType = "rate_type")
    private Integer rateType;

    /** 导入状态（0=未导入,1=已导入） */
    @Excel(name = "导入状态", readConverterExp = "0=未导入,1=已导入")
    private Integer importStatus;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

    /** 被保险人年龄 */
    @Excel(name = "被保险人年龄")
    private Long insuredAge;

    /** 被保险人性别（0=男,1=女） */
    @Excel(name = "被保人性别 1:男,2:女")
    private Integer insuredSex;

    /** 保单年度 */
    @Excel(name = "保单年度")
    private Long policyYear;

    /** 费率值 */
    @Excel(name = "费率值")
    private BigDecimal rateValue;

    /** 预留字段1 */
    @Excel(name = "预留字段1")
    private Long extends1;

    /** 预留字段2 */
    @Excel(name = "预留字段2")
    private String extends2;

    /** 预留字段3 */
    @Excel(name = "预留字段3")
    private BigDecimal extends3;

    /** 预留字段4 */
    @Excel(name = "预留字段4")
    private String extends4;

    /** 预留字段5 */
    @Excel(name = "预留字段5")
    private String extends5;

    public interface Update {
    }
    public interface Add {
    }
}
