package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;

/**
 * Pièce où se trouvait un suspect pendant la fenêtre d'une énigme.
 */
public record SuspectPosition(String suspectId, String suspectName, PlaceId placeId) {

    public SuspectPosition {
        if (suspectId == null || suspectId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du suspect est obligatoire.");
        }
        if (suspectName == null || suspectName.isBlank()) {
            throw new IllegalArgumentException("Le nom du suspect est obligatoire.");
        }
        Objects.requireNonNull(placeId, "La pièce du suspect est obligatoire.");
        suspectId = suspectId.strip();
        suspectName = suspectName.strip();
    }
}
