package org.folio.spring.tenant.config;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static org.folio.spring.test.helper.FieldHelper.testGetter;
import static org.folio.spring.test.helper.FieldHelper.testSetter;
import static org.folio.spring.test.mock.MockMvcConstant.VALUE;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class TenantConfigTest {

  private TenantConfig tenantConfig;

  @BeforeEach
  void beforeEach() {

    tenantConfig = new TenantConfig();
  }

  @ParameterizedTest
  @MethodSource("provideGetters")
  void gettersWorkTest(String method, String field, Object value) {

    testGetter(tenantConfig, method, field, value);
  }

  @ParameterizedTest
  @MethodSource("provideSetters")
  void settersWorkTest(String method, String field, Object value, Object initial) {

    testSetter(tenantConfig, method, field, value, initial);
  }

  /**
   * Provide variables for getters.
   *
   * @return
   *   The arguments array stream with the stream columns as:
   *     - method:  The method name.
   *     - field:   The field name.
   *     - value:   The expected value.
   */
  public static Stream<Arguments> provideGetters() {

    final List<Arguments> arguments = new ArrayList<>();
    final List<String> domainPackages = mockDomainPackages();
    final List<String> schemaScripts = mockSchemaScripts();
    final List<String> tenantlessPaths = mockTenantlessPaths();

    arguments.add(Arguments.of("getDefaultTenant",         "defaultTenant",         VALUE));
    arguments.add(Arguments.of("getDomainPackages",        "domainPackages",        domainPackages));
    arguments.add(Arguments.of("getHeaderName",            "headerName",            VALUE));
    arguments.add(Arguments.of("getIgnoreExistingTenants", "ignoreExistingTenants", TRUE));
    arguments.add(Arguments.of("getInitializeTenants",     "initializeTenants",     TRUE));
    arguments.add(Arguments.of("getRecreateTenants",       "recreateTenants",       TRUE));
    arguments.add(Arguments.of("getSchemaScripts",         "schemaScripts",         schemaScripts));
    arguments.add(Arguments.of("getTenantlessPaths",       "tenantlessPaths",       tenantlessPaths));

    return arguments.stream();
  }

  /**
   * Provide variables for setters.
   *
   * @return
   *   The arguments array stream with the stream columns as:
   *     - method:  The method name.
   *     - field:   The field name.
   *     - value:   The expected value.
   *     - initial: The initial value for cases where NULL is not allowed (integers, for example).
   */
  public static Stream<Arguments> provideSetters() {

    final List<Arguments> arguments = new ArrayList<>();
    final List<String> domainPackages = mockDomainPackages();
    final List<String> schemaScripts = mockSchemaScripts();
    final List<String> tenantlessPaths = mockTenantlessPaths();

    arguments.add(Arguments.of("setDefaultTenant",         "defaultTenant",         VALUE,           null));
    arguments.add(Arguments.of("setDomainPackages",        "domainPackages",        domainPackages,  null));
    arguments.add(Arguments.of("setHeaderName",            "headerName",            VALUE,           null));
    arguments.add(Arguments.of("setIgnoreExistingTenants", "ignoreExistingTenants", TRUE,            FALSE));
    arguments.add(Arguments.of("setInitializeTenants",     "initializeTenants",     TRUE,            FALSE));
    arguments.add(Arguments.of("setRecreateTenants",       "recreateTenants",       TRUE,            FALSE));
    arguments.add(Arguments.of("setSchemaScripts",         "schemaScripts",         schemaScripts,   null));
    arguments.add(Arguments.of("setTenantlessPaths",       "tenantlessPaths",       tenantlessPaths, null));

    return arguments.stream();
  }

  /**
   * Get the mocked domain package.
   *
   * @return The mocked data.
   */
  private static List<String> mockDomainPackages() {

    final List<String> domainPackages = new ArrayList<>();

    domainPackages.add(VALUE);

    return domainPackages;
  }

  /**
   * Get the mocked schema scripts.
   *
   * @return The mocked data.
   */
  private static List<String> mockSchemaScripts() {

    final List<String> schemaScripts = new ArrayList<>();

    schemaScripts.add(VALUE);

    return schemaScripts;
  }

  /**
   * Get the mocked tenantless paths.
   *
   * @return The mocked data.
   */
  private static List<String> mockTenantlessPaths() {

    final List<String> tenantlessPaths = new ArrayList<>();

    tenantlessPaths.add(VALUE);

    return tenantlessPaths;
  }

}
