package org.openapitools.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.openapitools.model.Error;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Único lugar donde se decide el código HTTP de un error
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    static final String INTERNAL_ERROR = "Internal server error.";

    @ExceptionHandler(UnauthenticatedException.class)
    public ResponseEntity<Error> handleUnauthenticatedException(UnauthenticatedException ex) {
        return business(HttpStatus.valueOf(401), ex);
    }

    @ExceptionHandler(InvalidDataException.class)
    public ResponseEntity<Error> handleInvalidDataException(InvalidDataException ex) {
        return business(HttpStatus.valueOf(400), ex);
    }

    @ExceptionHandler(InvalidCategoryHierarchyException.class)
    public ResponseEntity<Error> handleInvalidCategoryHierarchyException(InvalidCategoryHierarchyException ex) {
        return business(HttpStatus.valueOf(400), ex);
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<Error> handleCategoryNotFoundException(CategoryNotFoundException ex) {
        return business(HttpStatus.valueOf(404), ex);
    }

    @ExceptionHandler(CategoryNameAlreadyExistsException.class)
    public ResponseEntity<Error> handleCategoryNameAlreadyExistsException(CategoryNameAlreadyExistsException ex) {
        return business(HttpStatus.valueOf(409), ex);
    }

    @ExceptionHandler(CategoryInUseException.class)
    public ResponseEntity<Error> handleCategoryInUseException(CategoryInUseException ex) {
        return business(HttpStatus.valueOf(409), ex);
    }

    @ExceptionHandler(DependencyBadResponseException.class)
    public ResponseEntity<Error> handleDependencyBadResponseException(DependencyBadResponseException ex) {
        return business(HttpStatus.valueOf(502), ex);
    }

    @ExceptionHandler(DependencyUnavailableException.class)
    public ResponseEntity<Error> handleDependencyUnavailableException(DependencyUnavailableException ex) {
        return business(HttpStatus.valueOf(503), ex);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Error> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map((ConstraintViolation<?> v) -> v.getPropertyPath() + ": " + v.getMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return body(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Error> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getClass().getSimpleName());
        return body(HttpStatus.CONFLICT, "The request conflicts with existing data.");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Error> handleOptimisticLocking(OptimisticLockingFailureException ex) {
        return body(HttpStatus.CONFLICT, "The resource was modified concurrently. Retry the operation.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Error> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex.getBindingResult().getAllErrors().stream()
                .map(e -> (e instanceof FieldError f ? f.getField() : e.getObjectName()) + ": " + e.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(status).body(new Error(status.value(), message));
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex.getAllValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream()
                        .map((MessageSourceResolvable e) -> r.getMethodParameter().getParameterName() + ": " + e.getDefaultMessage()))
                .sorted()
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(status).body(new Error(status.value(), message));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("Server error", ex);
        }
        String message = status.is5xxServerError() ? INTERNAL_ERROR : clientMessage(ex, status);
        return ResponseEntity.status(status).headers(headers).body(new Error(status.value(), message));
    }

    private static String clientMessage(Exception ex, HttpStatusCode status) {
        if (ex instanceof org.springframework.http.converter.HttpMessageNotReadableException) {
            return "Malformed request body.";
        }
        if (ex instanceof org.springframework.web.method.annotation.MethodArgumentTypeMismatchException m) {
            return "Invalid value for parameter '" + m.getName() + "'.";
        }
        if (ex instanceof org.springframework.beans.TypeMismatchException m) {
            return "Invalid value for parameter '" + m.getPropertyName() + "'.";
        }
        HttpStatus resolved = HttpStatus.resolve(status.value());
        return resolved != null ? resolved.getReasonPhrase() + "." : "Request error.";
    }

    private ResponseEntity<Error> business(HttpStatus status, BusinessException ex) {
        if (status.is5xxServerError()) {
            log.error("Dependency failure: {}", ex.getMessage());
        } else {
            log.warn("{}: {}", ex.getClass().getSimpleName(), ex.getMessage());
        }
        return body(status, ex.getMessage());
    }

    private static ResponseEntity<Error> body(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new Error(status.value(), message));
    }
}
