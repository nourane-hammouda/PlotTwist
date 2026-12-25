package fr.miage.plottwist.investigation.application.port.in;

import java.util.List;
import java.util.Set;

/**
 * Port entrant : énigme « La porte verrouillée » et analyse d'accessibilité du plan (F2).
 */
public interface LockedDoorUseCases {

    /** Passages dont la fermeture, à elle seule, couperait le plan complet. */
    List<DoorwayView> criticalDoorways();

    /**
     * Ce qui reste accessible depuis une pièce quand des passages sont fermés.
     *
     * @throws IllegalArgumentException si la pièce ou un passage n'existe pas dans le plan
     */
    AccessibilityView analyzeAccessibility(String fromPlaceId, List<DoorwayView> closedDoorways);

    /** Énigmes disponibles, sans leur solution. */
    List<PuzzleView> listPuzzles();

    /**
     * Vérifie la réponse du joueur : les suspects qui pouvaient atteindre la pièce du crime
     * (ensemble vide = personne, le coupable avait la clé).
     *
     * @throws fr.miage.plottwist.investigation.domain.exception.ResourceNotFoundException si l'énigme n'existe pas
     * @throws IllegalArgumentException si la réponse cite un suspect absent de l'énigme
     */
    VerdictView answerPuzzle(String puzzleId, Set<String> suspectIds);

    record DoorwayView(String fromId, String toId) {}

    record AccessibilityView(
            String fromPlaceId,
            List<DoorwayView> closedDoorways,
            List<String> reachablePlaceIds,
            List<String> unreachablePlaceIds,
            List<DoorwayView> criticalDoorways,
            boolean everyPlaceReachable) {
        public AccessibilityView {
            closedDoorways = List.copyOf(closedDoorways);
            reachablePlaceIds = List.copyOf(reachablePlaceIds);
            unreachablePlaceIds = List.copyOf(unreachablePlaceIds);
            criticalDoorways = List.copyOf(criticalDoorways);
        }
    }

    record SuspectView(String id, String name, String placeId, String placeName) {}

    record PuzzleView(
            String id,
            String title,
            String story,
            String timeWindow,
            String crimePlaceId,
            String crimePlaceName,
            List<DoorwayView> lockedDoorways,
            List<SuspectView> suspects) {
        public PuzzleView {
            lockedDoorways = List.copyOf(lockedDoorways);
            suspects = List.copyOf(suspects);
        }
    }

    record VerdictView(
            String puzzleId,
            boolean correct,
            List<String> expectedSuspectIds,
            boolean keyRequired,
            List<String> reachablePlaceIds,
            String explanation) {
        public VerdictView {
            expectedSuspectIds = List.copyOf(expectedSuspectIds);
            reachablePlaceIds = List.copyOf(reachablePlaceIds);
        }
    }
}
