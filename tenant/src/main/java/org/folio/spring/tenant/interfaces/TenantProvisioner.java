package org.folio.spring.tenant.interfaces;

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
}
