package com.reinsurance.dto;

import java.util.Date;
import java.util.List;

import com.jd.lightning.common.core.domain.BaseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 删除再保分出/摊回数据操作类
 * @author wzcking
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DeleteDwsReinsuTradeDTO extends BaseDTO{
	
	private static final long serialVersionUID = -3672499777416771047L;
	
	/**批次号*/
	private String batchNo;
	
	/**业务类型*/
	private Integer busiType;
	
	/**险种编码*/
    private String riskCode;
	
	/**源是否删除标识*/
	private Integer srouceIsDel;
	
	/**新是否删除标识*/
	private Integer targetIsDel;
	
	/**方案编码*/
	private String programmeCode;
	
	/**保全项目编码*/
	private List<String> edorTypes;
	
	/**保单创建起始日期*/
	private Date contStartMakeDate;
	
	/**保单创建截止日期*/
	private Date contEndMakeDate;
	
	/**保单周年日起始日期*/
	private Date contAnniversaryStartDate;
	
	/**保单周年日截止日期*/
	private Date contAnniversaryEndDate;
	
	/**业务发生日起始日期*/
	private Date busiOccurStartDate;
	
	/**业务发生日截止日期*/
	private Date busiOccurEndDate;
	
	/**保全创建起始日期*/
	private Date edorStartMakeDate;
	
	/**保全创建截止日期*/
	private Date edorEndMakeDate;
	
	/**失效起始日期*/
	private Date invalidStartDate;
	
	/**失效截止日期*/
	private Date invalidEndDate;
	
}
