package com.bakeby.common.exception;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * The single place where exceptions become HTTP responses, for every module. Every error is an RFC
 * 9457 Problem Details body with an extra {@code code} property ({@link ErrorCode}) and, for
 * validation errors, an {@code errors} list of {@link FieldViolation}s. Spring MVC's own exceptions
 * (404 for unknown paths, 405, 415 ...) are handled by the superclass.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  static final String CODE = "code";
  static final String ERRORS = "errors";

  @ExceptionHandler(BakebyException.class)
  ProblemDetail handleBakeby(BakebyException ex) {
    // Exhaustive over the sealed hierarchy: adding a new permitted subtype forces a decision here.
    switch (ex) {
      case ResourceNotFoundException _ -> log.debug("Not found: {}", ex.getMessage());
      case BusinessRuleException _, ConflictException _ ->
          log.info("Rejected request: {}", ex.getMessage());
    }
    return problem(ex.getErrorCode(), ex.getMessage());
  }

  @ExceptionHandler(ConstraintViolationException.class)
  ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
    var violations =
        ex.getConstraintViolations().stream()
            .map(v -> new FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
            .toList();
    return validationProblem(violations);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
    log.warn("Data integrity violation", ex);
    return problem(ErrorCode.CONFLICT, "The request conflicts with existing data");
  }

  @ExceptionHandler(Exception.class)
  ProblemDetail handleUnexpected(Exception ex) {
    log.error("Unhandled exception", ex);
    return problem(ErrorCode.INTERNAL_ERROR, "Something went wrong. Please try again later.");
  }

  /** {@code @Valid @RequestBody} failures on request DTO records. */
  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    var violations =
        ex.getBindingResult().getAllErrors().stream()
            .map(
                error ->
                    switch (error) {
                      case FieldError fe ->
                          new FieldViolation(fe.getField(), fe.getDefaultMessage());
                      default ->
                          new FieldViolation(error.getObjectName(), error.getDefaultMessage());
                    })
            .toList();
    return ResponseEntity.badRequest().headers(headers).body(validationProblem(violations));
  }

  /**
   * Constraint annotations directly on controller method parameters ({@code @PathVariable @Positive
   * Long id}).
   */
  @Override
  protected ResponseEntity<Object> handleHandlerMethodValidationException(
      HandlerMethodValidationException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    var violations =
        ex.getParameterValidationResults().stream()
            .flatMap(
                result ->
                    result.getResolvableErrors().stream()
                        .map(
                            error ->
                                new FieldViolation(
                                    result.getMethodParameter().getParameterName(),
                                    error.getDefaultMessage())))
            .toList();
    return ResponseEntity.badRequest().headers(headers).body(validationProblem(violations));
  }

  /** Unreadable JSON body (syntax error, wrong type). Hides parser details from clients. */
  @Override
  protected ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return ResponseEntity.badRequest()
        .headers(headers)
        .body(problem(ErrorCode.MALFORMED_REQUEST, "Request body is missing or not valid JSON"));
  }

  private static ProblemDetail validationProblem(List<FieldViolation> violations) {
    var problem = problem(ErrorCode.VALIDATION_FAILED, "One or more fields are invalid");
    problem.setProperty(ERRORS, violations);
    return problem;
  }

  private static ProblemDetail problem(ErrorCode code, String detail) {
    var problem = ProblemDetail.forStatusAndDetail(code.status(), detail);
    problem.setTitle(code.title());
    problem.setProperty(CODE, code.name());
    return problem;
  }
}
