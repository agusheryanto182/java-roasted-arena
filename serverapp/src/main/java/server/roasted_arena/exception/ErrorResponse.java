package server.roasted_arena.exception;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Data
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;

    @Builder.Default
    private List<FieldError> errors = Collections.emptyList();

    @Data
    @Builder
    public static class FieldError {
        private String field;
        private String message;
    }
}