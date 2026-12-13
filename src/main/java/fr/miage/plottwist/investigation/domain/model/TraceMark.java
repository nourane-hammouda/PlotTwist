package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;

/** Fait matériel (trace F3) situé dans un lieu, avec sa tolérance horaire. */
public record TraceMark(PlaceId place, TimeInterval interval, String label) {

    public TraceMark {
        Objects.requireNonNull(place, "place is required");
        Objects.requireNonNull(interval, "interval is required");
        Objects.requireNonNull(label, "label is required");
    }
}
