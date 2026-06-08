package com.reinsurance.domain;

import lombok.Data;

@Data
public class CoreLmriskAppProdEntity {

    /** 险种编码 */
    private String riskcode;

    /** 险种名称 */
    private String riskname;

    /** 险种类型 3投连险，4万能险，其余传统险 */
    private String risktype3;

}
