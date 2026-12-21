package org.folio.spring.tenant.config;

import static org.folio.spring.test.helper.FieldHelper.testGetter;
import static org.folio.spring.test.helper.FieldHelper.testSetter;
import static org.folio.spring.test.mock.MockMvcConstant.INT_VALUE;
import static org.folio.spring.test.mock.MockMvcConstant.VALUE;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class TenantAsyncConfigTest {

  private TenantAsyncConfig tenantAsyncConfig;

  @BeforeEach
  void beforeEach() {

    tenantAsyncConfig = new TenantAsyncConfig();
  }

  @ParameterizedTest
  @MethodSource("provideGetters")
  void gettersWorkTest(String method, String field, Object value) {

    testGetter(tenantAsyncConfig, method, field, value);
  }

  @ParameterizedTest
  @MethodSource("provideSetters")
  void settersWorkTest(String method, String field, Object value, Object initial) {

    testSetter(tenantAsyncConfig, method, field, value, initial);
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

    arguments.add(Arguments.of("getCorePoolSize",     "corePoolSize",     INT_VALUE));
    arguments.add(Arguments.of("getMaxPoolSize",      "maxPoolSize",      INT_VALUE));
    arguments.add(Arguments.of("getQueueCapacity",    "queueCapacity",    INT_VALUE));
    arguments.add(Arguments.of("getThreadNamePrefix", "threadNamePrefix", VALUE));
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
    final Integer integer = -1;

    arguments.add(Arguments.of("setCorePoolSize",     "corePoolSize",     INT_VALUE, integer));
    arguments.add(Arguments.of("setMaxPoolSize",      "maxPoolSize",      INT_VALUE, integer));
    arguments.add(Arguments.of("setQueueCapacity",    "queueCapacity",    INT_VALUE, integer));
    arguments.add(Arguments.of("setThreadNamePrefix", "threadNamePrefix", VALUE,     null));

    return arguments.stream();
  }

}
