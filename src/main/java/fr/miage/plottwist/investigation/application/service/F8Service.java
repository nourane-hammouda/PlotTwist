package fr.miage.plottwist.investigation.application.service;

import fr.miage.plottwist.investigation.application.port.in.F8UseCases;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository.F4DeclarationRecord;
import fr.miage.plottwist.investigation.application.port.out.F8FixtureSource;
import fr.miage.plottwist.investigation.application.port.out.SecretSource;
import fr.miage.plottwist.investigation.domain.algo.ConfrontationEngine;
import fr.miage.plottwist.investigation.domain.exception.F8ResourceNotFoundException;
import fr.miage.plottwist.investigation.domain.model.Confrontation;
import fr.miage.plottwist.investigation.domain.model.ConfrontationEvent;
import fr.miage.plottwist.investigation.domain.model.ConfrontationResult;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecret;
import fr.miage.plottwist.investigation.domain.model.ConfrontationTrace;
import fr.miage.plottwist.investigation.domain.model.ConfrontationVersion;
import fr.miage.plottwist.investigation.domain.model.Declaration;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class F8Service implements F8UseCases {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final F4DeclarationRepository declarations;
    private final F8FixtureSource fixture;
    private final SecretSource secrets;
    private final String seed;
    private final LocalDate referenceDate;
    private final ZoneId timeZone;
    private Map<String, String> suspectNames = Map.of();
    private Map<String, String> locationNames = Map.of();
    private Map<String, Confrontation> confrontations = Map.of();
    private List<JournalEntryView> journal = new ArrayList<>();
    private long journalSequence;
    private boolean initialized;

    public F8Service(
            F4DeclarationRepository declarations,
            F8FixtureSource fixture,
            SecretSource secrets,
            String seed,
            LocalDate referenceDate,
            ZoneId timeZone) {
        this.declarations = Objects.requireNonNull(declarations, "declarations is required");
        this.fixture = Objects.requireNonNull(fixture, "fixture is required");
        this.secrets = Objects.requireNonNull(secrets, "secrets is required");
        this.seed = Objects.requireNonNull(seed, "seed is required");
        this.referenceDate = Objects.requireNonNull(referenceDate, "referenceDate is required");
        this.timeZone = Objects.requireNonNull(timeZone, "timeZone is required");
    }

    @Override
    public synchronized List<SuspectView> findSuspects() {
        ensureInitialized();
        return confrontations.values().stream()
                .map(this::toSuspectView)
                .toList();
    }

    @Override
    public synchronized List<TraceView> findTraces() {
        return fixture.findTracesBySeed(seed).stream()
                .map(evidence -> new TraceView(
                        evidence.trace().id(),
                        evidence.suspectId(),
                        evidence.trace().type(),
                        evidence.trace().timestamp(),
                        evidence.trace().source(),
                        evidence.trace().linkedFact(),
                        evidence.trace().locationId(),
                        locationName(evidence.trace().locationId())))
                .toList();
    }

    @Override
    public synchronized ConfrontationResponse confront(String suspectId, UUID traceId) {
        ensureInitialized();
        Confrontation confrontation = confrontations.get(suspectId);
        if (confrontation == null) {
            throw new F8ResourceNotFoundException("Suspect confrontable introuvable : " + suspectId);
        }

        ConfrontationTrace evidence = fixture.findTracesBySeed(seed).stream()
                .filter(candidate -> candidate.trace().id().equals(traceId))
                .findFirst()
                .orElseThrow(() -> new F8ResourceNotFoundException("Trace F8 introuvable : " + traceId));
        BigDecimal composureBefore = confrontation.composure();
        ConfrontationResult result = ConfrontationEngine.applyEvidence(confrontation, evidence);
        Confrontation updated = result.confrontation();
        confrontations.put(suspectId, updated);
        String reply = replyFor(result);
        journal.add(new JournalEntryView(
                ++journalSequence,
                evidence.trace().id().toString(),
                evidence.trace().source(),
                evidence.trace().type(),
                evidence.trace().timestamp(),
                suspectId,
                suspectNames.getOrDefault(suspectId, suspectId),
                result.assessment(),
                reply,
                updated.state(),
                composureBefore,
                updated.composure(),
                result.composureChange()));
        String nextParticipantId = updated.nextParticipantId().orElse(null);

        return new ConfrontationResponse(
                suspectId,
                updated.state(),
                updated.composure(),
                reply,
                updated.activeVersion().map(ConfrontationVersion::id).orElse(null),
                updated.lastVersion().map(ConfrontationVersion::id).orElse(null),
                activeVersionView(updated),
                lastVersionView(updated),
                updated.versionsExhausted(),
                result.assessment(),
                result.events(),
                revealedSecretView(updated),
                nextParticipantId,
                nextParticipantId == null ? null : suspectNames.get(nextParticipantId),
                result.playerScoreChange());
    }

    @Override
    public synchronized ResetView reset() {
        rebuildConfrontations();
        return new ResetView(true, confrontations.size());
    }

    private void rebuildConfrontations() {
        List<F4DeclarationRecord> records = declarations.findBySeed(seed);
        Map<String, List<F4DeclarationRecord>> recordsBySuspect = records.stream()
                .collect(Collectors.groupingBy(
                        F4DeclarationRecord::suspectId,
                        LinkedHashMap::new,
                        Collectors.toList()));
        Map<String, String> newSuspectNames = records.stream()
                .collect(Collectors.toMap(
                        F4DeclarationRecord::suspectId,
                        F4DeclarationRecord::suspectName,
                        (first, ignored) -> first,
                        LinkedHashMap::new));
        Map<String, String> newLocationNames = records.stream()
                .collect(Collectors.toMap(
                        F4DeclarationRecord::placeId,
                        F4DeclarationRecord::placeName,
                        (first, ignored) -> first,
                        LinkedHashMap::new));
        Map<String, Confrontation> newConfrontations = new LinkedHashMap<>();

        fixture.findProfilesBySeed(seed).forEach(profile -> {
            List<F4DeclarationRecord> suspectRecords = recordsBySuspect.get(profile.suspectId());
            if (suspectRecords == null || suspectRecords.isEmpty()) {
                throw new IllegalStateException(
                        "Aucune déclaration F4 pour le suspect confrontable " + profile.suspectId());
            }

            List<Declaration> mainDeclarations = suspectRecords.stream()
                    .map(F4DeclarationRecord::toDomain)
                    .toList();
            ConfrontationVersion mainVersion = new ConfrontationVersion("principal", mainDeclarations);
            ConfrontationSecret secret = secrets.findBySeedAndSuspectId(seed, profile.suspectId())
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Aucun secret F8 pour le suspect " + profile.suspectId()));
            newConfrontations.put(
                    profile.suspectId(),
                    ConfrontationEngine.start(profile, mainVersion, secret, referenceDate, timeZone));
        });

        suspectNames = Map.copyOf(newSuspectNames);
        locationNames = Map.copyOf(newLocationNames);
        confrontations = newConfrontations;
        journal = new ArrayList<>();
        journalSequence = 0;
        initialized = true;
    }

    private void ensureInitialized() {
        if (!initialized) {
            rebuildConfrontations();
        }
    }

    private SuspectView toSuspectView(Confrontation confrontation) {
        String suspectId = confrontation.profile().suspectId();
        String nextParticipantId = confrontation.nextParticipantId().orElse(null);
        return new SuspectView(
                suspectId,
                suspectNames.getOrDefault(suspectId, suspectId),
                confrontation.state(),
                confrontation.composure(),
                confrontation.profile().initialComposure(),
                confrontation.activeVersion().map(ConfrontationVersion::id).orElse(null),
                confrontation.lastVersion().map(ConfrontationVersion::id).orElse(null),
                activeVersionView(confrontation),
                lastVersionView(confrontation),
                confrontation.versionsExhausted(),
                confrontation.evidence().stream()
                        .map(evidence -> evidence.trace().id().toString())
                        .toList(),
                revealedSecretView(confrontation),
                nextParticipantId,
                nextParticipantId == null ? null : suspectNames.get(nextParticipantId),
                journal.stream()
                        .filter(entry -> entry.suspectId().equals(suspectId))
                        .sorted((first, second) -> Long.compare(second.sequence(), first.sequence()))
                        .toList());
    }

    private List<DeclarationView> activeVersionView(Confrontation confrontation) {
        return confrontation.activeVersion()
                .map(version -> versionView(confrontation, version))
                .orElseGet(List::of);
    }

    private List<DeclarationView> lastVersionView(Confrontation confrontation) {
        return confrontation.lastVersion()
                .map(version -> versionView(confrontation, version))
                .orElseGet(List::of);
    }

    private List<DeclarationView> versionView(Confrontation confrontation, ConfrontationVersion version) {
        return version.declarations().stream()
                .map(declaration -> new DeclarationView(
                        declaration.placeId(),
                        locationName(declaration.placeId()),
                        declaration.startTime().format(TIME_FORMAT),
                        declaration.endTime().format(TIME_FORMAT),
                        ConfrontationEngine.isContradicted(confrontation, declaration)))
                .toList();
    }

    private SecretView revealedSecretView(Confrontation confrontation) {
        return confrontation.revealedSecretTitle()
                .map(title -> new SecretView(
                        confrontation.secret().type(),
                        title,
                        confrontation.revealedSecretDescription().orElse(null),
                        confrontation.secret().provisional(),
                        confrontation.secret().participants().stream()
                                .map(participantId -> suspectNames.getOrDefault(participantId, participantId))
                                .toList(),
                        confrontation.secret().innocenteDuMeurtre()))
                .orElse(null);
    }

    private String locationName(String locationId) {
        if (locationId == null) {
            return null;
        }
        return Optional.ofNullable(fixture.findLocationNameBySeedAndId(seed, locationId))
                .orElseGet(() -> locationNames.getOrDefault(locationId, locationId));
    }

    private String replyFor(ConfrontationResult result) {
        List<ConfrontationEvent> events = result.events();
        if (events.contains(ConfrontationEvent.DUPLICATE_EVIDENCE)) {
            return "Vous m'avez déjà présenté cette preuve.";
        }
        if (events.contains(ConfrontationEvent.TERMINAL_STATE)) {
            return "Cette confrontation est terminée.";
        }
        if (events.contains(ConfrontationEvent.CLOSED)) {
            return "Je n'ai plus rien à dire.";
        }
        if (events.contains(ConfrontationEvent.FULL_CONFESSION)) {
            return "Je vais tout vous raconter. Je ne peux plus le nier.";
        }
        if (events.contains(ConfrontationEvent.PARTIAL_CONFESSION)) {
            return "D'accord... je vais vous dire une partie de la vérité.";
        }
        if (events.contains(ConfrontationEvent.INDIGNATION)) {
            return "C'est absurde. Vous m'accusez à tort !";
        }
        if (events.contains(ConfrontationEvent.NO_MORE_TO_SAY)) {
            return "Je n'ai plus rien à dire.";
        }
        if (events.contains(ConfrontationEvent.VERSION_CHANGED)) {
            return "Vous avez raison, je n'étais pas à cet endroit. Voici ce qui s'est passé.";
        }
        return switch (result.assessment()) {
            case COMPATIBLE -> "Et alors ? Cela ne change rien à ce que je vous ai dit.";
            case OFF_TOPIC -> "Cette trace ne prouve rien sur mes déplacements.";
            case CONTRADICTION -> "Je ne vois pas ce que cette trace prouve.";
            case DUPLICATE -> "Vous m'avez déjà présenté cette preuve.";
            case TERMINAL -> "Cette confrontation est terminée.";
        };
    }
}
