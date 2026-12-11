package fr.miage.plottwist.investigation.domain.algo;

import fr.miage.plottwist.investigation.domain.model.Confrontation;
import fr.miage.plottwist.investigation.domain.model.ConfrontationEvent;
import fr.miage.plottwist.investigation.domain.model.ConfrontationEvidence;
import fr.miage.plottwist.investigation.domain.model.ConfrontationProfile;
import fr.miage.plottwist.investigation.domain.model.ConfrontationResult;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecret;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecretType;
import fr.miage.plottwist.investigation.domain.model.ConfrontationTrace;
import fr.miage.plottwist.investigation.domain.model.ConfrontationState;
import fr.miage.plottwist.investigation.domain.model.ConfrontationVersion;
import fr.miage.plottwist.investigation.domain.model.Declaration;
import fr.miage.plottwist.investigation.domain.model.EvidenceAssessment;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ConfrontationEngine {
    private static final BigDecimal TWO = BigDecimal.valueOf(2);
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private ConfrontationEngine() {
    }

    public static Confrontation start(
            ConfrontationProfile profile,
            ConfrontationVersion principalVersion,
            ConfrontationSecret secret
    ) {
        return start(
                profile,
                principalVersion,
                secret,
                Confrontation.DEFAULT_REFERENCE_DATE,
                Confrontation.DEFAULT_TIME_ZONE);
    }

    public static Confrontation start(
            ConfrontationProfile profile,
            ConfrontationVersion principalVersion,
            ConfrontationSecret secret,
            LocalDate referenceDate,
            ZoneId timeZone
    ) {
        Objects.requireNonNull(profile, "profile is required");
        Objects.requireNonNull(principalVersion, "principalVersion is required");
        Objects.requireNonNull(secret, "secret is required");
        Objects.requireNonNull(referenceDate, "referenceDate is required");
        Objects.requireNonNull(timeZone, "timeZone is required");

        return new Confrontation(
                profile,
                principalVersion,
                secret,
                ConfrontationState.ASSURE,
                Optional.of(principalVersion),
                Optional.empty(),
                profile.initialComposure(),
                List.of(),
                0,
                0,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                referenceDate,
                timeZone
        );
    }

    public static ConfrontationResult applyEvidence(Confrontation confrontation, Trace trace) {
        Objects.requireNonNull(confrontation, "confrontation is required");
        Objects.requireNonNull(trace, "trace is required");
        return applyEvidence(
                confrontation,
                new ConfrontationTrace(trace, confrontation.profile().suspectId()));
    }

    public static ConfrontationResult applyEvidence(
            Confrontation confrontation,
            ConfrontationTrace confrontationTrace) {
        Objects.requireNonNull(confrontation, "confrontation is required");
        Objects.requireNonNull(confrontationTrace, "evidence is required");
        Trace trace = confrontationTrace.trace();

        if (confrontation.isTerminal()) {
            return unchanged(confrontation, EvidenceAssessment.TERMINAL, ConfrontationEvent.TERMINAL_STATE);
        }
        if (confrontation.evidence().stream().anyMatch(item -> item.trace().id().equals(trace.id()))) {
            return unchanged(confrontation, EvidenceAssessment.DUPLICATE, ConfrontationEvent.DUPLICATE_EVIDENCE);
        }

        EvidenceAssessment assessment = assess(confrontation, confrontationTrace);
        BigDecimal baseChange = baseComposureChange(confrontation, trace, assessment);
        BigDecimal change = isRepeatedType(confrontation, trace.type())
                ? baseChange.divide(TWO)
                : baseChange;
        BigDecimal newComposure = confrontation.composure().add(change)
                .max(ZERO)
                .min(confrontation.profile().initialComposure());
        BigDecimal appliedChange = newComposure.subtract(confrontation.composure());

        int newOffTopicCount = confrontation.offTopicCount()
                + (assessment == EvidenceAssessment.OFF_TOPIC ? 1 : 0);
        List<ConfrontationEvidence> evidence = new ArrayList<>(confrontation.evidence());
        evidence.add(new ConfrontationEvidence(trace, assessment));

        Optional<ConfrontationVersion> activeVersion = confrontation.activeVersion();
        Optional<ConfrontationVersion> lastVersion = confrontation.lastVersion();
        ConfrontationState state = confrontation.state();
        int scoreChange = 0;
        List<ConfrontationEvent> events = new ArrayList<>();
        boolean strongProof = false;

        if (assessment == EvidenceAssessment.CONTRADICTION) {
            if (state == ConfrontationState.ASSURE) {
                state = ConfrontationState.SUR_LA_DEFENSIVE;
            }

            if (activeVersion.isPresent()) {
                ConfrontationVersion previousVersion = activeVersion.orElseThrow();
                activeVersion = Optional.ofNullable(firstCompatibleFallback(confrontation, evidence));
                if (activeVersion.isEmpty()) {
                    lastVersion = Optional.of(previousVersion);
                    events.add(ConfrontationEvent.VERSION_EXHAUSTED);
                    strongProof = true;
                } else if (!activeVersion.orElseThrow().equals(previousVersion)) {
                    lastVersion = Optional.of(previousVersion);
                    events.add(ConfrontationEvent.VERSION_CHANGED);
                }
            } else {
                strongProof = contradictsAllVersionsAt(confrontation, trace);
            }
        } else if (assessment == EvidenceAssessment.OFF_TOPIC
                && state == ConfrontationState.ASSURE
                && confrontation.profile().offTopicEffect().signum() < 0) {
            state = ConfrontationState.SUR_LA_DEFENSIVE;
        }

        ConfrontationSecret secret = confrontation.secret();
        boolean innocentOfMurder = secret.type() == ConfrontationSecretType.MEURTRE
                && secret.innocenteDuMeurtre();
        if (assessment == EvidenceAssessment.CONTRADICTION && innocentOfMurder) {
            scoreChange = -1;
            events.add(ConfrontationEvent.INDIGNATION);
        }

        Optional<String> revealedTitle = confrontation.revealedSecretTitle();
        Optional<String> revealedDescription = confrontation.revealedSecretDescription();
        Optional<String> nextParticipant = confrontation.nextParticipantId();

        if (assessment == EvidenceAssessment.OFF_TOPIC
                && newOffTopicCount >= confrontation.profile().offTopicClosureThreshold()) {
            state = ConfrontationState.FERME;
            events.add(ConfrontationEvent.CLOSED);
        } else if (!innocentOfMurder
                && assessment == EvidenceAssessment.CONTRADICTION
                && confrontation.state() == ConfrontationState.AVEU_PARTIEL
                && strongProof) {
            state = ConfrontationState.AVEU_COMPLET;
            revealedTitle = Optional.of(secret.title());
            revealedDescription = Optional.of(secret.description());
            nextParticipant = nextParticipant(confrontation);
            events.add(ConfrontationEvent.FULL_CONFESSION);
        } else if (!innocentOfMurder
                && assessment == EvidenceAssessment.CONTRADICTION
                && state == ConfrontationState.SUR_LA_DEFENSIVE
                && newComposure.compareTo(confrontation.profile().partialConfessionThreshold()) <= 0) {
            state = ConfrontationState.AVEU_PARTIEL;
            revealedTitle = Optional.of(secret.title());
            nextParticipant = nextParticipant(confrontation);
            events.add(ConfrontationEvent.PARTIAL_CONFESSION);
        } else if (assessment == EvidenceAssessment.CONTRADICTION
                && activeVersion.isEmpty()
                && state == ConfrontationState.SUR_LA_DEFENSIVE
                && newComposure.compareTo(confrontation.profile().partialConfessionThreshold()) > 0) {
            events.add(ConfrontationEvent.NO_MORE_TO_SAY);
        }

        Confrontation updated = new Confrontation(
                confrontation.profile(),
                confrontation.principalVersion(),
                secret,
                state,
                activeVersion,
                lastVersion,
                newComposure,
                evidence,
                newOffTopicCount,
                confrontation.playerScore() + scoreChange,
                revealedTitle,
                revealedDescription,
                nextParticipant,
                confrontation.referenceDate(),
                confrontation.timeZone()
        );

        return new ConfrontationResult(
                updated,
                assessment,
                events,
                appliedChange,
                scoreChange,
                newlyRevealedTitle(confrontation, revealedTitle),
                newlyRevealedDescription(confrontation, revealedDescription),
                newlyRevealedNextParticipant(confrontation, nextParticipant)
        );
    }

    private static EvidenceAssessment assess(Confrontation confrontation, ConfrontationTrace evidence) {
        if (!confrontation.profile().suspectId().equals(evidence.suspectId())) {
            return EvidenceAssessment.OFF_TOPIC;
        }
        Trace trace = evidence.trace();
        if (trace.locationId() == null) {
            return EvidenceAssessment.OFF_TOPIC;
        }

        List<ConfrontationVersion> versions = confrontation.activeVersion()
                .map(List::of)
                .orElseGet(() -> allVersions(confrontation));
        List<String> locationsAtTime = locationsAt(confrontation, versions, trace);
        if (locationsAtTime.isEmpty()) {
            return EvidenceAssessment.OFF_TOPIC;
        }
        return locationsAtTime.stream().anyMatch(locationId -> !locationId.equals(trace.locationId()))
                ? EvidenceAssessment.CONTRADICTION
                : EvidenceAssessment.COMPATIBLE;
    }

    public static boolean isContradicted(Confrontation confrontation, Declaration declaration) {
        Objects.requireNonNull(confrontation, "confrontation is required");
        Objects.requireNonNull(declaration, "declaration is required");
        return confrontation.evidence().stream()
                .filter(evidence -> evidence.assessment() == EvidenceAssessment.CONTRADICTION)
                .anyMatch(evidence -> ConfrontationTimeConverter.contains(
                                declaration,
                                evidence.trace().timestamp(),
                                confrontation.referenceDate(),
                                confrontation.timeZone())
                        && !declaration.placeId().equals(evidence.trace().locationId()));
    }

    private static BigDecimal baseComposureChange(
            Confrontation confrontation,
            Trace trace,
            EvidenceAssessment assessment
    ) {
        return switch (assessment) {
            case COMPATIBLE -> ONE;
            case CONTRADICTION -> confrontation.profile().traceTypeMultipliers()
                    .get(trace.type())
                    .negate();
            case OFF_TOPIC -> confrontation.profile().offTopicEffect();
            case DUPLICATE, TERMINAL -> ZERO;
        };
    }

    private static boolean isRepeatedType(Confrontation confrontation, TraceType type) {
        List<ConfrontationEvidence> evidence = confrontation.evidence();
        return !evidence.isEmpty() && evidence.getLast().trace().type() == type;
    }

    private static ConfrontationVersion firstCompatibleFallback(
            Confrontation confrontation,
            List<ConfrontationEvidence> evidence
    ) {
        return confrontation.profile().fallbackVersions().stream()
                .filter(version -> isCompatibleWithEvidence(confrontation, version, evidence))
                .findFirst()
                .orElse(null);
    }

    private static boolean isCompatibleWithEvidence(
            Confrontation confrontation,
            ConfrontationVersion version,
            List<ConfrontationEvidence> evidence
    ) {
        return evidence.stream()
                .filter(item -> item.assessment() != EvidenceAssessment.OFF_TOPIC)
                .allMatch(item -> locationsAt(confrontation, List.of(version), item.trace()).stream()
                        .noneMatch(locationId -> !locationId.equals(item.trace().locationId())));
    }

    private static List<String> locationsAt(
            Confrontation confrontation,
            List<ConfrontationVersion> versions,
            Trace trace) {
        return versions.stream()
                .flatMap(version -> version.declarations().stream())
                .filter(declaration -> ConfrontationTimeConverter.contains(
                        declaration,
                        trace.timestamp(),
                        confrontation.referenceDate(),
                        confrontation.timeZone()))
                .map(declaration -> declaration.placeId())
                .toList();
    }

    private static List<ConfrontationVersion> allVersions(Confrontation confrontation) {
        List<ConfrontationVersion> versions = new ArrayList<>();
        versions.add(confrontation.principalVersion());
        versions.addAll(confrontation.profile().fallbackVersions());
        return versions;
    }

    private static boolean contradictsAllVersionsAt(Confrontation confrontation, Trace trace) {
        List<String> locationsAtTime = locationsAt(confrontation, allVersions(confrontation), trace);
        return !locationsAtTime.isEmpty()
                && locationsAtTime.stream().allMatch(locationId -> !locationId.equals(trace.locationId()));
    }

    private static Optional<String> nextParticipant(Confrontation confrontation) {
        List<String> participants = confrontation.secret().participants();
        int currentIndex = participants.indexOf(confrontation.profile().suspectId());
        if (currentIndex < 0 || currentIndex + 1 >= participants.size()) {
            return Optional.empty();
        }
        return Optional.of(participants.get(currentIndex + 1));
    }

    private static Optional<String> newlyRevealedTitle(
            Confrontation previous,
            Optional<String> current
    ) {
        return previous.revealedSecretTitle().equals(current) ? Optional.empty() : current;
    }

    private static Optional<String> newlyRevealedDescription(
            Confrontation previous,
            Optional<String> current
    ) {
        return previous.revealedSecretDescription().equals(current) ? Optional.empty() : current;
    }

    private static Optional<String> newlyRevealedNextParticipant(
            Confrontation previous,
            Optional<String> current
    ) {
        return previous.nextParticipantId().equals(current) ? Optional.empty() : current;
    }

    private static ConfrontationResult unchanged(
            Confrontation confrontation,
            EvidenceAssessment assessment,
            ConfrontationEvent event
    ) {
        return new ConfrontationResult(
                confrontation,
                assessment,
                List.of(event),
                ZERO,
                0,
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
    }
}
