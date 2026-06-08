package com.reinsurance.domain;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.core.domain.BaseEntity;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.enums.CedeoutEnums;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
public class DwsPolicyStateEntity extends BaseEntity {
	
	private static final long serialVersionUID = 8817369744674088873L;
	
	/** 业务类型(0=新单,1=续期,2=保全,3=理赔,4=满期,5=失效) */
    private Integer busiType = CedeoutEnums.业务类型_失效.getValue();
    
    /** 数据类型(0=分出,1=摊回) */
    private Integer dataType = CedeoutEnums.数据类型_摊回.getValue();

    /** 保单类型(1=个险,2=团险) */
    private Integer contType = CedeoutEnums.保单类型_个单.getValue();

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
    
    /**唯一键*/
    private String uniqueKey;
    
    /** 个单合同号码 */
    private String contNo;

    /** 险种号 */
    private String polNo;
    
    /** 被保险人客户号 */
    private String insuredNo;
    
    /**状态类别（Terminate=终止, Available=中止）*/
    private String stateType;
    
    /**状态记录是否有效(0=有效,1=失效)*/
    private String stateState;
    
    /**终止原因（01=满期终止,02=退保终止,03=解约终止,04=理赔终止,05=协退终止,06=犹退终止,07=失效终止,08=其他终止,09=贷款终止,11=合规挂起失效,13=客权中止失效,14=合规解挂）*/
    private String stateReason;
    
    /** 业务发生日 stateStartDate */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date busiOccurDate;
    
    /** 业务发生时间(busiOccurDate + stateMakeTime) */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date busiOccurTime;
    
    /**状态开始时间*/
    private Date stateStartDate;

    /**状态结束时间*/
    private Date stateEndDate;

    /**状态创建日期*/
    private Date stateMakeDate;

    /**状态创建时间*/
    private String stateMakeTime;
    
    
}
