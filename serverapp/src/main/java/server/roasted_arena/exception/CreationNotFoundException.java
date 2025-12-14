package server.roasted_arena.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CreationNotFoundException extends RuntimeException {
    public CreationNotFoundException(String message) {
        super(message);
    }
}