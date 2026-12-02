package org.folio.spring.tenant.exception;

/**
 * Exception during tenant filtering process.
 */
public class TenantFilterException extends RuntimeException {

  private static final long serialVersionUID = 33154760537201033L;

  public TenantFilterException(String message) {
    super(message);
  }

}
