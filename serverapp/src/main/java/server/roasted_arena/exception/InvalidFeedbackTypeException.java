package server.roasted_arena.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidFeedbackTypeException extends RuntimeException {
    public InvalidFeedbackTypeException(String message) {
        super(message);
    }
}