package com.reinsurance.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CedeoutFacultativeCedeoutTypeDTO {

    /** 方案编码 */
    private String programmeCode;

    @NotNull(message = "分保方式不能为空")
    private Integer type;

    @NotEmpty(message = "请勾选数据后操作")
    private List<Long> ids;

}
