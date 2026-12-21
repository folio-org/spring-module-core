package org.folio.spring.tenant.decorator;

import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskDecorator;

/**
 * Inject all asynchronous tasks with tenant.
 */
public class TenantTaskDecorator implements TaskDecorator {

  private static final Logger LOG = LoggerFactory.getLogger(TenantTaskDecorator.class);

  @Override
  public Runnable decorate(Runnable runnable) {

    final String schema = ThreadLocalStorage.getSchema();
    final String tenant = ThreadLocalStorage.getTenant();

    LOG.debug("Decorating with schema '{}' and tenant '{}'.", schema, tenant);

    return () -> {
      try {
        ThreadLocalStorage.setTenant(schema);
        ThreadLocalStorage.setTenant(tenant);

        runnable.run();
      } finally {
        ThreadLocalStorage.removeSchema();
        ThreadLocalStorage.removeTenant();
      }
    };
  }

}
