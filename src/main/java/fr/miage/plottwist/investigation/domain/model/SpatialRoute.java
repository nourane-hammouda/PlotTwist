package fr.miage.plottwist.investigation.domain.model;

import java.util.List;
import java.util.Objects;

public record SpatialRoute(List<Place> places, double distanceMetres) {
    public SpatialRoute {
        places = List.copyOf(Objects.requireNonNull(places, "places must not be null"));
        if (places.isEmpty()) {
            throw new IllegalArgumentException("A route must contain at least one place");
        }
        if (!Double.isFinite(distanceMetres) || distanceMetres < 0) {
            throw new IllegalArgumentException("Route distance must be finite and non-negative");
        }
    }
}
