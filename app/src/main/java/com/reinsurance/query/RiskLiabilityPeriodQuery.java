package com.reinsurance.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

import com.jd.lightning.common.core.domain.BaseQuery;


/**
 * 险种责任保险期间关系对象
 *
 * @author admin
 * @date 2025-03-05
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class RiskLiabilityPeriodQuery extends BaseQuery {
    
	private static final long serialVersionUID = 2237604782438778260L;

	/** 主键自增 */
    private Long id;

    /** 险种编码 */
    private String riskCode;

    /** 险种名称 */
    private String riskName;

    /** 责任编码 */
    private String liabilityCode;

    /** 责任名称 */
    private String liabilityName;

    /** 保险期限类型编码 */
    private String periodTypeCode;

    /** 保险期限类型名称 */
    private String periodTypeName;
}
