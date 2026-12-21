package org.folio.spring.tenant.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FolioSpringSupportConfigTest {

  private FolioSpringSupportConfig folioSpringSupportConfig;

  @BeforeEach
  void beforeEach() {

    folioSpringSupportConfig = new FolioSpringSupportConfig();
  }

  @Test
  void folioTenantControllerWorksTest() {

    final Object bean = folioSpringSupportConfig.folioTenantController();

    assertNotNull(bean);
    assertEquals(Object.class.getSimpleName(), bean.getClass().getSimpleName());
  }

}
