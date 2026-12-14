package org.folio.spring.tenant.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import javax.sql.DataSource;
import org.folio.spring.tenant.exception.TenantAlreadyExistsException;
import org.folio.spring.tenant.exception.TenantDoesNotExistsException;
import org.folio.spring.tenant.interfaces.TenantProvisioner;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SchemaServiceIT {

  private MockedStatic<ThreadLocalStorage> threadLocalStorage;

  @Mock
  DataSource dataSource;

  @Autowired
  private SchemaService schemaService;

  @Mock
  private TenantProvisioner tenantProvisioner;

  @Test
  void testCreateAndDelete() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> schemaService.createTenant(dataSource, tenantProvisioner));
    assertDoesNotThrow(() -> schemaService.deleteTenant(dataSource, tenantProvisioner));
  }

  @Test
  void testCreateAlreadyExists() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> schemaService.createTenant(dataSource, tenantProvisioner));
    assertThrows(TenantAlreadyExistsException.class, () -> schemaService.createTenant(dataSource, tenantProvisioner));

    assertDoesNotThrow(() -> schemaService.deleteTenant(dataSource, tenantProvisioner));
  }

  @Test
  void testDeleteDoesNotExists() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> schemaService.createTenant(dataSource, tenantProvisioner));
    assertThrows(TenantAlreadyExistsException.class, () -> schemaService.createTenant(dataSource, tenantProvisioner));

    assertDoesNotThrow(() -> schemaService.deleteTenant(dataSource, tenantProvisioner));

    assertThrows(TenantDoesNotExistsException.class, () -> schemaService.deleteTenant(dataSource, tenantProvisioner));
  }

}
