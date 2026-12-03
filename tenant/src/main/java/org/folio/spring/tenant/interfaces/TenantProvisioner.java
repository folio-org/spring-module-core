package org.folio.spring.tenant.interfaces;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Provide a custom provisioning service.
 */
public interface TenantProvisioner {

  /**
   * Perform the provisioning.
   *
   * @throws SQLException On error.
   */
  public void provision() throws SQLException;

  /**
   * Perform provisioning tasks relating to creating the tenant via /_/tenant.
   *
   * This is expected to create the schema.
   * 
   * @param connection The connection.
   * @param tenant     The tenant.
   * @param schema     The schema.
   *
   * @throws SQLException On error.
   */
  public void createTenant(Connection connection, String tenant, String schema) throws SQLException;

  /**
   * Perform provisioning tasks relating to deleting the tenant via /_/tenant.
   *
   * This is expected to delete the schema.
   * 
   * @param connection The connection.
   * @param tenant     The tenant.
   * @param schema     The schema.
   *
   * @throws SQLException On error.
   */
  public void deleteTenant(Connection connection, String tenant, String schema) throws SQLException;

}
