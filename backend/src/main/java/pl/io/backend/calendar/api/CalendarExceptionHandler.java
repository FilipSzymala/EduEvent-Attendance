package pl.io.backend.calendar.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pl.io.backend.calendar.exceptions.CalendarAccessDeniedException;
import pl.io.backend.calendar.exceptions.CalendarEventNotFoundException;
import pl.io.backend.calendar.exceptions.InvalidTimeRangeException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "pl.io.backend.calendar")
public class CalendarExceptionHandler {

    @ExceptionHandler(CalendarEventNotFoundException.class)
    public ProblemDetail handleNotFound(CalendarEventNotFoundException e) {
        return createProblemDetail(HttpStatus.NOT_FOUND, "Nie znaleziono", e.getMessage());
    }

    @ExceptionHandler(InvalidTimeRangeException.class)
    public ProblemDetail handleInvalidTimeRange(InvalidTimeRangeException e) {
        return createProblemDetail(HttpStatus.BAD_REQUEST, "Niepoprawny przedział czasowy", e.getMessage());
    }

    @ExceptionHandler(CalendarAccessDeniedException.class)
    public ProblemDetail handleAccessDenied(CalendarAccessDeniedException e) {
        return createProblemDetail(HttpStatus.FORBIDDEN, "Brak dostępu", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleBeanValidation(MethodArgumentNotValidException e) {
        final Map<String, String> errors = new LinkedHashMap<>();

        e.getBindingResult().getFieldErrors()
                .forEach(
                        error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage())
                );

        final ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Niepoprawne dane",
                "Popraw zaznaczone pola"
        );

        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class
    })
    public ProblemDetail handleBadFormat(Exception e) {
        return createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Niepoprawny format danych",
                "Sprawdź wymagane parametry oraz format identyfikatorów, dat i statusów"
        );
    }

    private ProblemDetail createProblemDetail(HttpStatus status, String title, String detail) {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);

        return problem;
    }
}