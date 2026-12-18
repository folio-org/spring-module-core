package org.folio.spring.tenant.config;

import static org.folio.spring.test.mock.MockMvcConstant.VALUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.util.ReflectionTestUtils.getField;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SpringDataSourceConfigTest {

  private SpringDataSourceConfig springDataSourceConfig;

  @BeforeEach
  void beforeEach() {
    springDataSourceConfig = new SpringDataSourceConfig();
  }

  @Test
  void getDriverClassNameWorksTest() {

    setField(springDataSourceConfig, "driverClassName", VALUE);

    assertEquals(VALUE, springDataSourceConfig.getDriverClassName());
  }

  @Test
  void getPasswordWorksTest() {

    setField(springDataSourceConfig, "password", VALUE);

    assertEquals(VALUE, springDataSourceConfig.getPassword());
  }

  @Test
  void getUrlWorksTest() {

    setField(springDataSourceConfig, "url", VALUE);

    assertEquals(VALUE, springDataSourceConfig.getUrl());
  }

  @Test
  void getUsernameWorksTest() {

    setField(springDataSourceConfig, "username", VALUE);

    assertEquals(VALUE, springDataSourceConfig.getUsername());
  }

  @Test
  void setDriverClassNameWorksTest() {

    setField(springDataSourceConfig, "driverClassName", null);

    springDataSourceConfig.setDriverClassName(VALUE);
    assertEquals(VALUE, getField(springDataSourceConfig, "driverClassName"));
  }

  @Test
  void setPasswordWorksTest() {

    setField(springDataSourceConfig, "password", null);

    springDataSourceConfig.setPassword(VALUE);
    assertEquals(VALUE, getField(springDataSourceConfig, "password"));
  }

  @Test
  void setUrlWorksTest() {

    setField(springDataSourceConfig, "url", null);

    springDataSourceConfig.setUrl(VALUE);
    assertEquals(VALUE, getField(springDataSourceConfig, "url"));
  }

  @Test
  void setUsernameWorksTest() {

    setField(springDataSourceConfig, "username", null);

    springDataSourceConfig.setUsername(VALUE);
    assertEquals(VALUE, getField(springDataSourceConfig, "username"));
  }

}
