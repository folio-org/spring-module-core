package org.folio.spring.tenant.hibernate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.folio.spring.tenant.exception.TenantAlreadyExistsException;
import org.folio.spring.tenant.exception.TenantDoesNotExistsException;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class HibernateSchemaServiceIT {

  private MockedStatic<ThreadLocalStorage> threadLocalStorage;

  @Autowired
  private HibernateSchemaService hibernateSchemaService;

  @Test
  void testCreateAndDelete() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> hibernateSchemaService.createTenant());
    assertDoesNotThrow(() -> hibernateSchemaService.deleteTenant());
  }

  @Test
  void testCreateAlreadyExists() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> hibernateSchemaService.createTenant());
    assertThrows(TenantAlreadyExistsException.class, () -> hibernateSchemaService.createTenant());

    assertDoesNotThrow(() -> hibernateSchemaService.deleteTenant());
  }

  @Test
  void testDeleteDoesNotExists() {
    threadLocalStorage.when(ThreadLocalStorage::getTenant).then(invocation -> "a");

    assertDoesNotThrow(() -> hibernateSchemaService.createTenant());
    assertThrows(TenantAlreadyExistsException.class, () -> hibernateSchemaService.createTenant());

    assertDoesNotThrow(() -> hibernateSchemaService.deleteTenant());

    assertThrows(TenantDoesNotExistsException.class, () -> hibernateSchemaService.deleteTenant());
  }

}
