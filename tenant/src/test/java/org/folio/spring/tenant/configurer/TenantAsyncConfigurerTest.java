package org.folio.spring.tenant.configurer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.getField;

import org.folio.spring.tenant.config.TenantAsyncConfig;
import org.folio.spring.tenant.decorator.TenantTaskDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@ExtendWith(MockitoExtension.class)
public class TenantAsyncConfigurerTest {

  @Mock
  private TenantAsyncConfig tenantAsyncConfig;

  private TenantAsyncConfigurer tenantAsyncConfigurer;

  @BeforeEach
  void beforeEach() {

    tenantAsyncConfigurer = new TenantAsyncConfigurer(tenantAsyncConfig);
  }

  @Test
  void getAsyncExecutorWorksTest() {

    final int corePoolSize = 1;
    final int maxPoolSize = 2;
    final int queueCapacity = 3;
    final String threadNamePrefix = "prefix_name";

    when(tenantAsyncConfig.getCorePoolSize()).thenReturn(corePoolSize);
    when(tenantAsyncConfig.getMaxPoolSize()).thenReturn(maxPoolSize);
    when(tenantAsyncConfig.getQueueCapacity()).thenReturn(queueCapacity);
    when(tenantAsyncConfig.getThreadNamePrefix()).thenReturn(threadNamePrefix);

    final Object bean = tenantAsyncConfigurer.getAsyncExecutor();

    assertNotNull(bean);
    assertEquals(ThreadPoolTaskExecutor.class.getSimpleName(), bean.getClass().getSimpleName());

    final ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) bean;

    assertEquals(corePoolSize, executor.getCorePoolSize());
    assertEquals(maxPoolSize, executor.getMaxPoolSize());
    assertEquals(queueCapacity, executor.getQueueCapacity());
    assertEquals(threadNamePrefix, executor.getThreadNamePrefix());

    final Object decorator = getField(executor, "taskDecorator");

    assertNotNull(decorator);
    assertEquals(TenantTaskDecorator.class.getSimpleName(), decorator.getClass().getSimpleName());
  }

}
