package org.folio.spring.tenant.config;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "tenant")
public class TenantConfig implements Serializable {

  /**
   * The public schema name.
   */
  public static final String PUBLIC_SCHEMA = "public";

  private static final long serialVersionUID = -4623270335202728322L;

  private String defaultTenant = PUBLIC_SCHEMA;

  private List<String> domainPackages = new ArrayList<>();

  private String headerName = "X-Okapi-Tenant";

  private boolean initializeDefaultTenant = false;

  private boolean recreateDefaultTenant = false;

  private List<String> schemaScripts = new ArrayList<>();

  private List<String> tenantlessPaths = new ArrayList<>();

  /**
   * Get the defaultTenant.
   *
   * @return The value.
   */
  public String getDefaultTenant() {
    return defaultTenant;
  }

  /**
   * Get the domainPackages.
   *
   * @return The value.
   */
  public List<String> getDomainPackages() {
    return domainPackages;
  }

  /**
   * Get the tenant header name.
   *
   * @return The value.
   */
  public String getHeaderName() {
    return headerName;
  }

  /**
   * Get the initialize default tenant.
   *
   * @return The value.
   */
  public boolean getInitializeDefaultTenant() {
    return initializeDefaultTenant;
  }

  /**
   * Get the recreate default tenant.
   *
   * @return The value.
   */
  public boolean getRecreateDefaultTenant() {
    return recreateDefaultTenant;
  }

  /**
   * Get the schema scripts.
   *
   * @return The value.
   */
  public List<String> getSchemaScripts() {
    return schemaScripts;
  }

  /**
   * Get the tenantless paths.
   *
   * @return The value.
   */
  public List<String> getTenantlessPaths() {
    return tenantlessPaths;
  }

  /**
   * Set the default tenant.
   *
   * @param defaultTenant The new value.
   */
  public void setDefaultTenant(String defaultTenant) {
    this.defaultTenant = defaultTenant;
  }

  /**
   * Set the domain packages.
   *
   * @param domainPackages The new value.
   */
  public void setDomainPackages(List<String> domainPackages) {
    this.domainPackages = domainPackages;
  }

  /**
   * Set the tenant header name.
   *
   * @param headerName The new value.
   */
  public void setHeaderName(String headerName) {
    this.headerName = headerName;
  }

  /**
   * Set the initialize default tenant.
   *
   * @param initializeDefaultTenant The new value.
   */
  public void setInitializeDefaultTenant(boolean initializeDefaultTenant) {
    this.initializeDefaultTenant = initializeDefaultTenant;
  }

  /**
   * Set the recreate default tenant.
   *
   * @param recreateDefaultTenant The new value.
   */
  public void setRecreateDefaultTenant(boolean recreateDefaultTenant) {
    this.recreateDefaultTenant = recreateDefaultTenant;
  }

  /**
   * Set the schema scripts.
   *
   * @param schemaScripts The new value.
   */
  public void setSchemaScripts(List<String> schemaScripts) {
    this.schemaScripts = schemaScripts;
  }

  /**
   * Set the tenantless paths.
   *
   * @param tenantlessPaths The new value.
   */
  public void setTenantlessPaths(List<String> tenantlessPaths) {
    this.tenantlessPaths = tenantlessPaths;
  }

}
