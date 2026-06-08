package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 分保责任对象 t_cedeout_liability
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class CedeoutLiabilityDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    @NotNull(groups = {CedeoutLiabilityDTO.Update.class}, message = "主键ID不能为空")
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    /** 累计风险编码 */
    @Excel(name = "累计风险编码")
    private String addupRiskCode;

    /** 累计风险名称 */
    @Excel(name = "累计风险名称")
    @NotNull(groups = {CedeoutLiabilityDTO.Update.class, CedeoutLiabilityDTO.Add.class}, message = "累计风险名称不能为空")
    @Length(min = 2, max = 20)
    private String addupRiskName;

    /** 最大自留额标准 */
    @Excel(name = "最大自留额标准")
    private BigDecimal maxSelfAmount;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    @NotNull(groups = {CedeoutLiabilityDTO.Update.class, CedeoutLiabilityDTO.Add.class}, message = "状态不能为空")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

    public interface Update {
    }
    public interface Add {
    }
}
