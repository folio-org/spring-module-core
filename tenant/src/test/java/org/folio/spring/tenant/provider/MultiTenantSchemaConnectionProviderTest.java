package org.folio.spring.tenant.provider;

import static org.folio.spring.test.mock.MockMvcConstant.VALUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.folio.spring.tenant.config.JpaPropertiesHibernateConfig;
import org.folio.spring.tenant.config.SpringSqlInitConfig;
import org.folio.spring.tenant.config.TenantConfig;
import org.hibernate.HibernateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class MultiTenantSchemaConnectionProviderTest {

  private static final String TENANT = "testTenant";

  private static final String SCHEMA = "testSchema";

  private static final SQLException SQL_EXC = new SQLException("failure");

  @Mock
  private Connection connection;

  @Mock
  private DataSource dataSource;

  private MultiTenantSchemaConnectionProvider multiTenantSchemaConnectionProvider;

  @Mock
  private JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig;

  @Mock
  private SpringSqlInitConfig springSqlInitConfig;

  @Mock
  private Statement statement;

  @Mock
  private TenantConfig tenantConfig;

  @BeforeEach
  void beforeEach() throws SQLException {

    multiTenantSchemaConnectionProvider = new MultiTenantSchemaConnectionProvider(dataSource, jpaPropertiesHibernateConfig, springSqlInitConfig, tenantConfig);

    lenient().when(connection.createStatement()).thenReturn(statement);
    lenient().when(dataSource.getConnection()).thenReturn(connection);
    lenient().when(tenantConfig.getDefaultTenant()).thenReturn(TENANT);
    lenient().when(jpaPropertiesHibernateConfig.getDefaultSchema()).thenReturn(SCHEMA);

    lenient().doNothing().when(connection).close();
    lenient().doNothing().when(statement).close();
  }

  @Test
  void testGetAnyConnectionWorks() throws SQLException {

    when(springSqlInitConfig.getPlatform()).thenReturn(MultiTenantSchemaConnectionProvider.POSTGRESQL);

    final Connection anyConnection = multiTenantSchemaConnectionProvider.getAnyConnection();

    assertEquals(connection, anyConnection);

    verify(dataSource).getConnection();
  }

  @Test
  void testGetConnectionWorks() throws SQLException {

    when(springSqlInitConfig.getPlatform()).thenReturn(MultiTenantSchemaConnectionProvider.POSTGRESQL);
    when(statement.execute(any())).thenReturn(Boolean.TRUE);

    final Connection getConnection = multiTenantSchemaConnectionProvider.getConnection(TENANT);

    assertEquals(connection, getConnection);

    verify(dataSource).getConnection();
  }

  @Test
  void testGetConnectionThrowsOnFailedExecution() {

    assertThrows(HibernateException.class, () -> {
      multiTenantSchemaConnectionProvider.getConnection(TENANT);
    });
  }

  @Test
  void testReleaseConnectionWorks() throws SQLException {

    multiTenantSchemaConnectionProvider.releaseConnection(TENANT, connection);

    verify(connection).close();
  }

  @Test
  void testReleaseConnectionThrowsOnFailedExecution() throws SQLException {

    when(springSqlInitConfig.getPlatform()).thenReturn(MultiTenantSchemaConnectionProvider.POSTGRESQL);
    when(statement.execute(any())).thenThrow(SQL_EXC);

    assertThrows(SQLException.class, () -> {
      multiTenantSchemaConnectionProvider.releaseConnection(TENANT, connection);
    });
  }

  @Test
  void testIsUnwrappableAsReturnsFalse() {
    assertEquals(Boolean.FALSE, multiTenantSchemaConnectionProvider.isUnwrappableAs(Object.class));
  }

  @Test
  void testUnwrapReturnsNull() {
    assertEquals(null, multiTenantSchemaConnectionProvider.unwrap(Object.class));
  }

  @Test
  void testSupportsAggressiveReleaseReturnsTrue() {
    assertEquals(Boolean.TRUE, multiTenantSchemaConnectionProvider.supportsAggressiveRelease());
  }

  @Test
  void testConnectionSelectForH2() throws SQLException, NoSuchMethodException, IllegalAccessException, InvocationTargetException {

    when(springSqlInitConfig.getPlatform()).thenReturn(MultiTenantSchemaConnectionProvider.H2);
    when(statement.execute(any())).thenReturn(Boolean.TRUE);

    final Method method = MultiTenantSchemaConnectionProvider.class.getDeclaredMethod("setSearchPathSchema", String.class, Connection.class, String.class);
    method.setAccessible(true);
    method.invoke(multiTenantSchemaConnectionProvider, TENANT, connection, SCHEMA);

    verify(statement).execute(argThat(sql -> {
      assertEquals("SET SCHEMA " + SCHEMA, sql);
      return true;
    }));
  }

  @Test
  void testConnectionSelectForPostgres() throws SQLException, NoSuchMethodException, IllegalAccessException, InvocationTargetException {

    when(springSqlInitConfig.getPlatform()).thenReturn(MultiTenantSchemaConnectionProvider.POSTGRESQL);
    when(statement.execute(any())).thenReturn(Boolean.TRUE);

    final Method method = MultiTenantSchemaConnectionProvider.class.getDeclaredMethod("setSearchPathSchema", String.class, Connection.class, String.class);
    method.setAccessible(true);
    method.invoke(multiTenantSchemaConnectionProvider, TENANT, connection, SCHEMA);

    verify(statement).execute(argThat(sql -> {
      assertEquals("SET search_path TO " + SCHEMA, sql);
      return true;
    }));
  }

  @Test
  void testConnectionSelectThrowsOnUnknownPlatform() throws NoSuchMethodException {

    when(springSqlInitConfig.getPlatform()).thenReturn(VALUE);

    final Method method = MultiTenantSchemaConnectionProvider.class.getDeclaredMethod("setSearchPathSchema", String.class, Connection.class, String.class);
    method.setAccessible(true);

    final InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
      method.invoke(multiTenantSchemaConnectionProvider, TENANT, connection, SCHEMA);
    });

    // The InvocationException is always thrown, so the getCause() must be used to access the actual thrown exception.
    final Throwable cause = exception.getCause();

    assertInstanceOf(HibernateException.class, cause);
  }

}
