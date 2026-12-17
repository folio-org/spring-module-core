package org.folio.spring.tenant.exception;

/**
 * Exception for when tenant is invalid.
 */
public class InvalidTenantException extends RuntimeException {

  private static final long serialVersionUID = 2244518947603729033L;

  public InvalidTenantException(String message) {
    super(message);
  }

}
