package org.folio.spring.tenant.provider;

import static org.folio.spring.tenant.config.TenantConfig.PUBLIC_SCHEMA;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.folio.spring.tenant.config.JpaPropertiesHibernateConfig;
import org.folio.spring.tenant.config.SpringSqlInitConfig;
import org.folio.spring.tenant.config.TenantConfig;
import org.folio.spring.tenant.storage.ThreadLocalStorage;
import org.folio.spring.tenant.utility.SchemaUtility;
import org.hibernate.HibernateException;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Provide multi-tenancy per schema support.
 */
@Component
public class MultiTenantSchemaConnectionProvider implements MultiTenantConnectionProvider<String> {

  /**
   * The H2 database identifier.
   */
  public static final String H2 = "h2";

  /**
   * The Postgresql database identifier.
   */
  public static final String POSTGRESQL = "postgres";

  private static final Logger LOG = LoggerFactory.getLogger(MultiTenantSchemaConnectionProvider.class);

  private static final long serialVersionUID = 5748544845255283079L;

  private final transient DataSource dataSource;

  private final transient JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig;

  private final transient TenantConfig tenantConfig;

  private final transient SpringSqlInitConfig springSqlInitConfig;

  /**
   * Initializer.
   *
   * @param dataSource          The data source.
   * @param springSqlInitConfig The Spring SQL init configuration.
   * @param tenantConfig        The tenant configuration.
   */
  public MultiTenantSchemaConnectionProvider(
    DataSource dataSource, JpaPropertiesHibernateConfig jpaPropertiesHibernateConfig, SpringSqlInitConfig springSqlInitConfig, TenantConfig tenantConfig
  ) {

    this.dataSource = dataSource;
    this.jpaPropertiesHibernateConfig = jpaPropertiesHibernateConfig;
    this.springSqlInitConfig = springSqlInitConfig;
    this.tenantConfig = tenantConfig;
  }

  @Override
  public Connection getAnyConnection() throws SQLException {

    String tenant = ThreadLocalStorage.getTenant();

    LOG.debug("Requesting **ANY** connection, TLS tenant is '{}', TLS schema is '{}', and platform is '{}'.", tenant, ThreadLocalStorage.getSchema(), springSqlInitConfig.getPlatform());

    if (tenant == null) {
      tenant = tenantConfig.getDefaultTenant();

      final String baseSchema = jpaPropertiesHibernateConfig.getDefaultSchema();

      if (baseSchema == null || baseSchema.trim().isEmpty()) {
        throw new IllegalArgumentException("The base schema is not and must be defined, such as via DB_SCHEMA.");
      }

      final String schema = SchemaUtility.buildSchema(tenant, baseSchema);

      LOG.debug("Getting connection, loading tenant '{}' and schema '{}' into thread local storage for thread '{}'.", tenant, schema, Thread.currentThread().threadId());

      try {
        ThreadLocalStorage.setSchema(schema);
        ThreadLocalStorage.setTenant(tenant);

        return getConnection(tenant);
      } finally {
        ThreadLocalStorage.removeSchema();
        ThreadLocalStorage.removeTenant();
      }
    }

    return getConnection(tenant);
  }

  @Override
  public Connection getConnection(String tenant) throws SQLException {

    final Connection connection = dataSource.getConnection();
    final String platform = springSqlInitConfig.getPlatform();

    String schema = ThreadLocalStorage.getSchema();

    if (schema == null) {
      final String baseSchema = jpaPropertiesHibernateConfig.getDefaultSchema();

      if (baseSchema == null || baseSchema.trim().isEmpty()) {
        throw new IllegalArgumentException(String.format("The base schema is not and must be defined, such as via DB_SCHEMA, tenant is '%s', platform is '%s'.", tenant, platform));
      }

      schema = SchemaUtility.buildSchema(tenant, baseSchema);

      ThreadLocalStorage.setSchema(schema);
    }

    try {
      setSearchPathSchema(tenant, connection, schema);

      LOG.debug("Requesting connection for tenant '{}', TLS schema '{}', and connection schema of '{}'.", tenant, schema, connection.getSchema());
    } catch (Exception e) {
      releaseAnyConnection(connection);

      throw new HibernateException(String.format("Could not alter JDBC connection to use schema for tenant '%s' on platform '%s'.", tenant, platform), e);
    }

    return connection;
  }

  @Override
  @SuppressWarnings("rawtypes")
  public boolean isUnwrappableAs(Class unwrapType) {
    return false;
  }

  @Override
  public void releaseAnyConnection(Connection connection) throws SQLException {

    LOG.debug("Releasing **ANY** connection, TLS tenant is '{}' and TLS schema is '{}', and connection schema is '{}'.", ThreadLocalStorage.getTenant(), ThreadLocalStorage.getSchema(), connection.getSchema());

    final String platform = springSqlInitConfig.getPlatform();

    if (POSTGRESQL.equalsIgnoreCase(platform)) {
      try (final Statement statement = connection.createStatement()) {
        statement.execute("RESET search_path");
      }
    }

    if (POSTGRESQL.equalsIgnoreCase(platform)) {
      connection.setSchema(PUBLIC_SCHEMA);
    }

    connection.close();
  }

  @Override
  public void releaseConnection(String tenant, Connection connection) throws SQLException {

    LOG.debug("Releasing connection for tenant '{}' and TLS schema is '{}', and connection schema is '{}'.", tenant, ThreadLocalStorage.getSchema(), connection.getSchema());

    final String platform = springSqlInitConfig.getPlatform();

    if (POSTGRESQL.equalsIgnoreCase(platform)) {
      try (final Statement statement = connection.createStatement()) {
        statement.execute("RESET search_path");
      }
    }

    if (POSTGRESQL.equalsIgnoreCase(platform)) {
      connection.setSchema(PUBLIC_SCHEMA);
    }

    connection.close();
  }

  @Override
  public boolean supportsAggressiveRelease() {
    return true;
  }

  @Override
  public <T> T unwrap(Class<T> unwrapType) {
    return null;
  }

  /**
   * Set search path based on provided name.
   *
   * @param tenant     The tenant name.
   * @param connection Connection to apply schema changes to.
   * @param schema     The schema to use. Set to NULL to reset to default.
   * 
   * @throws SQLException On error.
   */
  @SuppressWarnings("java:S2077") // Suppress "Make sure using dynamically formatted SQL query is safe here" false positive because schema is validated using the SchemaUtility.
  private void setSearchPathSchema(String tenant, Connection connection, String schema) throws SQLException {

    final String platform = springSqlInitConfig.getPlatform();
    final String path = schema == null ? PUBLIC_SCHEMA : schema;

    // Do not change schema if already set.
    if (path.equalsIgnoreCase(connection.getSchema())) {
      LOG.debug("Schema already set to '{}', not setting search path to '{}', tenant '{}', schema '{}', platform '{}'.", connection.getSchema(), path, tenant, schema, platform);

      return;
    }

    // Drivers that do not support this are ignored, making it safe to do this here.
    connection.setSchema(path);

    LOG.debug("Setting search path to '{}', tenant '{}', schema '{}', platform '{}'.", path, tenant, schema, platform);

    SchemaUtility.validateSchema(path);

    final String query;

    if (H2.equalsIgnoreCase(platform)) {
      query = PUBLIC_SCHEMA.equals(path)
        ? null
        : "SET SCHEMA %s";
    } else if (POSTGRESQL.equalsIgnoreCase(platform)) {
      query = "SET search_path TO %s";
    } else {
      throw new HibernateException(String.format("Unknown datasource platform '%s'.", platform));
    }

    if (query != null) {
      try (final Statement statement = connection.createStatement()) {
        statement.execute(String.format(query, path));
      }
    }
  }

}
