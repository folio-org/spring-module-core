package org.folio.spring.tenant.interfaces;

import java.sql.SQLException;
import javax.sql.DataSource;

/**
 * Provide a custom provisioning service.
 */
public interface TenantProvisioner {

  /**
   * Perform the provisioning.
   *
   * @param dataSource The data source to use.
   *
   * @throws SQLException On error.
   */
  public void provision(DataSource dataSource) throws SQLException;

  /**
   * Perform provisioning tasks relating to creating the tenant via /_/tenant.
   *
   * This is expected to create the schema.
   *
   * @param dataSource The data source.
   * @param tenant     The tenant.
   * @param schema     The schema.
   *
   * @throws SQLException On error.
   */
  public void createTenant(DataSource dataSource, String tenant, String schema) throws SQLException;

  /**
   * Perform provisioning tasks relating to deleting the tenant via /_/tenant.
   *
   * This is expected to delete the schema.
   *
   * @param dataSource The data source.
   * @param tenant     The tenant.
   * @param schema     The schema.
   *
   * @throws SQLException On error.
   */
  public void deleteTenant(DataSource dataSource, String tenant, String schema) throws SQLException;

}
