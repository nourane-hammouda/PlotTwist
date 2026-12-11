package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidConfrontationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public record Confrontation(
        ConfrontationProfile profile,
        ConfrontationVersion principalVersion,
        ConfrontationSecret secret,
        ConfrontationState state,
        Optional<ConfrontationVersion> activeVersion,
        Optional<ConfrontationVersion> lastVersion,
        BigDecimal composure,
        List<ConfrontationEvidence> evidence,
        int offTopicCount,
        int playerScore,
        Optional<String> revealedSecretTitle,
        Optional<String> revealedSecretDescription,
        Optional<String> nextParticipantId,
        LocalDate referenceDate,
        ZoneId timeZone
) {
    /** Date de référence de #AF42 (spec F8 §3), utilisée quand aucune date n'est fournie. */
    public static final LocalDate DEFAULT_REFERENCE_DATE = LocalDate.of(2026, 11, 24);
    /** Fuseau de l'enquête (spec F8 §3), utilisé quand aucun fuseau n'est fourni. */
    public static final ZoneId DEFAULT_TIME_ZONE = ZoneId.of("Europe/Paris");

    public Confrontation(
            ConfrontationProfile profile,
            ConfrontationVersion principalVersion,
            ConfrontationSecret secret,
            ConfrontationState state,
            Optional<ConfrontationVersion> activeVersion,
            Optional<ConfrontationVersion> lastVersion,
            BigDecimal composure,
            List<ConfrontationEvidence> evidence,
            int offTopicCount,
            int playerScore,
            Optional<String> revealedSecretTitle,
            Optional<String> revealedSecretDescription,
            Optional<String> nextParticipantId) {
        this(profile, principalVersion, secret, state, activeVersion, lastVersion, composure, evidence,
                offTopicCount, playerScore, revealedSecretTitle, revealedSecretDescription, nextParticipantId,
                DEFAULT_REFERENCE_DATE, DEFAULT_TIME_ZONE);
    }

    public Confrontation {
        Objects.requireNonNull(referenceDate, "referenceDate is required");
        Objects.requireNonNull(timeZone, "timeZone is required");
        Objects.requireNonNull(profile, "profile is required");
        Objects.requireNonNull(principalVersion, "principalVersion is required");
        Objects.requireNonNull(secret, "secret is required");
        Objects.requireNonNull(state, "state is required");
        Objects.requireNonNull(activeVersion, "activeVersion is required");
        Objects.requireNonNull(lastVersion, "lastVersion is required");
        Objects.requireNonNull(composure, "composure is required");
        Objects.requireNonNull(evidence, "evidence is required");
        Objects.requireNonNull(revealedSecretTitle, "revealedSecretTitle is required");
        Objects.requireNonNull(revealedSecretDescription, "revealedSecretDescription is required");
        Objects.requireNonNull(nextParticipantId, "nextParticipantId is required");

        if (!profile.suspectId().equals(principalVersion.suspectId())) {
            throw new InvalidConfrontationException("principal version must belong to the profile suspect");
        }
        if (!secret.participants().contains(profile.suspectId())) {
            throw new InvalidConfrontationException("the profile suspect must participate in the secret");
        }
        if (profile.innocentOfMurder() != secret.innocenteDuMeurtre()) {
            throw new InvalidConfrontationException("profile and secret must agree on murder innocence");
        }
        if (activeVersion.filter(version -> !version.suspectId().equals(profile.suspectId())).isPresent()) {
            throw new InvalidConfrontationException("active version must belong to the profile suspect");
        }
        if (lastVersion.filter(version -> !version.suspectId().equals(profile.suspectId())).isPresent()) {
            throw new InvalidConfrontationException("last version must belong to the profile suspect");
        }
        if (composure.signum() < 0 || offTopicCount < 0) {
            throw new InvalidConfrontationException("composure and off-topic count must not be negative");
        }
        evidence = List.copyOf(evidence);
        Set<UUID> evidenceIds = new HashSet<>();
        if (evidence.stream().anyMatch(item -> !evidenceIds.add(item.trace().id()))) {
            throw new InvalidConfrontationException("a trace may only be used once per confrontation");
        }
    }

    public boolean versionsExhausted() {
        return activeVersion.isEmpty();
    }

    public boolean isTerminal() {
        return state == ConfrontationState.AVEU_COMPLET || state == ConfrontationState.FERME;
    }
}
