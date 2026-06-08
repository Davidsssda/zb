package com.reinsurance.dto.excel;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 再保方案维护
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutProgrammeDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "虚拟合同编码")
    private String virtualCode;

    @Excel(name = "方案编码")
    private String programmeCode;

    @Excel(name = "方案名称")
    private String programmeName;

    @Excel(name = "分保方案类型", dictType = "re_cedeout_type")
    private Integer cedeoutType;

    /** 累计风险编码 */
    @Excel(name = "累计风险编码")
    private String addupRiskCode;

    @Excel(name = "分出模式", dictType = "re_cedeout_mode")
    private Integer cedeoutMode;

    @Excel(name = "分出方式", dictType = "re_cedeout_way")
    private Integer cedeoutWay;

    @Excel(name = "分保公司数")
    private Integer cedeoutCompanyNum;

    @Excel(name = "溢额层数")
    private Integer excessLevel;

    @Excel(name = "累计风险保额方式", dictType = "re_addup_amount_type")
    private Integer addupAmountType;

    @Excel(name = "缴费频率", dictType = "re_pay_intv")
    private String payIntv;

    @Excel(name = "第一层级溢额类型", dictType = "re_excess_type")
    private Integer firstExcessType;

    @Excel(name = "第一层级溢额值")
    private BigDecimal firstExcessValue;

    @Excel(name = "第二层级溢额类型", dictType = "re_excess_type")
    private Integer secondExcessType;

    @Excel(name = "第二层级溢额值")
    private BigDecimal secondExcessValue;

    @Excel(name = "分保比例")
    private BigDecimal cedeoutScale;

    @Excel(name = "状态", dictType = "re_programme_status")
    private Integer status;

}
