package org.folio.spring.tenant.controller.advice;

import static org.folio.spring.test.mock.MockMvcConstant.APP_JSON;
import static org.folio.spring.test.mock.MockMvcConstant.JSON_OBJECT;
import static org.folio.spring.test.mock.MockMvcConstant.OKAPI_HEAD;
import static org.folio.spring.test.mock.MockMvcRequest.appendBody;
import static org.folio.spring.test.mock.MockMvcRequest.appendHeaders;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.log;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.folio.spring.tenant.controller.TenantController;
import org.folio.spring.tenant.exception.TenantAlreadyExistsException;
import org.folio.spring.tenant.exception.TenantDoesNotExistException;
import org.hibernate.HibernateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class TenantControllerAdviceTest {

  private static final String PATH = "/_/tenant";

  private final TenantControllerAdvice tenantControllerAdvice = new TenantControllerAdvice();

  @Mock
  private TenantController tenantController;

  private MockMvc mvc;

  @BeforeEach
  void beforeEach() {

    mvc = MockMvcBuilders.standaloneSetup(tenantController)
      .setControllerAdvice(tenantControllerAdvice)
      .build();
  }

  @ParameterizedTest
  @MethodSource("provideExceptionsToMatch")
  void exceptionsThrownTest(Exception exception, String simpleName, int status) throws Exception {
    when(tenantController.create(any(), anyString())).thenThrow(exception);

    final MockHttpServletRequestBuilder request = appendHeaders(post(PATH), OKAPI_HEAD, APP_JSON, APP_JSON);

    final MvcResult result = mvc.perform(appendBody(request, JSON_OBJECT))
      .andDo(log()).andExpect(status().is(status)).andReturn();

    final Pattern pattern = Pattern.compile("\"type\":\"" + simpleName + "\"");
    final Matcher matcher = pattern.matcher(result.getResponse().getContentAsString());
    assertTrue(matcher.find());
  }

  /**
   * Helper function for parameterized test providing the exceptions to be matched.
   *
   * @return
   *   The arguments array stream with the stream columns as:
   *     - Exception exception.
   *     - String simpleName (exception name to match).
   *     - int status (response HTTP status code for the exception).
   *
   * @throws SecurityException
   */
  private static Stream<Arguments> provideExceptionsToMatch() throws SecurityException {

    final List<Arguments> arguments = new ArrayList<>();

    arguments.add(Arguments.of(new SQLException(),                   SQLException.class.getSimpleName(),                 500));
    arguments.add(Arguments.of(new IOException(),                    IOException.class.getSimpleName(),                  500));
    arguments.add(Arguments.of(new HibernateException(""),           HibernateException.class.getSimpleName(),           500));
    arguments.add(Arguments.of(new TenantAlreadyExistsException(""), TenantAlreadyExistsException.class.getSimpleName(), 204));
    arguments.add(Arguments.of(new TenantDoesNotExistException(""),  TenantDoesNotExistException.class.getSimpleName(),  400));

    return arguments.stream();
  }
}
