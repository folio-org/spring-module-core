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

  /**
   * The tenant default tenant.
   */
  private String defaultTenant;

  /**
   * The tenant domain packages list.
   */
  private List<String> domainPackages;

  /**
   * The tenant header name.
   */
  private String headerName;

  /**
   * The tenant ignore existing tenants.
   */
  private boolean ignoreExistingTenants;

  /**
   * The tenant initialize tenants.
   */
  private boolean initializeTenants;

  /**
   * The tenant recreate tenants.
   */
  private boolean recreateTenants;

  /**
   * The tenant schema scripts list.
   */
  private List<String> schemaScripts;

  /**
   * The tenant tenantless paths list.
   */
  private List<String> tenantlessPaths;

  /**
   * Initializer.
   */
  public TenantConfig() {

    defaultTenant = PUBLIC_SCHEMA;

    domainPackages = new ArrayList<>();

    headerName = "X-Okapi-Tenant";

    ignoreExistingTenants = false;
    initializeTenants = false;
    recreateTenants = false;

    schemaScripts = new ArrayList<>();
    tenantlessPaths = new ArrayList<>();
  }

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
   * Get the ignore existing tenants.
   *
   * @return The value.
   */
  public boolean getIgnoreExistingTenants() {
    return ignoreExistingTenants;
  }

  /**
   * Get the initialize tenants.
   *
   * @return The value.
   */
  public boolean getInitializeTenants() {
    return initializeTenants;
  }

  /**
   * Get the recreate tenants.
   *
   * @return The value.
   */
  public boolean getRecreateTenants() {
    return recreateTenants;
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
   * Set the ignore existing tenants.
   *
   * @param ignoreExistingTenants The new value.
   */
  public void setIgnoreExistingTenants(boolean ignoreExistingTenants) {
    this.ignoreExistingTenants = ignoreExistingTenants;
  }

  /**
   * Set the initialize tenants.
   *
   * @param initializeTenants The new value.
   */
  public void setInitializeTenants(boolean initializeTenants) {
    this.initializeTenants = initializeTenants;
  }

  /**
   * Set the recreate tenants.
   *
   * @param recreateTenants The new value.
   */
  public void setRecreateTenants(boolean recreateTenants) {
    this.recreateTenants = recreateTenants;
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
