package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.application.port.in.LockedDoorUseCases;
import fr.miage.plottwist.investigation.application.port.in.LockedDoorUseCases.AccessibilityView;
import fr.miage.plottwist.investigation.application.port.in.LockedDoorUseCases.DoorwayView;
import fr.miage.plottwist.investigation.application.port.in.LockedDoorUseCases.PuzzleView;
import fr.miage.plottwist.investigation.application.port.in.LockedDoorUseCases.VerdictView;
import fr.miage.plottwist.investigation.domain.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * Contrôleur REST — F2 : énigme « La porte verrouillée » et accessibilité du plan.
 *
 * <ul>
 *   <li>GET  /api/v1/places/doorways/critical      → passages critiques du plan complet</li>
 *   <li>POST /api/v1/places/accessibility          → pièces atteignables avec des passages fermés</li>
 *   <li>GET  /api/v1/places/puzzles                → énigmes, sans solution</li>
 *   <li>POST /api/v1/places/puzzles/{id}/answer    → vérification de la réponse du joueur</li>
 * </ul>
 */
@RestController
@CrossOrigin(origins = {
    "http://localhost:8000", "http://127.0.0.1:8000",
    "http://localhost:8001", "http://127.0.0.1:8001"
})
@RequestMapping("/api/v1/places")
public class LockedDoorController {

    private final LockedDoorUseCases useCases;

    public LockedDoorController(LockedDoorUseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/doorways/critical")
    public List<DoorwayView> criticalDoorways() {
        return useCases.criticalDoorways();
    }

    @PostMapping("/accessibility")
    public AccessibilityView analyzeAccessibility(@RequestBody AccessibilityRequest request) {
        return useCases.analyzeAccessibility(request.fromId(), request.closedDoorways());
    }

    @GetMapping("/puzzles")
    public List<PuzzleView> listPuzzles() {
        return useCases.listPuzzles();
    }

    @PostMapping("/puzzles/{id}/answer")
    public VerdictView answerPuzzle(@PathVariable String id, @RequestBody AnswerRequest request) {
        return useCases.answerPuzzle(id, request.suspectIds() == null ? Set.of() : request.suspectIds());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleInvalidRequest(IllegalArgumentException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Requête invalide");
        return problem;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Énigme introuvable");
        return problem;
    }

    /** Corps de POST /accessibility. {@code closedDoorways} peut être absent ou vide. */
    public record AccessibilityRequest(String fromId, List<DoorwayView> closedDoorways) {}

    /** Corps de POST /puzzles/{id}/answer. Un ensemble vide signifie « personne ». */
    public record AnswerRequest(Set<String> suspectIds) {}
}
