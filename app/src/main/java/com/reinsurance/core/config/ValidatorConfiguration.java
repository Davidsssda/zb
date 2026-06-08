package com.reinsurance.core.config;

import org.hibernate.validator.HibernateValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.validation.Validation;

/**
 * Spring Validation默认会校验完所有字段，然后才抛出异常。
 * 开启Fali Fast模式，一旦校验失败就立即返回。
 */
@Configuration
public class ValidatorConfiguration {

    @Bean
    public javax.validation.Validator validator() {
        return Validation.byProvider(HibernateValidator.class)
                .configure() // 开始配置
                .failFast(true) // 配置快速失败
                .buildValidatorFactory() // 构建Validator工厂
                .getValidator(); // 从Validator工厂中获取Validator对象
    }
}
