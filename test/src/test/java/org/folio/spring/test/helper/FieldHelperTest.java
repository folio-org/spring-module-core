package org.folio.spring.test.helper;

import static org.folio.spring.test.mock.MockMvcConstant.VALUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.springframework.test.util.ReflectionTestUtils.getField;
import static org.springframework.test.util.ReflectionTestUtils.invokeGetterMethod;
import static org.springframework.test.util.ReflectionTestUtils.invokeSetterMethod;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class FieldHelperTest {

  private static final String INITIAL = "initial";

  private static final String OTHER = "other";

  private TestClass testClass;

  @BeforeEach
  void beforeEacb() {

    testClass = new TestClass();
  }

  @Test
  void gettersWorkTest() {

    // Set value to other so that it is neither null nor VALUE to fully test the testGetter() method.
    setField(testClass, "value", OTHER);

    try (final MockedStatic<ReflectionTestUtils> mocked = mockStatic(ReflectionTestUtils.class, CALLS_REAL_METHODS)) {

      FieldHelper.testGetter(testClass, "getValue", "value", VALUE);

      mocked.verify(() -> setField(testClass, "value", VALUE), times(1));
      mocked.verify(() -> invokeGetterMethod(testClass, "getValue"), times(1));
    }

    assertEquals(VALUE, getField(testClass, "value"));
  }

  @Test
  void settersWithInitialWorkTest() {

    // Set value to other so that it is neither null nor VALUE to fully test the testSetter() method.
    setField(testClass, "value", OTHER);

    try (final MockedStatic<ReflectionTestUtils> mocked = mockStatic(ReflectionTestUtils.class, CALLS_REAL_METHODS)) {

      FieldHelper.testSetter(testClass, "setValue", "value", VALUE, INITIAL);

      mocked.verify(() -> setField(testClass, "value", INITIAL), times(1));
      mocked.verify(() -> getField(testClass, "value"), times(1));
      mocked.verify(() -> invokeSetterMethod(testClass, "setValue", VALUE), times(1));
    }

    assertEquals(VALUE, getField(testClass, "value"));
  }

  @Test
  void settersWithoutInitialWorkTest() {

    // Set value to other so that it is neither null nor VALUE to fully test the testGetter() method.
    setField(testClass, "value", OTHER);

    try (final MockedStatic<ReflectionTestUtils> mocked = mockStatic(ReflectionTestUtils.class, CALLS_REAL_METHODS)) {

      FieldHelper.testSetter(testClass, "setValue", "value", VALUE);

      mocked.verify(() -> setField(testClass, "value", null), times(1));
      mocked.verify(() -> getField(testClass, "value"), times(1));
      mocked.verify(() -> invokeSetterMethod(testClass, "setValue", VALUE), times(1));
    }

    assertEquals(VALUE, getField(testClass, "value"));
  }

  /**
   * A class to be used to test that the testGetter() and FieldHelper methods work.
   */
  private class TestClass {

    private String value;

    /**
     * Get the value.
     *
     * @return The value.
     */
    @SuppressWarnings("unused")
    public String getValue() {

      return value;
    }

    /**
     * Set the value.
     *
     * @param value The value.
     */
    @SuppressWarnings("unused")
    public void setValue(String value) {

      this.value = value;
    }

  }

}
