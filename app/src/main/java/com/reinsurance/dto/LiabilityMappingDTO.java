package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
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
@ApiModel("再保责任映射--实体")
@Data
@EqualsAndHashCode(callSuper=true)
public class LiabilityMappingDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("版本号")
    private Long version;

    @ApiModelProperty("险种编码，字典：core_insurance_type")
    @Excel(name = "险种编码")
    private String riskCode;

    @ApiModelProperty("核心责任编码")
    @Excel(name = "核心责任编码")
    private String lisLiabilityCode;

    @ApiModelProperty("核心责任名称")
    @Excel(name = "核心责任名称")
    private String lisLiabilityName;

    @ApiModelProperty("再保责任编码")
    @Excel(name = "再保责任编码")
    private String rsLiabilityCode;

    @ApiModelProperty("再保责任名称")
    @Excel(name = "再保责任名称")
    private String rsLiabilityName;

    @ApiModelProperty("理赔责任编码")
    @Excel(name = "理赔责任编码")
    private String clLiabilityCode;

    @ApiModelProperty("理赔责任名称")
    @Excel(name = "理赔责任名称")
    private String clLiabilityName;

    @ApiModelProperty("监管责任编码")
    @Excel(name = "监管责任编码")
    private String supLiabilityCode;

    @ApiModelProperty("监管责任名称")
    @Excel(name = "监管责任名称")
    private String supLiabilityName;

    @ApiModelProperty("状态，字典：rlm_status")
    @Excel(name = "状态", dictType = "rlm_status")
    private Integer status;

    /** 是否删除 */
    private Integer isDel;

}
