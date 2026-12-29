package com.example.spring.core.shared.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;



import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final ProblemDetailFactory problemFactory;

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public GlobalExceptionHandler(ProblemDetailFactory problemFactory) {
        this.problemFactory = problemFactory;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException cause
                && "uk_transfers_user_idempotency_key".equalsIgnoreCase(cause.getConstraintName())) {
            return handleConflict(BusinessRuleConflictException.idempotencyKeyReused(), request);
        }
        return handleUnexpected(ex, request); // другие нарушения не маскируем под 409
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetail> handleMissingHeader(
            MissingRequestHeaderException ex,
            HttpServletRequest request
    ) {
        return respond(problemFactory.create(
                HttpStatus.BAD_REQUEST, "bad-request", "Bad Request",
                "Missing required header: " + ex.getHeaderName(), "BAD_REQUEST", request));
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            HttpMessageNotReadableException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<ProblemDetail> handleBadRequest(
            Exception ex,
            HttpServletRequest request
    ) {
        String detail = "Invalid request parameters";
        if (ex instanceof HttpMessageNotReadableException) {
            detail = "Malformed JSON request body";
        } else if (ex instanceof ConstraintViolationException) {
            detail = "Request validation failed";
        }

        return respond(problemFactory.create(
                HttpStatus.BAD_REQUEST, "bad-request", "Bad Request",
                detail, "BAD_REQUEST", request));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ProblemDetail> handleCodedBadRequest(
            BadRequestException ex,
            HttpServletRequest request
    ) {
        return respond(problemFactory.create(
                HttpStatus.BAD_REQUEST, ex.getTypeSlug(), ex.getTitle(),
                ex.getMessage(), ex.getErrorCode(), request));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(HttpServletRequest request) {
        return respond(problemFactory.create(
                HttpStatus.NOT_FOUND, "resource-not-found", "Resource Not Found",
                "Requested resource was not found", "NOT_FOUND", request));
    }

    @ExceptionHandler(BusinessRuleConflictException.class)
    public ResponseEntity<ProblemDetail> handleConflict(
            BusinessRuleConflictException ex,
            HttpServletRequest request
    ) {
        ProblemDetail problem = problemFactory.create(
                HttpStatus.CONFLICT, ex.getTypeSlug(), ex.getTitle(),
                ex.getMessage(), ex.getErrorCode(), request);
        if (ex.getMetadata() != null && !ex.getMetadata().isEmpty()) {
            problem.setProperty("metadata", ex.getMetadata());
        }
        return respond(problem);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", String.valueOf(error.getDefaultMessage())))
                .toList();

        ProblemDetail problem = problemFactory.create(
                HttpStatus.BAD_REQUEST, "validation-error", "Validation Failed",
                "One or more fields failed validation", "VALIDATION_ERROR", request);
        problem.setProperty("errors", errors);
        return respond(problem);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentials(HttpServletRequest request) {
        return respond(problemFactory.create(
                HttpStatus.UNAUTHORIZED, "invalid-credentials", "Unauthorized",
                "Invalid email or password", "INVALID_CREDENTIALS", request));
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRefreshToken(
            InvalidRefreshTokenException ex,
            HttpServletRequest request
    ) {
        return respond(problemFactory.create(
                HttpStatus.UNAUTHORIZED, "invalid-refresh-token", "Unauthorized",
                ex.getMessage(), "INVALID_REFRESH_TOKEN", request));
    }
    private ResponseEntity<ProblemDetail> respond(ProblemDetail problem) {
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        ProblemDetail problem = problemFactory.create(
                HttpStatus.BAD_REQUEST, "invalid-parameter", "Invalid Parameter",
                "Invalid value for parameter '" + ex.getName() + "'",
                "INVALID_PARAMETER", request);
        problem.setProperty("parameter", ex.getName());

        Class<?> type = ex.getRequiredType();
        if (type != null && type.isEnum()) {
            List<String> allowedValues = Arrays.stream(type.getEnumConstants())
                    .map(constant -> ((Enum<?>) constant).name())
                    .toList();
            problem.setProperty("allowedValues", allowedValues);
        }

        return respond(problem);
    }
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void rethrowSecurity(RuntimeException ex) {
        throw ex; // 401/403 формирует Security
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        HttpHeaders headers = new HttpHeaders();



        // стандартные MVC-ошибки (404, 405, 415) сохраняют свой статус
        if (ex instanceof ErrorResponse error) {
            status = HttpStatus.valueOf(error.getStatusCode().value());
            headers = error.getHeaders();
        }
        if (status.is5xxServerError()) {
            log.error("Unhanhdled exception: {} {}", request.getMethod(), request.getRequestURI(), ex);
        }
        String detail = status == HttpStatus.INTERNAL_SERVER_ERROR
                ? "An unexpected error occurred"
                : status.getReasonPhrase();

        ProblemDetail problem = problemFactory.create(
                status, status.name().toLowerCase(Locale.ROOT).replace('_', '-'),
                status.getReasonPhrase(), detail,
                status.name(), request);
        return ResponseEntity.status(status).headers(headers).body(problem);
    }
}