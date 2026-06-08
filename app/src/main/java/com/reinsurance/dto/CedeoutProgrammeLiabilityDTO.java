package com.reinsurance.dto;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 再保分出方案责任对象 t_cedeout_programme_liability
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class CedeoutProgrammeLiabilityDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    /** 虚拟合同编码 */
    @Excel(name = "虚拟合同编码")
    private String virtualCode;

    private Long programmeId;

    /** 方案编码 */
    @Excel(name = "方案编码")
    private String programmeCode;

    /** 险种编码 */
    @Excel(name = "险种编码")
    @NotNull(groups = {CedeoutProgrammeDTO.Update.class, CedeoutProgrammeDTO.Add.class},message = "险种编码不能为空")
    private String riskCode;

    /** 险种名称 */
    @Excel(name = "险种名称")
    @NotNull(groups = {CedeoutProgrammeDTO.Update.class, CedeoutProgrammeDTO.Add.class},message = "险种名称不能为空")
    private String riskName;

    /** 责任编码 */
    @Excel(name = "责任编码")
    @NotNull(groups = {CedeoutProgrammeDTO.Update.class, CedeoutProgrammeDTO.Add.class},message = "责任编码不能为空")
    private String liabilityCode;

    /** 责任名称 */
    @Excel(name = "责任名称")
    @NotNull(groups = {CedeoutProgrammeDTO.Update.class, CedeoutProgrammeDTO.Add.class},message = "责任名称不能为空")
    private String liabilityName;

    /** 匹配开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "匹配开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @NotNull(groups = {CedeoutProgrammeDTO.Update.class, CedeoutProgrammeDTO.Add.class},message = "匹配开始日期不能为空")
    private Date startDate;

    /** 匹配结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "匹配结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @NotNull(groups = {CedeoutProgrammeDTO.Update.class, CedeoutProgrammeDTO.Add.class},message = "匹配结束日期不能为空")
    private Date endDate;

    /** 日期匹配保单属性 */
    @Excel(name = "日期匹配保单属性")
    @NotNull(groups = {CedeoutProgrammeDTO.Update.class, CedeoutProgrammeDTO.Add.class},message = "日期匹配保单属性不能为空")
    private String mateDateColumn;

    /** 再保合同编码;多个以逗号分隔 */
    @Excel(name = "再保合同编码;多个以逗号分隔")
    private String contractCode;

    /** 状态（0=有效,1=无效） */
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

    private String getDutyCode;

}
