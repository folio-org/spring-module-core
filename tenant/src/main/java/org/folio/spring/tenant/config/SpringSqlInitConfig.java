package org.folio.spring.tenant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Provide a helper for getting standard JPA configurations for "spring.sql.init".
 */
@Component
@ConfigurationProperties(prefix = "spring.sql.init")
public class SpringSqlInitConfig {

  /**
   * The spring sql init platform.
   */
  private String platform;

  /**
   * Initializer.
   */
  public SpringSqlInitConfig() {
    // Do nothing.
  }

  /**
   * Get the platform value.
   *
   * This is derived from "spring.sql.init.platform".
   *
   * @return The value.
   */
  public String getPlatform() {

    return platform;
  }

  /**
   * Set platform value.
   *
   * @param platform The new value.
   */
  public void setPlatform(String platform) {

    this.platform = platform;
  }

}
