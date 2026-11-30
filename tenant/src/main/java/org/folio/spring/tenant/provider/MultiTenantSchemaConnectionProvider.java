package org.folio.spring.tenant.provider;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.folio.spring.tenant.config.SpringSqlInitConfig;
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

  private static final Logger LOG = LoggerFactory.getLogger(MultiTenantSchemaConnectionProvider.class);

  private static final long serialVersionUID = 5748544845255283079L;

  private final transient DataSource dataSource;

  private final transient SpringSqlInitConfig springSqlInitConfig;

  /**
   * Initializer.
   *
   * @param dataSource          The data source.
   * @param springSqlInitConfig The Spring SQL init configuration.
   */
  public MultiTenantSchemaConnectionProvider(DataSource dataSource, SpringSqlInitConfig springSqlInitConfig) {

    this.dataSource = dataSource;
    this.springSqlInitConfig = springSqlInitConfig;
  }

  @Override
  public Connection getAnyConnection() throws SQLException {
    LOG.debug("Requesting **ANY** connection.");

    return dataSource.getConnection();
  }

  @Override
  public Connection getConnection(String tenant) throws SQLException {

    final Connection connection = getAnyConnection();
    try {
      setSearchPathSchema(tenant, connection, null);
    } catch (SQLException e) {
      final String platform = springSqlInitConfig.getPlatform();

      throw new HibernateException("Could not alter JDBC connection to use schema for tenant [" + tenant + "] on platform [" + platform + "]", e);
    }

    LOG.debug("Requesting connection for tenant: {}. Connection schema resolves as \"{}\"", tenant, connection.getSchema());

    return connection;
  }

  @Override
  @SuppressWarnings("rawtypes")
  public boolean isUnwrappableAs(Class unwrapType) {
    return false;
  }

  @Override
  public void releaseAnyConnection(Connection connection) throws SQLException {
    LOG.debug("Releasing connection for **ANY**.");

    setSearchPathSchema(null, connection, null);

    connection.close();
  }

  @Override
  public void releaseConnection(String tenant, Connection connection) throws SQLException {
    LOG.debug("Releasing connection for tenant: {}.", tenant);

    try {
      setSearchPathSchema(tenant, connection, null);
    } catch (SQLException e) {
      final String platform = springSqlInitConfig.getPlatform();

      throw new HibernateException("Could not alter JDBC connection to use schema for tenant [" + tenant + "] on platform [" + platform + "].", e);
    } finally {
      connection.close();
    }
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
    final String path = schema == null ? "public" : schema;

    LOG.debug("Setting '{}' search path to '{}', tenant '{}', schema '{}'.", platform, path, tenant, schema);

    SchemaUtility.validateSchema(path);

    final String query;

    switch (platform) {
      case "h2":
        query = "USE %s";

        break;
      case "postgres":
        connection.setSchema(path);
        query = "SET search_path TO %s";

        break;
      default:
        throw new HibernateException("Unknown datasource platform [" + platform + "]");
    }

    try (final Statement statement = connection.createStatement()) {
      statement.execute(String.format(query, path));
    }
  }

}
