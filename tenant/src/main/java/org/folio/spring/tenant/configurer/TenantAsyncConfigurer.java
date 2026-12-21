package org.folio.spring.tenant.configurer;

import java.util.concurrent.Executor;
import org.folio.spring.tenant.config.TenantAsyncConfig;
import org.folio.spring.tenant.decorator.TenantTaskDecorator;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Customize the asynchronous behaviors, adding tenant schema support.
 */
@Configuration
@EnableAsync
public class TenantAsyncConfigurer implements AsyncConfigurer {

  private final TenantAsyncConfig tenantAsyncConfig;

  /**
   * Initializer.
   *
   * @param tenantAsyncConfig The tenant asynchronous config.
   */
  public TenantAsyncConfigurer(TenantAsyncConfig tenantAsyncConfig) {

    this.tenantAsyncConfig = tenantAsyncConfig;
  }

  @Override
  public Executor getAsyncExecutor() {

    final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

    executor.setCorePoolSize(tenantAsyncConfig.getCorePoolSize());
    executor.setMaxPoolSize(tenantAsyncConfig.getMaxPoolSize());
    executor.setQueueCapacity(tenantAsyncConfig.getQueueCapacity());
    executor.setThreadNamePrefix(tenantAsyncConfig.getThreadNamePrefix());
    executor.setTaskDecorator(new TenantTaskDecorator());
    executor.initialize();

    return executor;
  }

}
