package org.folio.spring.tenant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Custom configurations relating to folio-spring-support.
 */
@Configuration
public class FolioSpringSupportConfig {

  /**
   * Initializer.
   */
  public FolioSpringSupportConfig() {
    // Do nothing.
  }

  /**
   * Stub out the folioTenantControiller to prevent auto-loading by folio-spring-support.
   *
   * @return A stubbed out object.
   */
  @Bean("folioTenantController")
  Object folioTenantController() {

    return new Object();
  }
}
