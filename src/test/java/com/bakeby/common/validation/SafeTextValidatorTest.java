package com.bakeby.common.validation;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SafeTextValidatorTest {

  record Holder(@SafeText String text) {}

  private static ValidatorFactory factory;
  private static Validator validator;

  @BeforeAll
  static void setUp() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    factory.close();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "Chocolate Cake",
        "Rs. 450 (eggless) & fresh",
        "Crème brûlée 🎂",
        "line one\nline two\ttabbed\r\n",
        ""
      })
  void acceptsPlainText(String text) {
    assertThat(validator.validate(new Holder(text))).isEmpty();
  }

  @Test
  void acceptsNull() {
    assertThat(validator.validate(new Holder(null))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "<script>alert(1)</script>",
        "a < b",
        "a > b",
        "nul\u0000byte",
        "escape\u001b[31m",
        "bell\u0007",
        "next-line\u0085"
      })
  void rejectsMarkupAndControlCharacters(String text) {
    var violations = validator.validate(new Holder(text));

    assertThat(violations).hasSize(1);
    assertThat(violations.iterator().next().getMessage())
        .isEqualTo("must not contain markup or control characters");
  }
}
