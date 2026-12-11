package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidConfrontationException;
import java.util.Objects;

public record ConfrontationTrace(Trace trace, String suspectId) {
    public ConfrontationTrace {
        Objects.requireNonNull(trace, "trace is required");
        if (suspectId == null || suspectId.isBlank()) {
            throw new InvalidConfrontationException("suspectId must not be blank");
        }
    }
}
