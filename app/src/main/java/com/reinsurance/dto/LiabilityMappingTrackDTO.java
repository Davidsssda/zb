package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保责任映射轨迹对象 t_liability_mapping_track
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class LiabilityMappingTrackDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 轨迹Id */
    private Long trackId;

    /** 业务表Id */
    private Long id;

    /** 批次号 */
    @Excel(name = "批次号")
    private String batchNo;

    /** 版本号 */
    @Excel(name = "版本号")
    private Long version;

    /** 险种编码 */
    @Excel(name = "险种编码")
    private String riskCode;

    /** 核心责任编码 */
    @Excel(name = "核心责任编码")
    private String lisLiabilityCode;

    /** 核心责任名称 */
    @Excel(name = "核心责任名称")
    private String lisLiabilityName;

    /** 再保责任编码 */
    @Excel(name = "再保责任编码")
    private String rsLiabilityCode;

    /** 再保责任名称 */
    @Excel(name = "再保责任名称")
    private String rsLiabilityName;

    /** 理赔责任编码 */
    @Excel(name = "理赔责任编码")
    private String clLiabilityCode;

    /** 理赔责任名称 */
    @Excel(name = "理赔责任名称")
    private String clLiabilityName;

    /** 监管责任编码 */
    @Excel(name = "监管责任编码")
    private String supLiabilityCode;

    /** 监管责任名称 */
    @Excel(name = "监管责任名称")
    private String supLiabilityName;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    @Excel(name = "是否删除", readConverterExp = "0=未删除,1=已删除")
    private Integer isDel;

}
