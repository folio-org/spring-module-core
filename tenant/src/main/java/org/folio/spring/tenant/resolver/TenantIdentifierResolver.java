package org.folio.spring.tenant.resolver;

import org.folio.spring.tenant.config.TenantConfig;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Provide a way to tell hibernate which tenant is active.
 */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<Object> {

  private final TenantConfig tenantConfig;

  /**
   * Initializer.
   *
   * @param tenantConfig The tenant configuration.
   */
  public TenantIdentifierResolver(TenantConfig tenantConfig) {

    this.tenantConfig = tenantConfig;
  }

  @Override
  public String resolveCurrentTenantIdentifier() {

    final String tenant = ThreadLocalStorage.getTenant();

    return tenant == null
      ? tenantConfig.getDefaultTenant()
      : tenant;
  }

  @Override
  public boolean validateExistingCurrentSessions() {
    return true;
  }

}
