package fr.miage.plottwist.investigation.domain.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record SecondaryPlot(
        UUID id,
        String seed,
        LieMotif motif,
        UUID initiatorId,
        UUID targetId,
        String title,
        String description,
        List<UUID> suspectPath) {

    public SecondaryPlot {
        Objects.requireNonNull(id, "id is required");
        requireText(seed, "seed", 16);
        Objects.requireNonNull(motif, "motif is required");
        Objects.requireNonNull(initiatorId, "initiatorId is required");
        Objects.requireNonNull(targetId, "targetId is required");
        requireText(title, "title", 160);
        requireText(description, "description", 2000);
        List<UUID> path = new ArrayList<>(Objects.requireNonNull(suspectPath, "suspectPath is required"));
        if (path.contains(null)) {
            throw new IllegalArgumentException("The suspect path cannot contain null identifiers");
        }
        if (new HashSet<>(path).size() != path.size()) {
            throw new IllegalArgumentException("The suspect path cannot contain repeated suspects");
        }
        if (path.size() < 2) {
            throw new IllegalArgumentException("A secondary plot path must contain at least two suspects");
        }
        suspectPath = List.copyOf(path);
        if (!suspectPath.getFirst().equals(initiatorId) || !suspectPath.getLast().equals(targetId)) {
            throw new IllegalArgumentException("The initiator and target must delimit the suspect path");
        }
    }

    private static void requireText(String value, String field, int maxLength) {
        Objects.requireNonNull(value, field + " is required");
        if (value.isBlank() || value.length() > maxLength) {
            throw new IllegalArgumentException(field + " must be non-blank and at most " + maxLength + " characters");
        }
    }
}
