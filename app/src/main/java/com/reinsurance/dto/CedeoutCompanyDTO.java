package com.reinsurance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 再保公司对象 t_cedeout_company
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class CedeoutCompanyDTO extends BaseDTO
{
    private static final long serialVersionUID = 1L;

    /** 主键自增 */
    @NotNull(groups = {CedeoutCompanyDTO.Update.class}, message = "主键ID不能为空")
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 版本号 */
    private Long version;

    /** 公司编码 */
    @Excel(name = "公司编码")
    @NotNull(groups = {CedeoutCompanyDTO.Update.class, CedeoutCompanyDTO.Add.class}, message = "公司编码能为空")
    @Length(min = 1, max = 20)
    private String companyCode;

    /** 公司简称 */
    @Excel(name = "公司简称")
    @NotNull(groups = {CedeoutCompanyDTO.Update.class, CedeoutCompanyDTO.Add.class}, message = "公司简称不能为空")
    @Length(min = 2, max = 20)
    private String companyAbbr;

    /** 公司全称 */
    @Excel(name = "公司全称")
    @NotNull(groups = {CedeoutCompanyDTO.Update.class, CedeoutCompanyDTO.Add.class}, message = "公司全称不能为空")
    @Length(min = 2, max = 20)
    private String companyName;

    /** 中保信编码 */
    @Excel(name = "中保信编码")
    private String cbiCode;

    /** 财务编码 */
    @Excel(name = "财务编码")
    private String financeCode;

    /** 信用评级 */
    @Excel(name = "信用评级")
    private String ratingValue;

    /** 评级机构 */
    @Excel(name = "评级机构")
    private String ratingOrg;

    /** 评级时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "评级时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date ratingDate;

    /** 是否境外（0=否,1=是） */
    @Excel(name = "是否境外", readConverterExp = "0=否,1=是")
    private Integer overseas;

    /** 起始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "起始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startDate;

    /** 截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "截止时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endDate;

    /** 状态（0=有效,1=无效） */
    @Excel(name = "状态", readConverterExp = "0=有效,1=无效")
    private Integer status;

    /** 是否删除（0=未删除,1=已删除） */
    private Integer isDel;
    public interface Update {
    }
    public interface Add {
    }
}
