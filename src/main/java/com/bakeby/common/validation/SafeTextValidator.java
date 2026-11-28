package com.bakeby.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Implements {@link SafeText}: rejects {@code <}, {@code >} and control characters. */
public class SafeTextValidator implements ConstraintValidator<SafeText, CharSequence> {

  @Override
  public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }
    return value.chars().noneMatch(SafeTextValidator::isForbidden);
  }

  private static boolean isForbidden(int c) {
    if (c == '<' || c == '>') {
      return true;
    }
    return Character.isISOControl(c) && c != '\t' && c != '\n' && c != '\r';
  }
}
