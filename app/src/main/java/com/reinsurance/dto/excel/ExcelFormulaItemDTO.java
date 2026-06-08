package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 计算项配置
 */
@ApiModel("计算项配置--实体")
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelFormulaItemDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "计算项名称")
    private String itemName;

    @Excel(name = "计算项英文名称")
    private String itemEn;

    @Excel(name = "计算项编码")
    private String itemCode;

    @Excel(name = "算法类型", dictType = "formula_item_formula_type")
    private Integer formulaType;

    @Excel(name = "计算项解释")
    private String itemExplain;

    @Excel(name = "状态", dictType = "formula_item_status")
    private Integer status;

}
