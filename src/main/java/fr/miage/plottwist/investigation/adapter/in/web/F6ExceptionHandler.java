package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.domain.exception.PlaceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les incohérences entre déclarations F4 et plan F2 en réponse HTTP explicite.
 */
@RestControllerAdvice(assignableTypes = F6Controller.class)
public class F6ExceptionHandler {
    @ExceptionHandler(PlaceNotFoundException.class)
    public ProblemDetail handleUnknownPlace(PlaceNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage() + ". Une déclaration référence une pièce absente du plan.");
        problem.setTitle("Données d'enquête incohérentes");
        return problem;
    }
}
