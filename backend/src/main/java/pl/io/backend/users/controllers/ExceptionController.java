package pl.io.backend.users.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.io.backend.users.exceptions.BadRequest;
import pl.io.backend.users.exceptions.ResourceNotFound;

@RestControllerAdvice
public class ExceptionController {
    @ExceptionHandler(ResourceNotFound.class)
    public ProblemDetail notFound(ResourceNotFound e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(BadRequest.class)
    public ProblemDetail badRequest(BadRequest e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
