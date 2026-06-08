package com.reinsurance.query;

import com.jd.lightning.common.core.domain.BaseQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保责任映射对象 t_liability_mapping
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@ApiModel("再保责任映射--查询参数")
@Data
@EqualsAndHashCode(callSuper=true)
public class LiabilityMappingQuery extends BaseQuery
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    @ApiModelProperty("险种编码，字典：core_insurance_type")
    private String riskCode;

    @ApiModelProperty("核心责任编码")
    private String lisLiabilityCode;

    @ApiModelProperty("核心责任名称")
    private String lisLiabilityName;

    @ApiModelProperty("再保责任编码")
    private String rsLiabilityCode;

    @ApiModelProperty("再保责任名称")
    private String rsLiabilityName;

    @ApiModelProperty("理赔责任编码")
    private String clLiabilityCode;

    @ApiModelProperty("理赔责任名称")
    private String clLiabilityName;

    @ApiModelProperty("监管责任编码")
    private String supLiabilityCode;

    @ApiModelProperty("监管责任名称")
    private String supLiabilityName;

    @ApiModelProperty("状态，字典：rlm_status")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;

}
