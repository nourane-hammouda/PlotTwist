package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;
import java.util.UUID;

/** Déclaration d'un suspect : où, quand, et s'il se dit seul. */
public record Claim(UUID suspectId, PlaceId place, TimeInterval interval, boolean alone, String label) {

    public Claim {
        Objects.requireNonNull(suspectId, "suspectId is required");
        Objects.requireNonNull(place, "place is required");
        Objects.requireNonNull(interval, "interval is required");
        Objects.requireNonNull(label, "label is required");
    }
}
