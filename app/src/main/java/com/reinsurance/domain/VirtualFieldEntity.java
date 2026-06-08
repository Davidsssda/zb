package com.reinsurance.domain;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.finance.common.entity.BaseEntity;
import com.jd.lightning.common.utils.DateUtils;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
public class VirtualFieldEntity extends BaseEntity{
	
	private static final long serialVersionUID = -6117860573328138837L;
	
	/** 提数日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date getDate = DateUtils.getNowDate();

    /** 提数时间 */
    private String getTime = DateUtils.getTime().substring(11);

    /** 所属账期 */
    private Integer accountPeriod = Integer.valueOf(DateUtils.dateTime().substring(0, 6));

    /** 账单日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date accountDate = DateUtils.getNowDate();
    
    /**id集合以逗号分隔*/
    private String ids;
    
    /**保全记录的险种号*/
    private String edorPolNo;
    
    /**保全记录的被保险人号*/
    private String edorInsuredNo;
    
	/** 给付责任编码集合（表中不存在该字段） */
    private String getDutyCodes;

    /** 给付责任名称集合（表中不存在该字段） */
    private String getDutyNames;
    
    /** 再保责任编码（表中不存在该字段） */
    private String liabilityCode;

    /** 再保责任名称（表中不存在该字段） */
    private String liabilityName;
    
	protected Integer pageSize;
	
	protected Integer startRows;
	
	/**mysql配置类数据库名*/
	protected String mysqlBaseName;
	
	/**公共数仓库名*/
	protected String dataWarehouseName;
	
	/**方案编码*/
	protected String programmeCode;
	
	/** 分出月份(年交为0，月交为具体月份) */
    private Integer contMonth;
	
	public VirtualFieldEntity() {
		
	}
	
	public VirtualFieldEntity(String mysqlBaseName, String dataWarehouseName) {
		this.mysqlBaseName = mysqlBaseName;
		this.dataWarehouseName = dataWarehouseName;
	}
}
