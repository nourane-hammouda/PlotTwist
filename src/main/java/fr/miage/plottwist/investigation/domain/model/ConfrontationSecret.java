package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidConfrontationException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public record ConfrontationSecret(
        ConfrontationSecretType type,
        String title,
        String description,
        List<String> participants,
        boolean innocenteDuMeurtre,
        boolean provisional
) {
    public ConfrontationSecret {
        Objects.requireNonNull(type, "type is required");
        Objects.requireNonNull(title, "title is required");
        Objects.requireNonNull(description, "description is required");
        Objects.requireNonNull(participants, "participants are required");
        if (title.isBlank() || description.isBlank()) {
            throw new InvalidConfrontationException("secret title and description must not be blank");
        }
        participants = List.copyOf(participants);
        if (participants.isEmpty()
                || participants.stream().anyMatch(participant -> participant == null || participant.isBlank())) {
            throw new InvalidConfrontationException("a secret requires non-blank participants");
        }
        if (new HashSet<>(participants).size() != participants.size()) {
            throw new InvalidConfrontationException("secret participants must be unique");
        }
    }
}
