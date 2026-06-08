package com.reinsurance.query;


import com.jd.lightning.common.core.domain.BaseQuery;
import com.reinsurance.enums.CedeoutEnums;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 分出账单查询对象
 * @author wzcking
 * @date 2024-05-29 11:03:12
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class DwsReinsuTradeBillDetailQuery extends BaseQuery{
	
	private static final long serialVersionUID = 3211400336602312854L;
	
	/** 保单类型(1=个险,2=团险) */
    private Integer contType;
    
	/** 个单合同号码 */
    private String contNo;

    /** 险种号 */
    private String polNo;
    
	/** 被保险人客户号 */
    private String insuredNo;

    /** 被保险人姓名 */
    private String insuredName;
    
    /** 状态(0=有效,1=无效) */
    private Integer status = CedeoutEnums.状态_有效.getValue();
    
    /** 分出计算状态(0=未计算,1=成功,2=失败,3=忽略) */
    private Integer calcStatus = CedeoutEnums.计算状态_成功.getValue();
    
    /** 是否调整过(0=否,1=是) */
    private Integer adjustStatus;
    
    /**账单确认状态(0=未确认, 1=已确认)*/
    private Integer billConfirmStatus;
}
