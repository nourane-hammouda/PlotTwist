package fr.miage.plottwist.investigation.domain.model;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Énigme « La porte verrouillée » (F2).
 *
 * <p>Pendant une fenêtre de temps, certains passages du plan étaient fermés à clé. Le joueur
 * doit dire quels suspects pouvaient atteindre la pièce du crime sans franchir un passage
 * fermé. Si aucun ne le pouvait, le coupable avait forcément la clé.</p>
 *
 * <p>La solution n'est pas stockée : elle est recalculée sur le plan par
 * {@link fr.miage.plottwist.investigation.domain.algo.LockedDoorSolver}.</p>
 *
 * @param id              identifiant stable de l'énigme
 * @param title           titre affiché au joueur
 * @param story           récit présentant l'affaire
 * @param timeWindow      fenêtre de temps concernée, telle qu'affichée (ex. « 21 h 30 – 21 h 45 »)
 * @param crimePlaceId    pièce où le méfait a eu lieu
 * @param lockedDoorways  passages fermés à clé pendant la fenêtre (au moins un)
 * @param suspects        position de chaque suspect pendant la fenêtre (au moins un)
 */
public record LockedDoorPuzzle(
        String id,
        String title,
        String story,
        String timeWindow,
        PlaceId crimePlaceId,
        Set<DoorwayRef> lockedDoorways,
        List<SuspectPosition> suspects) {

    public LockedDoorPuzzle {
        requireText(id, "L'identifiant de l'énigme");
        requireText(title, "Le titre de l'énigme");
        requireText(story, "Le récit de l'énigme");
        requireText(timeWindow, "La fenêtre de temps");
        Objects.requireNonNull(crimePlaceId, "La pièce du crime est obligatoire.");
        lockedDoorways = Set.copyOf(Objects.requireNonNull(lockedDoorways, "Les passages fermés sont obligatoires."));
        suspects = List.copyOf(Objects.requireNonNull(suspects, "Les suspects sont obligatoires."));
        if (lockedDoorways.isEmpty()) {
            throw new IllegalArgumentException("Une énigme de porte verrouillée ferme au moins un passage.");
        }
        if (suspects.isEmpty()) {
            throw new IllegalArgumentException("Une énigme compte au moins un suspect.");
        }
        Set<String> ids = new HashSet<>();
        for (SuspectPosition suspect : suspects) {
            if (!ids.add(suspect.suspectId())) {
                throw new IllegalArgumentException("Suspect présent deux fois : " + suspect.suspectId());
            }
        }
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " est obligatoire.");
        }
    }
}
