package fr.miage.plottwist.investigation.domain.model;

import java.time.LocalTime;
import java.util.Objects;

public record LocationClaim(
        String declarationId,
        String suspectId,
        String suspectName,
        PlaceId placeId,
        String placeName,
        LocalTime startTime,
        LocalTime endTime) {

    public LocationClaim {
        requireText(declarationId, "declarationId");
        requireText(suspectId, "suspectId");
        requireText(suspectName, "suspectName");
        Objects.requireNonNull(placeId, "placeId must not be null");
        requireText(placeName, "placeName");
        Objects.requireNonNull(startTime, "startTime must not be null");
        Objects.requireNonNull(endTime, "endTime must not be null");
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("startTime must be before endTime");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
