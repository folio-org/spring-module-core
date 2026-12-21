package org.folio.spring.tenant.exception;

/**
 * Exception for when tenant is missing.
 */
public class NoTenantException extends RuntimeException {

  private static final long serialVersionUID = -9077629270135462064L;

  public NoTenantException(String message) {
    super(message);
  }

}
