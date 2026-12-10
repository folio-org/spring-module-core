package org.folio.spring.tenant.enums;

/**
 * Various schema states.
 */
public enum SchemaState {

  /**
   * No initialization.
   */
  NONE,

  /**
   * The schema already exists on start.
   */
  EXISTS,

  /**
   * The schema has been built during runtime.
   */
  BUILT,

  /**
   * The schema has been provisioned.
   */
  PROVISIONED,

}
