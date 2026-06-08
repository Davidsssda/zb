package com.reinsurance.core.config.customDictHandler;

import cn.hutool.core.map.MapUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.util.Map;

@Documented
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SysDict {

    /** 字典类型 */
    String dictType() default "";

    /** 字典类型 */
    class DictType {
        /** 用户字典，编码 + 名称 */
        public static final String SYS_USER = "sys_user";
        /** 核心险种编码字典，编码 + 名称 */
        public static final String CORE_INSURANCE_TYPE = "core_insurance_type";
        /** 核心责任编码字典，编码 + 名称 */
        public static final String CORE_INSURANCE_LIABILITY = "core_insurance_liability";
        /** 险种责任信息维护 - 再保责任字典，编码 + 名称 */
        public static final String RISK_LIABILITY_REINSURANCE_DUTY = "risk_liability_reinsurance_duty";
        /** 计算项名称字典，名称 + 名称，不需要编码 */
        public static final String FORMULA_ITEM_NAME = "formula_item_name";
        /** 公式名称字典，名称 + 名称，不需要编码 */
        public static final String FORMULA_NAME = "formula_name";
        /** 公式编码字典，编码 + 编码，不需要名称 */
        public static final String FORMULA_CODE = "formula_code";
        /** 方案编码字典，编码 + 名称 */
        public static final String INSURANCE_PROGRAMME = "insurance_programme";
    }

    /** bean缓存 */
    @Data
    @AllArgsConstructor
    class BeanMethod {
        public static final Map<String, BeanMethod> dictMethodMap = MapUtil.newConcurrentHashMap();
        private Object bean;
        private Method method;
    }

}
