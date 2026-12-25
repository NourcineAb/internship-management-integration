package com.iit.internship.advice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import com.iit.internship.dto.response.ApiErrorResponse;
import com.iit.internship.exception.DuplicateAccountException;
import com.iit.internship.exception.DuplicateSpecialtyException;
import com.iit.internship.exception.DuplicateSupervisionAssignmentException;

import jakarta.validation.ConstraintViolationException;

/**
 * Structured HTTP error responses for exceptions raised once a controller
 * handler has been entered (including service and validator exceptions).
 *
 * <p>All messages are fixed constants: no exception message, class name,
 * stack trace, SQL fragment, credential or hash is ever copied into a response.
 * Only the request URI is returned (never the query string).
 *
 * <p>Limits: this advice does NOT see errors produced before the controller is
 * entered — formLogin failures ({@code BadCredentialsException}, legacy hash
 * refusal, disabled/locked accounts), CSRF rejections and the anonymous 403/302
 * from {@code AuthorizationFilter} are handled by the Spring Security filter
 * chain and keep their current behaviour. Likewise, handler-mapping failures
 * that Spring MVC resolves on its own keep their framework status; the generic
 * handler only preserves such statuses via {@link ErrorResponse} and does not
 * pretend to replace filter-level handling.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String VALIDATION_FAILED = "Validation failed";
    private static final String MALFORMED_BODY = "Malformed or unreadable request body";
    private static final String INVALID_PARAMETER = "Invalid request parameter";
    private static final String MISSING_PARAMETER = "Missing required request parameter";
    private static final String ACCESS_DENIED = "Access denied";
    private static final String AUTHENTICATION_REQUIRED = "Authentication required";
    private static final String RESOURCE_NOT_FOUND = "Resource not found";
    private static final String INVALID_REQUEST = "Invalid request";
    private static final String BUSINESS_CONFLICT = "Business state conflict";
    private static final String DUPLICATE_ASSIGNMENT =
            "A supervision assignment already exists for this student, teacher and academic year";
    private static final String DUPLICATE_ACCOUNT =
            "An account with this email or identifier already exists";
    private static final String DUPLICATE_SPECIALTY =
            "A specialty with this code or name already exists";
    private static final String UNEXPECTED_ERROR = "An unexpected error occurred";

    /* ---------- A. DTO validation and request parsing ---------- */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException exception, WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            String message = error.getDefaultMessage();
            if (message != null) {
                fieldErrors.putIfAbsent(error.getField(), message);
            }
        }
        return response(HttpStatus.BAD_REQUEST, VALIDATION_FAILED, fieldErrors, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception, WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                fieldErrors.putIfAbsent(
                        violation.getPropertyPath().toString(), violation.getMessage()));
        return response(HttpStatus.BAD_REQUEST, VALIDATION_FAILED, fieldErrors, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(
            HttpMessageNotReadableException exception, WebRequest request) {
        // The original message can contain payload fragments or type names.
        return response(HttpStatus.BAD_REQUEST, MALFORMED_BODY, Map.of(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception, WebRequest request) {
        return response(HttpStatus.BAD_REQUEST, INVALID_PARAMETER, Map.of(), request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException exception, WebRequest request) {
        return response(HttpStatus.BAD_REQUEST, MISSING_PARAMETER, Map.of(), request);
    }

    /* ---------- B. Authentication and authorization ---------- */

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException exception, WebRequest request) {
        return response(HttpStatus.FORBIDDEN, ACCESS_DENIED, Map.of(), request);
    }

    /** Java {@link SecurityException} from the validators is an authorization failure too. */
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiErrorResponse> handleSecurityException(
            SecurityException exception, WebRequest request) {
        return response(HttpStatus.FORBIDDEN, ACCESS_DENIED, Map.of(), request);
    }

    /** Only applies when an AuthenticationException actually reaches a controller. */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(
            AuthenticationException exception, WebRequest request) {
        return response(HttpStatus.UNAUTHORIZED, AUTHENTICATION_REQUIRED, Map.of(), request);
    }

    /** Controller-thrown statuses (403 role dispatch, 404 latest attempt) keep their status. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(
            ResponseStatusException exception, WebRequest request) {
        String reason = exception.getReason();
        String message = reason == null || reason.isBlank()
                ? reason(exception.getStatusCode())
                : reason;
        return response(exception.getStatusCode(), message, Map.of(), request);
    }

    /* ---------- C. Missing resources ---------- */

    /** Every NoSuchElementException in this project is an orElseThrow on an entity lookup. */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            NoSuchElementException exception, WebRequest request) {
        return response(HttpStatus.NOT_FOUND, RESOURCE_NOT_FOUND, Map.of(), request);
    }

    /* ---------- D. Business conflicts ---------- */

    /**
     * IllegalArgumentException is used for invalid input across the validators,
     * so it stays 400. Some of its messages describe an absent entity, but no
     * reliable distinction exists without changing the exception types, which
     * is out of scope; such cases therefore remain 400 rather than 404.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidArgument(
            IllegalArgumentException exception, WebRequest request) {
        return response(HttpStatus.BAD_REQUEST, INVALID_REQUEST, Map.of(), request);
    }

    /** IllegalStateException consistently signals an invalid business state transition. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiErrorResponse> handleConflict(
            IllegalStateException exception, WebRequest request) {
        return response(HttpStatus.CONFLICT, BUSINESS_CONFLICT, Map.of(), request);
    }

    /** Duplicate supervision assignment: 409 with a fixed, explicit business message. */
    @ExceptionHandler(DuplicateSupervisionAssignmentException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateAssignment(WebRequest request) {
        return response(HttpStatus.CONFLICT, DUPLICATE_ASSIGNMENT, Map.of(), request);
    }

    /** Duplicate email or profile identifier: 409 with a fixed, safe message. */
    @ExceptionHandler(DuplicateAccountException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateAccount(WebRequest request) {
        return response(HttpStatus.CONFLICT, DUPLICATE_ACCOUNT, Map.of(), request);
    }

    /** Duplicate specialty code or name: 409 with a fixed, explicit message. */
    @ExceptionHandler(DuplicateSpecialtyException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateSpecialty(WebRequest request) {
        return response(HttpStatus.CONFLICT, DUPLICATE_SPECIALTY, Map.of(), request);
    }

    /* ---------- E. Unexpected errors ---------- */

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception exception, WebRequest request) {
        HttpStatusCode status = exception instanceof ErrorResponse errorResponse
                ? errorResponse.getStatusCode()
                : HttpStatus.INTERNAL_SERVER_ERROR;
        String message = status.value() == HttpStatus.INTERNAL_SERVER_ERROR.value()
                ? UNEXPECTED_ERROR
                : reason(status);
        return response(status, message, Map.of(), request);
    }

    private ResponseEntity<ApiErrorResponse> response(
            HttpStatusCode status, String message, Map<String, String> fieldErrors, WebRequest request) {
        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                reason(status),
                message,
                path(request),
                fieldErrors);
        return ResponseEntity.status(status).body(body);
    }

    private String reason(HttpStatusCode status) {
        return status instanceof HttpStatus httpStatus ? httpStatus.getReasonPhrase() : "Error";
    }

    private String path(WebRequest request) {
        return request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : "";
    }
}
