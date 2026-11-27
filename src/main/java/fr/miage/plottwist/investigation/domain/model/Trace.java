package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidTraceException;

import java.time.Instant;
import java.util.UUID;

public record Trace(
        UUID id,
        UUID sessionId,
        TraceType type,
        Instant timestamp,
        String source,
        String linkedFact,
        String locationId) { // locationId est facultatif (peut etre null)

    public Trace {
        requirePresent(id, "id");
        requirePresent(sessionId, "sessionId");
        requirePresent(type, "type");
        requirePresent(timestamp, "timestamp");
        requireNotBlank(source, "source");
        requireNotBlank(linkedFact, "linkedFact");
        if (locationId != null && locationId.isBlank()) {
            throw new InvalidTraceException("locationId must be null or not blank");
        }
    }

    private static void requirePresent(Object value, String field) {
        if (value == null) {
            throw new InvalidTraceException(field + " is required");
        }
    }

    private static void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidTraceException(field + " is required and must not be blank");
        }
    }
}
