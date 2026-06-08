package com.reinsurance.query;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.jd.lightning.common.core.domain.BaseQuery;


/**
 * TCedeoutLiabilityContractRelQuery
 *
 * @author admin
 * @date 2024-09-23
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class CedeoutLiabilityContractRelQuery extends BaseQuery {
        private static final long serialVersionUID = 1L;

        /** 主键 */
        private Long id;

        /** 再保方案编码 */

        private String programmeCode;

        /** 再保合同名称 */

        private String programmeName;

        /** 再保公司编码 */

        private String companyCode;

        /** 再保公司名称 */

        private String companyName;

        /** 险种编码 */

        private String riskCode;

        /** 险种名称 */

        private String riskName;

        /** 责任编码 */

        private String liabilityCode;

        /** 责任名称 */

        private String liabilityName;

        /** 再保合约编码 */

        private String contractCode;

        /** 再保合约名称 */

        private String contractName;

        /** 主合约编码 */

        private String mainContractCode;

        /** 主合约名称 */

        private String mainContractName;

        /** 是否删除（0=未删除,1=已删除） */

        private Integer isDel;

        /** 状态（0=有效,1=无效） */

        private Integer status;
}
