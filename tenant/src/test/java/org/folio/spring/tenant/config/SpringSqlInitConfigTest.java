package org.folio.spring.tenant.config;

import static org.folio.spring.test.mock.MockMvcConstant.VALUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.util.ReflectionTestUtils.getField;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SpringSqlInitConfigTest {

  private SpringSqlInitConfig springSqlInitConfig;

  @BeforeEach
  void beforeEach() {
    springSqlInitConfig = new SpringSqlInitConfig();
  }

  @Test
  void getPlatformWorksTest() {

    setField(springSqlInitConfig, "platform", VALUE);

    assertEquals(VALUE, springSqlInitConfig.getPlatform());
  }

  @Test
  void setPlatformWorksTest() {

    setField(springSqlInitConfig, "platform", null);

    springSqlInitConfig.setPlatform(VALUE);
    assertEquals(VALUE, getField(springSqlInitConfig, "platform"));
  }

}
