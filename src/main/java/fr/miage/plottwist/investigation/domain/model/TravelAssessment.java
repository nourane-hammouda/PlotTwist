package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;
import java.util.Optional;

public record TravelAssessment(
        LocationClaim from,
        LocationClaim to,
        Optional<SpatialRoute> route,
        double availableSeconds,
        double minimumTravelSeconds,
        boolean feasible) {

    public TravelAssessment {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        Objects.requireNonNull(route, "route must not be null");
        if (!Double.isFinite(availableSeconds)) {
            throw new IllegalArgumentException("availableSeconds must be finite");
        }
        if (!Double.isFinite(minimumTravelSeconds) || minimumTravelSeconds < 0) {
            throw new IllegalArgumentException("minimumTravelSeconds must be finite and non-negative");
        }
        if (feasible && route.isEmpty()) {
            throw new IllegalArgumentException("A feasible trip must have a route");
        }
    }
}
