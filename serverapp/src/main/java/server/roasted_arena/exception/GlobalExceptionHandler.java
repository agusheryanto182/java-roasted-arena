package server.roasted_arena.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponse> buildError(HttpStatus status, String error, String message, List<ErrorResponse.FieldError> details) {
        return ResponseEntity.status(status).body(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(status.value())
                        .error(error)
                        .message(message)
                        .errors(details)
                        .build()
        );
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundPath(NoHandlerFoundException ex) {
        log.warn("No handler found for request: {}", ex.getRequestURL());
        return buildError(HttpStatus.NOT_FOUND, "Not Found", "The requested resource was not found", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> ErrorResponse.FieldError.builder()
                        .field(err.getField())
                        .message(err.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());
        log.warn("Validation failed: {}", ex.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, "Validation Failed", "Request validation failed", fieldErrors);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.error("Data integrity violation: {}", ex.getMessage());
        return buildError(HttpStatus.CONFLICT, "Data Conflict", "Data conflict or constraint violation occurred", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "An unexpected error occurred", null);
    }

    @ExceptionHandler(CreationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCreationNotFound(CreationNotFoundException ex) {
        log.warn("Creation not found: {}", ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, "Creation Not Found", ex.getMessage(), null);
    }

    @ExceptionHandler(FeedbackNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFeedbackNotFound(FeedbackNotFoundException ex) {
        log.warn("Feedback not found: {}", ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, "Feedback Not Found", ex.getMessage(), null);
    }

    @ExceptionHandler(InvalidFeedbackTypeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFeedbackType(InvalidFeedbackTypeException ex) {
        log.warn("Invalid feedback type: {}", ex.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, "Invalid Feedback Type", ex.getMessage(), null);
    }
}
