package fr.miage.plottwist.investigation.domain.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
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
        Objects.requireNonNull(seed, "seed is required");
        Objects.requireNonNull(motif, "motif is required");
        Objects.requireNonNull(initiatorId, "initiatorId is required");
        Objects.requireNonNull(targetId, "targetId is required");
        Objects.requireNonNull(title, "title is required");
        Objects.requireNonNull(description, "description is required");
        LinkedHashSet<UUID> uniquePath = new LinkedHashSet<>(
                Objects.requireNonNull(suspectPath, "suspectPath is required"));
        if (uniquePath.size() < 2) {
            throw new IllegalArgumentException("A secondary plot path must contain at least two suspects");
        }
        suspectPath = List.copyOf(new ArrayList<>(uniquePath));
        if (!suspectPath.getFirst().equals(initiatorId) || !suspectPath.getLast().equals(targetId)) {
            throw new IllegalArgumentException("The initiator and target must delimit the suspect path");
        }
    }
}
