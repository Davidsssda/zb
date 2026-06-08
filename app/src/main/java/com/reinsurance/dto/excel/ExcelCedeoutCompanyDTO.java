package com.reinsurance.dto.excel;

import cn.hutool.core.date.DatePattern;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;

/**
 * 再保公司信息维护
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ExcelCedeoutCompanyDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    @Excel(name = "版本号")
    private Long version;

    @Excel(name = "公司编码")
    private String companyCode;

    @Excel(name = "公司简称")
    private String companyAbbr;

    @Excel(name = "公司全称")
    private String companyName;

    @Excel(name = "中保信编码")
    private String cbiCode;

    @Excel(name = "财务编码")
    private String financeCode;

    @Excel(name = "信用评级")
    private String ratingValue;

    @Excel(name = "评级机构")
    private String ratingOrg;

    @Excel(name = "评级时间", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date ratingDate;

    @Excel(name = "是否境外", dictType = "is_overseas")
    private Integer overseas;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "起始时间", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "截止时间", width = 40, dateFormat = DatePattern.NORM_DATETIME_PATTERN)
    private Date endDate;

    @Excel(name = "状态", dictType = "cedeout_company_status")
    private Integer status;

}
