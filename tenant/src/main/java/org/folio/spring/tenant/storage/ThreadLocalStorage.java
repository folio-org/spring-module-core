package org.folio.spring.tenant.storage;

/**
 * Provide thread local storage for various variables.
 */
public class ThreadLocalStorage {

  /**
   * Initializer.
   */
  private ThreadLocalStorage() {
    // do nothing
  }

  private static ThreadLocal<String> schema = new ThreadLocal<>();

  private static ThreadLocal<String> tenant = new ThreadLocal<>();

  /**
   * Get the schema value.
   *
   * @return The value.
   */
  public static String getSchema() {
    return schema.get();
  }

  /**
   * Get the tenant value.
   *
   * @return The value.
   */
  public static String getTenant() {
    return tenant.get();
  }

  /**
   * Remove the schema off the thread storage.
   */
  public static void removeSchema() {
    schema.remove();
  }

  /**
   * Remove the tenant off the thread storage.
   */
  public static void removeTenant() {
    tenant.remove();
  }

  /**
   * Set the schema value.
   *
   * @param schema The new value.
   */
  public static void setSchema(String schema) {
    ThreadLocalStorage.schema.set(schema);
  }

  /**
   * Set the tenant value.
   *
   * @param tenant The new value.
   */
  public static void setTenant(String tenant) {
    ThreadLocalStorage.tenant.set(tenant);
  }

}
