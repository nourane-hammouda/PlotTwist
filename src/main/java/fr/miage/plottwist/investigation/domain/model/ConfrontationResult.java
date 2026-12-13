package fr.miage.plottwist.investigation.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record ConfrontationResult(
        Confrontation confrontation,
        EvidenceAssessment assessment,
        List<ConfrontationEvent> events,
        BigDecimal composureChange,
        int playerScoreChange,
        Optional<String> revealedSecretTitle,
        Optional<String> revealedSecretDescription,
        Optional<String> nextParticipantId
) {
    public ConfrontationResult {
        Objects.requireNonNull(confrontation, "confrontation is required");
        Objects.requireNonNull(assessment, "assessment is required");
        Objects.requireNonNull(events, "events are required");
        Objects.requireNonNull(composureChange, "composureChange is required");
        Objects.requireNonNull(revealedSecretTitle, "revealedSecretTitle is required");
        Objects.requireNonNull(revealedSecretDescription, "revealedSecretDescription is required");
        Objects.requireNonNull(nextParticipantId, "nextParticipantId is required");
        events = List.copyOf(events);
    }
}
