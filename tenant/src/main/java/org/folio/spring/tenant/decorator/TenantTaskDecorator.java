package org.folio.spring.tenant.decorator;

import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.springframework.core.task.TaskDecorator;

/**
 * Inject all asynchronous tasks with tenant.
 */
public class TenantTaskDecorator implements TaskDecorator {

  @Override
  public Runnable decorate(Runnable runnable) {

    final String schema = ThreadLocalStorage.getSchema();
    final String tenant = ThreadLocalStorage.getTenant();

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
