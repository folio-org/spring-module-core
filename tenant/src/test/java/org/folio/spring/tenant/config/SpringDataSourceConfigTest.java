package org.folio.spring.tenant.config;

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

public class SpringDataSourceConfigTest {

  private SpringDataSourceConfig springDataSourceConfig;

  @BeforeEach
  void beforeEach() {

    springDataSourceConfig = new SpringDataSourceConfig();
  }

  @ParameterizedTest
  @MethodSource("provideGetters")
  void gettersWorkTest(String method, String field, Object value) {

    testGetter(springDataSourceConfig, method, field, value);
  }

  @ParameterizedTest
  @MethodSource("provideSetters")
  void settersWorkTest(String method, String field, Object value, Object initial) {

    testSetter(springDataSourceConfig, method, field, value, initial);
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

    arguments.add(Arguments.of("getDriverClassName", "driverClassName", VALUE));
    arguments.add(Arguments.of("getPassword",        "password",        VALUE));
    arguments.add(Arguments.of("getUrl",             "url",             VALUE));
    arguments.add(Arguments.of("getUsername",        "username",        VALUE));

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

    arguments.add(Arguments.of("setDriverClassName", "driverClassName", VALUE, null));
    arguments.add(Arguments.of("setPassword",        "password",        VALUE, null));
    arguments.add(Arguments.of("setUrl",             "url",             VALUE, null));
    arguments.add(Arguments.of("setUsername",        "username",        VALUE, null));

    return arguments.stream();
  }

}
