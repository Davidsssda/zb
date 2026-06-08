package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 险种配置进度对象 t_risk_config_schedule
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class RiskConfigScheduleDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    private Long id;

    /** 险种编码 */
    @Excel(name = "险种编码")
    private String riskCode;

    /** 险种名称 */
    @Excel(name = "险种名称")
    private String riskName;

    /** 节点编码 */
    @Excel(name = "节点编码")
    private Long nodeCode;

    /** 节点名称 */
    @Excel(name = "节点名称")
    private String nodeName;

    /** 状态（0=有效,1=无效） */
    private Integer status;

    /** 配置节点状态  1：配置完成绿色 2：无需配置灰色 3：未配置红色
     **/
    @Excel(name = "状态", readConverterExp = "1：配置完成绿色 2：无需配置灰色 3：未配置红色")
    private Integer configStepStatus;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;

    /** 是否分出 0是 1否 **/
    private Integer isCedeOut;
}
