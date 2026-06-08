package com.reinsurance.query;

import java.util.Date;
import java.util.List;

import com.jd.lightning.common.core.domain.BaseQuery;
import com.reinsurance.enums.CedeoutEnums;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 再保报表数据查询对象
 *
 * @author admin
 * @date 2024-06-12
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class ReInsuranceReportDataQuery extends BaseQuery {
	
	private static final long serialVersionUID = -4122617920753254841L;
	
	/** 计算状态(0=未计算,1=成功,2=失败,3=忽略) */
    private Integer calcStatus = CedeoutEnums.计算状态_成功.getValue();
    
	/**账单起始日期*/
	private Date accountStartDate;
	
	/**账单截止日期*/
	private Date accountEndDate;

	/** 险种编码 */
	private String riskCode;

	/** 险种编码名称 */
	private String riskName;

	/** 数据类型(0=分出,1=摊回) */
	private Integer dataType;

	/** 业务类型 */
	private Integer busiType;

	/** 报表数据类型 */
	private Integer reportDataType;

	/**输出列*/
	private List<String> outputColumnList;
	
	/**分组列*/
	private List<String> groupColumnList;
	
	/**聚合列*/
	private List<String> summaryColumnList;
    
}
