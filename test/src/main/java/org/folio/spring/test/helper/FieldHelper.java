package org.folio.spring.test.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.util.ReflectionTestUtils.getField;
import static org.springframework.test.util.ReflectionTestUtils.invokeGetterMethod;
import static org.springframework.test.util.ReflectionTestUtils.invokeSetterMethod;
import static org.springframework.test.util.ReflectionTestUtils.setField;

/**
 * Provide functions for testing getters and setters.
 */
public class FieldHelper {

  /**
   * Prohibit construction on this helper utility.
   */
  private FieldHelper() {
    // Should not do anything.
  }

  /**
   * Test the getter for the given object.
   *
   * Named method must be a getter.
   *
   * @param object  The class object.
   * @param method  The method name.
   * @param field   The field name.
   * @param value   The expected value.
   */
  public static void testGetter(Object object, String method, String field, Object value) {

    setField(object, field, value);

    assertEquals(value, invokeGetterMethod(object, method));
  }

  /**
   * Test the setter for unit the given object.
   *
   * Named method must be a setter.
   *
   * @param object  The class object.
   * @param method  The method name.
   * @param field   The field name.
   * @param value   The expected value.
   */
  public static void testSetter(Object object, String method, String field, Object value) {

    FieldHelper.testSetter(object, method, field, value, null);
  }

  /**
   * Test the setter for unit the given object, with a custom initial value.
   *
   * Named method must be a getter.
   *
   * @param object  The class object.
   * @param method  The method name.
   * @param field   The field name.
   * @param value   The expected value.
   * @param initial The initial value for cases where NULL is not allowed (integers, for example).
   */
  public static void testSetter(Object object, String method, String field, Object value, Object initial) {

    setField(object, field, initial);

    invokeSetterMethod(object, method, value);

    assertEquals(value, getField(object, field));
  }

}
