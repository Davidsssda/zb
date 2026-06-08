package com.reinsurance.core.config;

import com.jd.lightning.flowable.flow.StaticTenantInfoHolder;
import org.flowable.common.engine.impl.cfg.multitenant.TenantInfoHolder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * flowable 多租户配置
 * @author wzcking
 *
 */
@Configuration
public class FlowableConfig {

    @Bean
    public TenantInfoHolder tenantInfoHolder() {
        return new StaticTenantInfoHolder("reinsurance");
    }

}