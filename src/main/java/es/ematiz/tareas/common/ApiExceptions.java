package es.ematiz.tareas.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Errores de negocio y el código HTTP con el que se responden. */
public final class ApiExceptions {

    private ApiExceptions() {}

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public static class InvalidInput extends RuntimeException {
        public InvalidInput(String message) {
            super(message);
        }
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class NotFound extends RuntimeException {
        public NotFound(String message) {
            super(message);
        }
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    public static class Conflict extends RuntimeException {
        public Conflict(String message) {
            super(message);
        }
    }
}
