package org.folio.spring.tenant.datasource;

import com.zaxxer.hikari.HikariDataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import javax.sql.DataSource;
import org.folio.spring.tenant.interfaces.TenantProvisioner;

/**
 * A data source for managing the provisioning without circular dependency issues.
 */
public class LazyInitDataSource implements DataSource {

  private final HikariDataSource dataSource;

  private final TenantProvisioner provisioner;

  private final AtomicBoolean initialized;

  /**
   * Initializer.
   *
   * @param dataSource  The data source.
   * @param provisioner The provisioner.
   */
  public LazyInitDataSource(HikariDataSource dataSource, TenantProvisioner provisioner) {

    this.dataSource = dataSource;
    this.provisioner = provisioner;

    initialized = new AtomicBoolean(false);
  }

  @Override
  public Connection getConnection() throws SQLException {

    if (initialized.compareAndSet(false, true)) {
      provisioner.provision(dataSource);
    }

    return dataSource.getConnection();
  }

  @Override
  public Logger getParentLogger() throws SQLFeatureNotSupportedException {
    return dataSource.getParentLogger();
  }

  @Override
  public <T> T unwrap(Class<T> iface) throws SQLException {
    return dataSource.unwrap(iface);
  }

  @Override
  public boolean isWrapperFor(Class<?> iface) throws SQLException {
    return dataSource.isWrapperFor(iface);
  }

  @Override
  public Connection getConnection(String username, String password) throws SQLException {
    return dataSource.getConnection(username, password);
  }

  @Override
  public PrintWriter getLogWriter() throws SQLException {
    return dataSource.getLogWriter();
  }

  @Override
  public void setLogWriter(PrintWriter out) throws SQLException {
    dataSource.setLogWriter(out);
  }

  @Override
  public void setLoginTimeout(int seconds) throws SQLException {
    dataSource.setLoginTimeout(seconds);
  }

  @Override
  public int getLoginTimeout() throws SQLException {
    return dataSource.getLoginTimeout();
  }

}