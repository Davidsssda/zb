package com.reinsurance.query;

import com.jd.lightning.common.core.domain.BaseQuery;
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
@ApiModel("计算项配置--查询参数")
@Data
@EqualsAndHashCode(callSuper=true)
public class FormulaItemQuery extends BaseQuery
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    @ApiModelProperty("计算项编码")
    private String itemCode;

    @ApiModelProperty("计算项名称")
    private String itemName;

    @ApiModelProperty("计算项英文名称")
    private String itemEn;

    @ApiModelProperty("计算项解释")
    private String itemExplain;

    @ApiModelProperty("算法类型，字典：formula_item_formula_type")
    private Integer formulaType;

    @ApiModelProperty("状态，字典：formula_item_status")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;

}
