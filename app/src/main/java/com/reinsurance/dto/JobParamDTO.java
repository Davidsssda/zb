package com.reinsurance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jd.lightning.common.core.domain.BaseDTO;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.enums.CedeoutEnums;
import cn.hutool.core.date.DateUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 再保批处理执行条件
 * @author wuzichang
 * @version  1.0
 * @date 2024-04-22 17:16:35
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class JobParamDTO extends BaseDTO {
	
	private static final long serialVersionUID = 7821747536288245401L;

    /**批次号*/
	private String batchNo;

    /**批次号执行时间*/
    private String batchDate;

	/**业务类型(0=新单,1=续期,2=保全,3=理赔,4=满期,5=保单失效,6=历史全量分出,7=快照回溯)*/
    @NotNull(message = "业务类型不能为空")
    private Integer busiType;

    /**再保缴费方式 月缴-1 年缴-12*/
    @NotNull(message = "缴费方式不能为空")
    private Integer rsPayIntv;

	/**险种编码*/
    private String riskCode;

    /**开始时间*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "开始时间不能为空")
    private Date startDate;

    /**结束时间*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "结束时间不能为空")
    private Date endDate;

    /**分出计算方式(0=自动,1=手动)*/
    @NotNull(message = "计算方式不能为空")
    private Integer calcType;

    /**执行人（默认执行人）*/
    private String executor = "system";
    
    /**执行时间*/
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date executeDate;

    private Boolean isSuccess;
    
    
    public JobParamDTO(){
    	this.endDate = DateUtil.yesterday();
    	this.startDate = DateUtil.yesterday();
    	this.calcType = CedeoutEnums.执行方式_自动.getValue();
    	this.executeDate = DateUtils.getNowDate();
    }
}
