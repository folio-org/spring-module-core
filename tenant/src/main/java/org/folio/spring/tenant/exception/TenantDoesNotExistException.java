package org.folio.spring.tenant.exception;

public class TenantDoesNotExistException extends RuntimeException {

  private static final long serialVersionUID = -1398289121513584030L;

  public TenantDoesNotExistException(String message) {
    super(message);
  }

}
