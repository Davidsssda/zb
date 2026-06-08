package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 公式项对象 t_formula_item
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@ApiModel("计算项配置--实体")
@Data
@EqualsAndHashCode(callSuper=true)
public class FormulaItemDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("版本号")
    private Long version;

    @ApiModelProperty("计算项名称")
    @Excel(name = "计算项名称")
    private String itemName;

    @ApiModelProperty("计算项英文名称")
    @Excel(name = "计算项英文名称")
    private String itemEn;

    @ApiModelProperty("计算项编码")
    @Excel(name = "计算项编码")
    private String itemCode;

    @ApiModelProperty("算法类型，字典：formula_item_formula_type")
    @Excel(name = "算法类型", dictType = "formula_item_formula_type")
    private Integer formulaType;

    @ApiModelProperty("计算项解释")
    @Excel(name = "计算项解释")
    private String itemExplain;

    @ApiModelProperty("状态，字典：formula_item_status")
    @Excel(name = "状态", dictType = "formula_item_status")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;

}
