package pl.io.backend.event.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pl.io.backend.event.service.exception.EventAccessDeniedException;
import pl.io.backend.event.service.exception.EventNotFoundException;
import pl.io.backend.event.service.exception.EventStateException;
import pl.io.backend.event.service.exception.EventValidationException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "pl.io.backend.event")
public class EventExceptionHandler {

    @ExceptionHandler(EventNotFoundException.class)
    public ProblemDetail handleNotFound(EventNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Nie znaleziono", e.getMessage());
    }

    @ExceptionHandler(EventAccessDeniedException.class)
    public ProblemDetail handleAccessDenied(EventAccessDeniedException e) {
        return problem(HttpStatus.FORBIDDEN, "Brak dostępu", e.getMessage());
    }

    @ExceptionHandler(EventValidationException.class)
    public ProblemDetail handleValidation(EventValidationException e) {
        return problem(HttpStatus.BAD_REQUEST, "Niepoprawne dane", e.getMessage());
    }

    @ExceptionHandler(EventStateException.class)
    public ProblemDetail handleState(EventStateException e) {
        return problem(HttpStatus.CONFLICT, "Operacja niedozwolona", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleBeanValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Niepoprawne dane", "Popraw zaznaczone pola");
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ProblemDetail handleBadFormat(Exception e) {
        return problem(HttpStatus.BAD_REQUEST, "Niepoprawny format danych",
                "Sprawdź format identyfikatorów, dat i statusów");
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}