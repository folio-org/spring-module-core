package org.folio.spring.tenant.config;

import static org.folio.spring.test.mock.MockMvcConstant.INT_VALUE;
import static org.folio.spring.test.mock.MockMvcConstant.VALUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.util.ReflectionTestUtils.getField;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TenantAsyncConfigTest {

  private TenantAsyncConfig tenantAsyncConfig;

  @BeforeEach
  void beforeEach() {
    tenantAsyncConfig = new TenantAsyncConfig();
  }

  @Test
  void getCorePoolSizeWorksTest() {

    setField(tenantAsyncConfig, "corePoolSize", INT_VALUE);

    assertEquals(INT_VALUE, tenantAsyncConfig.getCorePoolSize());
  }

  @Test
  void getMaxPoolSizeWorksTest() {

    setField(tenantAsyncConfig, "maxPoolSize", INT_VALUE);

    assertEquals(INT_VALUE, tenantAsyncConfig.getMaxPoolSize());
  }

  @Test
  void getQueueCapacityWorksTest() {

    setField(tenantAsyncConfig, "queueCapacity", INT_VALUE);

    assertEquals(INT_VALUE, tenantAsyncConfig.getQueueCapacity());
  }

  @Test
  void getThreadNamePrefixWorksTest() {

    setField(tenantAsyncConfig, "threadNamePrefix", VALUE);

    assertEquals(VALUE, tenantAsyncConfig.getThreadNamePrefix());
  }

  @Test
  void setCorePoolSizeWorksTest() {

    setField(tenantAsyncConfig, "corePoolSize", -1);

    tenantAsyncConfig.setCorePoolSize(INT_VALUE);
    assertEquals(INT_VALUE, getField(tenantAsyncConfig, "corePoolSize"));
  }

  @Test
  void setMaxPoolSizeWorksTest() {

    setField(tenantAsyncConfig, "maxPoolSize", -1);

    tenantAsyncConfig.setMaxPoolSize(INT_VALUE);
    assertEquals(INT_VALUE, getField(tenantAsyncConfig, "maxPoolSize"));
  }

  @Test
  void setQueueCapacityWorksTest() {

    setField(tenantAsyncConfig, "queueCapacity", -1);

    tenantAsyncConfig.setQueueCapacity(INT_VALUE);
    assertEquals(INT_VALUE, getField(tenantAsyncConfig, "queueCapacity"));
  }

  @Test
  void setThreadNamePrefixWorksTest() {

    setField(tenantAsyncConfig, "threadNamePrefix", null);

    tenantAsyncConfig.setThreadNamePrefix(VALUE);
    assertEquals(VALUE, getField(tenantAsyncConfig, "threadNamePrefix"));
  }

}
