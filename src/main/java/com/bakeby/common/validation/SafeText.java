package com.bakeby.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Input sanitization by rejection: the value must not contain markup ({@code <} or {@code >}) or
 * control characters (anything below U+0020 except tab, line feed and carriage return, plus
 * U+007F-U+009F). A violation becomes a 400 {@code VALIDATION_FAILED} Problem Details response via
 * {@code GlobalExceptionHandler}.
 *
 * <p>{@code null} is valid, so combine with {@code @NotBlank} when the value is required, and
 * always pair with {@code @Size(max = ...)}. Use it on every free-text {@code String} in a request
 * record, {@code @RequestParam} and {@code @PathVariable}.
 */
@Documented
@Constraint(validatedBy = SafeTextValidator.class)
@Target({
  ElementType.METHOD,
  ElementType.FIELD,
  ElementType.ANNOTATION_TYPE,
  ElementType.CONSTRUCTOR,
  ElementType.PARAMETER,
  ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
public @interface SafeText {

  String message() default "must not contain markup or control characters";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
