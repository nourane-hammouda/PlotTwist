package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.domain.exception.InvalidTraceException;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class F3ExceptionHandler {
    @ExceptionHandler({
        InvalidTraceException.class,
        ConstraintViolationException.class,
        MethodArgumentNotValidException.class
    })
    ProblemDetail badRequest(Exception exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "The F3 request is invalid");
        problem.setType(URI.create("https://plottwist.local/problems/invalid-trace"));
        problem.setTitle("Invalid trace request");
        return problem;
    }
}
