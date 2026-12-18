package org.folio.spring.tenant.config;

import static org.folio.spring.test.mock.MockMvcConstant.VALUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.util.ReflectionTestUtils.getField;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TenantConfigTest {

  private TenantConfig tenantConfig;

  private List<String> domainPackages;

  private List<String> schemaScripts;

  @BeforeEach
  void beforeEach() {
    tenantConfig = new TenantConfig();
    domainPackages = new ArrayList<>();
    schemaScripts = new ArrayList<>();

    domainPackages.add(VALUE);
    schemaScripts.add(VALUE);
  }

  @Test
  void getDefaultTenantWorksTest() {
    setField(tenantConfig, "defaultTenant", VALUE);

    assertEquals(VALUE, tenantConfig.getDefaultTenant());
  }

  @Test
  void getDomainPackagesWorksTest() {
    setField(tenantConfig, "domainPackages", domainPackages);

    assertEquals(domainPackages, tenantConfig.getDomainPackages());
  }

  @Test
  void getHeaderNameWorksTest() {
    setField(tenantConfig, "headerName", VALUE);

    assertEquals(VALUE, tenantConfig.getHeaderName());
  }

  @Test
  void getIgnoreExistingTenantsWorksTest() {
    setField(tenantConfig, "ignoreExistingTenants", true);

    assertEquals(true, tenantConfig.getIgnoreExistingTenants());
  }

  @Test
  void getInitializeTenantsWorksTest() {
    setField(tenantConfig, "initializeTenants", true);

    assertEquals(true, tenantConfig.getInitializeTenants());
  }

  @Test
  void getRecreateTenantsWorksTest() {
    setField(tenantConfig, "recreateTenants", true);

    assertEquals(true, tenantConfig.getRecreateTenants());
  }

  @Test
  void getSchemaScriptsWorksTest() {
    setField(tenantConfig, "schemaScripts", schemaScripts);

    assertEquals(schemaScripts, tenantConfig.getSchemaScripts());
  }

  @Test
  void setDefaultTenantWorksTest() {
    setField(tenantConfig, "defaultTenant", null);

    tenantConfig.setDefaultTenant(VALUE);
    assertEquals(VALUE, getField(tenantConfig, "defaultTenant"));
  }

  @Test
  void setDomainPackagesWorksTest() {
    setField(tenantConfig, "domainPackages", null);

    tenantConfig.setDomainPackages(domainPackages);
    assertEquals(domainPackages, getField(tenantConfig, "domainPackages"));
  }

  @Test
  void setHeaderNameWorksTest() {
    setField(tenantConfig, "headerName", null);

    tenantConfig.setHeaderName(VALUE);
    assertEquals(VALUE, getField(tenantConfig, "headerName"));
  }

  @Test
  void setIgnoreExistingTenantsWorksTest() {
    setField(tenantConfig, "ignoreExistingTenants", false);

    tenantConfig.setIgnoreExistingTenants(true);
    assertEquals(true, getField(tenantConfig, "ignoreExistingTenants"));
  }

  @Test
  void setInitializeTenantsWorksTest() {
    setField(tenantConfig, "initializeTenants", false);

    tenantConfig.setInitializeTenants(true);
    assertEquals(true, getField(tenantConfig, "initializeTenants"));
  }

  @Test
  void setRecreateTenantsWorksTest() {
    setField(tenantConfig, "recreateTenants", false);

    tenantConfig.setRecreateTenants(true);
    assertEquals(true, getField(tenantConfig, "recreateTenants"));
  }

  @Test
  void setSchemaScriptsWorksTest() {
    setField(tenantConfig, "schemaScripts", null);

    tenantConfig.setSchemaScripts(schemaScripts);
    assertEquals(schemaScripts, getField(tenantConfig, "schemaScripts"));
  }

}
