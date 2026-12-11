package fr.miage.plottwist.investigation.domain.model;

import java.time.Instant;
import java.util.Objects;

/** Intervalle de temps [start, end), avec start strictement avant end. */
public record TimeInterval(Instant start, Instant end) {

    public TimeInterval {
        Objects.requireNonNull(start, "start is required");
        Objects.requireNonNull(end, "end is required");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("start must be before end");
        }
    }
}