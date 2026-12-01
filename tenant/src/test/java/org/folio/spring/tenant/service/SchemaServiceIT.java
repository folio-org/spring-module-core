package org.folio.spring.tenant.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.folio.spring.tenant.exception.TenantAlreadyExistsException;
import org.folio.spring.tenant.exception.TenantDoesNotExistsException;
import org.folio.spring.tenant.service.SchemaService;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SchemaServiceIT {

  private MockedStatic<ThreadLocalStorage> threadLocalStorage;

  @Autowired
  private SchemaService schemaService;

  @Test
  void testCreateAndDelete() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> schemaService.createTenant());
    assertDoesNotThrow(() -> schemaService.deleteTenant());
  }

  @Test
  void testCreateAlreadyExists() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> schemaService.createTenant());
    assertThrows(TenantAlreadyExistsException.class, () -> schemaService.createTenant());

    assertDoesNotThrow(() -> schemaService.deleteTenant());
  }

  @Test
  void testDeleteDoesNotExists() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> schemaService.createTenant());
    assertThrows(TenantAlreadyExistsException.class, () -> schemaService.createTenant());

    assertDoesNotThrow(() -> schemaService.deleteTenant());

    assertThrows(TenantDoesNotExistsException.class, () -> schemaService.deleteTenant());
  }

}
