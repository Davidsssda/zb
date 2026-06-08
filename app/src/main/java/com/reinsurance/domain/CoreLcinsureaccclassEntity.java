package com.reinsurance.domain;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CoreLcinsureaccclassEntity {

    /**
     * 账户号
     */
    private String insuaccno;

    /**
     * 份数
     */
    private BigDecimal unitcount;

}
