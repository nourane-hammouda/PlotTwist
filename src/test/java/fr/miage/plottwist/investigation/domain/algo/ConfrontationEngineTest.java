package fr.miage.plottwist.investigation.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.plottwist.investigation.domain.model.Confrontation;
import fr.miage.plottwist.investigation.domain.model.ConfrontationEvent;
import fr.miage.plottwist.investigation.domain.model.ConfrontationProfile;
import fr.miage.plottwist.investigation.domain.model.ConfrontationResult;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecret;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecretType;
import fr.miage.plottwist.investigation.domain.model.ConfrontationState;
import fr.miage.plottwist.investigation.domain.model.ConfrontationTrace;
import fr.miage.plottwist.investigation.domain.model.ConfrontationVersion;
import fr.miage.plottwist.investigation.domain.model.Declaration;
import fr.miage.plottwist.investigation.domain.model.EvidenceAssessment;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ConfrontationEngineTest {
    private static final String ELOISE = "eloise";
    private static final String GABRIEL = "gabriel";
    private static final String LODGE = "loge-3";
    private static final String SCENE = "scene";

    @Test
    void acceptance1IncludesStartBoundaryAndSelectsFirstCompatibleFallback() {
        Confrontation confrontation = eloiseConfrontation();

        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("start", TraceType.ACCESS_BADGE, "2026-11-24T20:00:00Z", SCENE)
        );

        assertThat(result.assessment()).isEqualTo(EvidenceAssessment.CONTRADICTION);
        assertThat(result.confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("fallback-1");
        assertThat(result.confrontation().state()).isEqualTo(ConfrontationState.SUR_LA_DEFENSIVE);
    }

    @Test
    void acceptance2ExcludesEndBoundary() {
        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                eloiseConfrontation(),
                trace("end", TraceType.ACCESS_BADGE, "2026-11-24T20:30:00Z", SCENE)
        );

        assertThat(result.assessment()).isEqualTo(EvidenceAssessment.OFF_TOPIC);
        assertThat(result.confrontation().offTopicCount()).isEqualTo(1);
    }

    @Test
    void acceptance3TreatsMissingLocationAndMissingTimeSlotAsOffTopic() {
        Confrontation confrontation = eloiseConfrontation();

        ConfrontationResult noLocation = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("no-location", TraceType.PHYSICAL_TRACE, "2026-11-24T20:10:00Z", null)
        );
        ConfrontationResult noSlot = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("no-slot", TraceType.PHYSICAL_TRACE, "2026-11-24T19:00:00Z", SCENE)
        );

        assertThat(noLocation.assessment()).isEqualTo(EvidenceAssessment.OFF_TOPIC);
        assertThat(noSlot.assessment()).isEqualTo(EvidenceAssessment.OFF_TOPIC);
        assertThat(noLocation.confrontation().offTopicCount()).isEqualTo(1);
        assertThat(noSlot.confrontation().offTopicCount()).isEqualTo(1);
    }

    @Test
    void compatibleEvidenceNeverRaisesComposureAboveItsInitialMaximum() {
        Confrontation confrontation = eloiseConfrontation();
        ConfrontationResult first = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("compatible-1", TraceType.PHYSICAL_TRACE, "2026-11-24T20:10:00Z", LODGE)
        );
        ConfrontationResult repeated = ConfrontationEngine.applyEvidence(
                first.confrontation(),
                trace("compatible-2", TraceType.PHYSICAL_TRACE, "2026-11-24T20:11:00Z", LODGE)
        );

        assertThat(first.composureChange()).isEqualByComparingTo("0");
        assertThat(repeated.composureChange()).isEqualByComparingTo("0");
        assertThat(repeated.confrontation().composure()).isEqualByComparingTo("12");
        assertThat(repeated.confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("principal");
    }

    @Test
    void offTopicEvidenceCannotRaiseGabrielOrThomasAboveTheirProfileMaximum() {
        Confrontation gabriel = confrontation(
                "gabriel", List.of(), new BigDecimal("8"), new BigDecimal("3"), false,
                ConfrontationSecretType.CHANTAGE, BigDecimal.ONE, 4
        );
        Confrontation thomas = confrontation(
                "thomas", List.of(), new BigDecimal("6"), new BigDecimal("2"), false,
                ConfrontationSecretType.VOL, BigDecimal.ONE, 2
        );

        ConfrontationResult gabrielResult = ConfrontationEngine.applyEvidence(
                gabriel,
                trace("gabriel-off-topic", TraceType.ACCESS_BADGE, "2026-11-24T19:00:00Z", SCENE)
        );
        ConfrontationResult thomasResult = ConfrontationEngine.applyEvidence(
                thomas,
                trace("thomas-off-topic", TraceType.ACCESS_BADGE, "2026-11-24T19:00:00Z", SCENE)
        );

        assertThat(gabrielResult.confrontation().composure()).isEqualByComparingTo("8");
        assertThat(thomasResult.confrontation().composure()).isEqualByComparingTo("6");
    }

    @Test
    void evidenceAboutAnotherSuspectIsOffTopicAndCannotContradictOrChangeVersions() {
        ConfrontationTrace evidence = new ConfrontationTrace(
                trace("eloise-evidence-for-thomas", TraceType.ACCESS_BADGE,
                        "2026-11-24T20:12:00Z", SCENE),
                "thomas");

        ConfrontationResult result = ConfrontationEngine.applyEvidence(eloiseConfrontation(), evidence);

        assertThat(result.assessment()).isEqualTo(EvidenceAssessment.OFF_TOPIC);
        assertThat(result.confrontation().state()).isEqualTo(ConfrontationState.SUR_LA_DEFENSIVE);
        assertThat(result.confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("principal");
        assertThat(result.events()).doesNotContain(ConfrontationEvent.VERSION_CHANGED,
                ConfrontationEvent.VERSION_EXHAUSTED);
    }

    @Test
    void acceptance5SelectsFirstFallbackCompatibleWithAllEvidence() {
        ConfrontationResult first = ConfrontationEngine.applyEvidence(
                eloiseConfrontation(),
                trace("first", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        );
        ConfrontationResult second = ConfrontationEngine.applyEvidence(
                first.confrontation(),
                trace("second", TraceType.BROKEN_GLASS, "2026-11-24T20:16:00Z", SCENE)
        );
        ConfrontationResult third = ConfrontationEngine.applyEvidence(
                second.confrontation(),
                trace("third", TraceType.PHYSICAL_TRACE, "2026-11-24T20:24:00Z", LODGE)
        );

        assertThat(third.confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("fallback-2");
        assertThat(third.events()).contains(ConfrontationEvent.VERSION_CHANGED);
    }

    @Test
    void acceptance6ExhaustedVersionsWithHighComposureRequestStrongProof() {
        Confrontation confrontation = eloiseConfrontation();
        ConfrontationResult exhausted = null;
        for (Trace evidence : firstFourExampleTraces()) {
            exhausted = ConfrontationEngine.applyEvidence(confrontation, evidence);
            confrontation = exhausted.confrontation();
        }

        ConfrontationResult finalContradiction = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("strong-after-exhaustion", TraceType.BROKEN_GLASS, "2026-11-24T20:27:00Z", SCENE)
        );

        assertThat(confrontation.versionsExhausted()).isTrue();
        assertThat(confrontation.composure()).isGreaterThan(new BigDecimal("4"));
        assertThat(exhausted).isNotNull();
        assertThat(exhausted.events()).contains(ConfrontationEvent.NO_MORE_TO_SAY);
        assertThat(exhausted.confrontation().state()).isEqualTo(ConfrontationState.SUR_LA_DEFENSIVE);
        assertThat(finalContradiction.confrontation().state()).isEqualTo(ConfrontationState.AVEU_PARTIEL);
    }

    @Test
    void acceptance7InnocentSuspectNeverConfessesAndPlayerLosesOnePoint() {
        Confrontation confrontation = confrontation(
                ELOISE,
                List.of(),
                new BigDecimal("8"),
                new BigDecimal("3"),
                true,
                ConfrontationSecretType.MEURTRE
        );

        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("false-accusation", TraceType.BROKEN_GLASS, "2026-11-24T20:12:00Z", SCENE)
        );

        assertThat(result.events()).contains(ConfrontationEvent.INDIGNATION);
        assertThat(result.confrontation().state()).isEqualTo(ConfrontationState.SUR_LA_DEFENSIVE);
        assertThat(result.confrontation().playerScore()).isEqualTo(-1);
        assertThat(result.confrontation().state()).isNotIn(
                ConfrontationState.AVEU_PARTIEL,
                ConfrontationState.AVEU_COMPLET
        );
    }

    @Test
    void acceptance8SameEvidenceSequenceProducesIdenticalResults() {
        List<ConfrontationResult> firstRun = playExample();
        List<ConfrontationResult> secondRun = playExample();

        assertThat(secondRun).containsExactlyElementsOf(firstRun);
    }

    @Test
    void contradictoryEvidenceReducesComposureAndChangesVersion() {
        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                eloiseConfrontation(),
                trace("contradiction", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        );

        assertThat(result.assessment()).isEqualTo(EvidenceAssessment.CONTRADICTION);
        assertThat(result.composureChange()).isEqualByComparingTo("-2");
        assertThat(result.confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("fallback-1");
    }

    @Test
    void compatibleEvidenceDoesNotChangeTheActiveVersion() {
        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                eloiseConfrontation(),
                trace("compatible", TraceType.ACCESS_BADGE, "2026-11-24T20:10:00Z", LODGE)
        );

        assertThat(result.assessment()).isEqualTo(EvidenceAssessment.COMPATIBLE);
        assertThat(result.confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("principal");
        assertThat(result.composureChange()).isEqualByComparingTo("0");
    }

    @Test
    void offTopicEffectCanCauseStressOrAssurance() {
        Confrontation stressed = confrontation(
                ELOISE, List.of(), new BigDecimal("8"), new BigDecimal("3"), false,
                ConfrontationSecretType.MEURTRE, new BigDecimal("-1"), 3
        );
        Confrontation assured = confrontation(
                ELOISE, List.of(), new BigDecimal("8"), new BigDecimal("3"), false,
                ConfrontationSecretType.MEURTRE, BigDecimal.ONE, 3
        );
        assured = withComposure(assured, new BigDecimal("7"));

        ConfrontationResult stressResult = ConfrontationEngine.applyEvidence(
                stressed,
                trace("stress", TraceType.ACCESS_BADGE, "2026-11-24T19:00:00Z", SCENE)
        );
        ConfrontationResult assuranceResult = ConfrontationEngine.applyEvidence(
                assured,
                trace("assurance", TraceType.ACCESS_BADGE, "2026-11-24T19:00:00Z", SCENE)
        );

        assertThat(stressResult.composureChange()).isEqualByComparingTo("-1");
        assertThat(stressResult.confrontation().state()).isEqualTo(ConfrontationState.SUR_LA_DEFENSIVE);
        assertThat(assuranceResult.composureChange()).isEqualByComparingTo("1");
        assertThat(assuranceResult.confrontation().state()).isEqualTo(ConfrontationState.ASSURE);
    }

    @Test
    void sameTraceCannotBeUsedTwiceAgainstOneSuspectButCanBeUsedAgainstAnother() {
        Trace evidence = trace("once-per-suspect", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE);
        Confrontation first = ConfrontationEngine.applyEvidence(eloiseConfrontation(), evidence).confrontation();

        ConfrontationResult duplicate = ConfrontationEngine.applyEvidence(first, evidence);
        ConfrontationResult otherSuspect = ConfrontationEngine.applyEvidence(
                confrontation("gabriel", List.of(), new BigDecimal("8"), new BigDecimal("3"), false,
                        ConfrontationSecretType.MEURTRE),
                evidence
        );

        assertThat(duplicate.assessment()).isEqualTo(EvidenceAssessment.DUPLICATE);
        assertThat(duplicate.confrontation()).isEqualTo(first);
        assertThat(duplicate.events()).containsExactly(ConfrontationEvent.DUPLICATE_EVIDENCE);
        assertThat(otherSuspect.assessment()).isNotEqualTo(EvidenceAssessment.DUPLICATE);
    }

    @Test
    void closesAfterOffTopicThresholdAndIgnoresFurtherEvidence() {
        Confrontation confrontation = confrontation(
                ELOISE, List.of(), new BigDecimal("8"), new BigDecimal("3"), false,
                ConfrontationSecretType.MEURTRE, BigDecimal.ONE, 2
        );
        ConfrontationResult first = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("off-topic-1", TraceType.ACCESS_BADGE, "2026-11-24T19:00:00Z", SCENE)
        );
        ConfrontationResult closed = ConfrontationEngine.applyEvidence(
                first.confrontation(),
                trace("off-topic-2", TraceType.BROKEN_GLASS, "2026-11-24T19:01:00Z", SCENE)
        );
        ConfrontationResult afterClose = ConfrontationEngine.applyEvidence(
                closed.confrontation(),
                trace("after-close", TraceType.PHYSICAL_TRACE, "2026-11-24T20:12:00Z", SCENE)
        );

        assertThat(closed.confrontation().state()).isEqualTo(ConfrontationState.FERME);
        assertThat(closed.events()).contains(ConfrontationEvent.CLOSED);
        assertThat(afterClose.assessment()).isEqualTo(EvidenceAssessment.TERMINAL);
        assertThat(afterClose.confrontation()).isEqualTo(closed.confrontation());
    }

    @Test
    void transitionsFromAssuredToDefensiveOnFirstContradiction() {
        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                eloiseConfrontation(),
                trace("first-contradiction", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        );

        assertThat(result.confrontation().state()).isEqualTo(ConfrontationState.SUR_LA_DEFENSIVE);
    }

    @Test
    void transitionsFromDefensiveToPartialConfessionAtThreshold() {
        Confrontation confrontation = confrontation(
                ELOISE, List.of(), new BigDecimal("3"), new BigDecimal("2"), false,
                ConfrontationSecretType.MEURTRE
        );

        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("partial", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        );

        assertThat(result.confrontation().state()).isEqualTo(ConfrontationState.AVEU_PARTIEL);
        assertThat(result.revealedSecretTitle()).contains("Le meurtre de Victor Delatour");
    }

    @Test
    void transitionsFromPartialToCompleteOnAnotherStrongProof() {
        Confrontation confrontation = confrontation(
                ELOISE, List.of(), new BigDecimal("4"), new BigDecimal("2"), false,
                ConfrontationSecretType.MEURTRE
        );
        ConfrontationResult partial = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("partial-proof", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        );
        ConfrontationResult complete = ConfrontationEngine.applyEvidence(
                partial.confrontation(),
                trace("complete-proof", TraceType.PHYSICAL_TRACE, "2026-11-24T20:13:00Z", SCENE)
        );

        assertThat(partial.confrontation().state()).isEqualTo(ConfrontationState.AVEU_PARTIEL);
        assertThat(complete.confrontation().state()).isEqualTo(ConfrontationState.AVEU_COMPLET);
        assertThat(complete.revealedSecretDescription()).contains("Description du secret de test");
    }

    @Test
    void ignoresEvidenceAfterCompleteConfession() {
        Confrontation confrontation = confrontation(
                ELOISE, List.of(), new BigDecimal("4"), new BigDecimal("2"), false,
                ConfrontationSecretType.MEURTRE
        );
        ConfrontationResult partial = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("terminal-partial", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        );
        ConfrontationResult complete = ConfrontationEngine.applyEvidence(
                partial.confrontation(),
                trace("terminal-complete", TraceType.PHYSICAL_TRACE, "2026-11-24T20:13:00Z", SCENE)
        );
        ConfrontationResult afterConfession = ConfrontationEngine.applyEvidence(
                complete.confrontation(),
                trace("terminal-after", TraceType.BROKEN_GLASS, "2026-11-24T20:14:00Z", SCENE)
        );

        assertThat(complete.confrontation().state()).isEqualTo(ConfrontationState.AVEU_COMPLET);
        assertThat(afterConfession.assessment()).isEqualTo(EvidenceAssessment.TERMINAL);
        assertThat(afterConfession.confrontation()).isEqualTo(complete.confrontation());
    }

    @Test
    void innocentOfMurderCanConfessASecondarySecretInTheParticipantChain() {
        Confrontation confrontation = confrontation(
                ELOISE,
                List.of(),
                new BigDecimal("3"),
                new BigDecimal("2"),
                true,
                ConfrontationSecretType.CHANTAGE,
                new BigDecimal("-1"),
                3,
                List.of(ELOISE, "mina")
        );

        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                confrontation,
                trace("blackmail", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        );

        assertThat(result.confrontation().state()).isEqualTo(ConfrontationState.AVEU_PARTIEL);
        assertThat(result.nextParticipantId()).contains("mina");
        assertThat(result.events()).doesNotContain(ConfrontationEvent.INDIGNATION);
    }

    @Test
    void gabrielPointsToEloiseAsNextParticipantInTheftSecret() {
        Confrontation gabriel = confrontation(
                GABRIEL,
                List.of(),
                new BigDecimal("8"),
                new BigDecimal("7"),
                true,
                ConfrontationSecretType.VOL,
                BigDecimal.ONE,
                4,
                List.of(GABRIEL, ELOISE));

        ConfrontationResult result = ConfrontationEngine.applyEvidence(
                gabriel,
                new ConfrontationTrace(
                        trace("gabriel-scene-access", TraceType.ACCESS_BADGE,
                                "2026-11-24T20:12:00Z", SCENE),
                        GABRIEL));

        assertThat(result.confrontation().state()).isEqualTo(ConfrontationState.AVEU_PARTIEL);
        assertThat(result.revealedSecretTitle()).contains("Le vol caché");
        assertThat(result.nextParticipantId()).contains(ELOISE);
    }

    @Test
    void closesFromDefensiveAndPartialStatesAfterOffTopicThreshold() {
        Confrontation defensive = ConfrontationEngine.applyEvidence(
                confrontation(ELOISE, List.of(), new BigDecimal("8"), new BigDecimal("3"), false,
                        ConfrontationSecretType.MEURTRE, BigDecimal.ONE, 2),
                trace("defensive-first", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        ).confrontation();
        assertThat(defensive.state()).isEqualTo(ConfrontationState.SUR_LA_DEFENSIVE);
        defensive = ConfrontationEngine.applyEvidence(
                defensive,
                trace("defensive-off-topic", TraceType.PHYSICAL_TRACE, "2026-11-24T19:00:00Z", SCENE)
        ).confrontation();
        ConfrontationResult defensiveClose = ConfrontationEngine.applyEvidence(
                defensive,
                trace("defensive-second", TraceType.PHYSICAL_TRACE, "2026-11-24T19:01:00Z", SCENE)
        );

        Confrontation partial = ConfrontationEngine.applyEvidence(
                confrontation(ELOISE, List.of(), new BigDecimal("3"), new BigDecimal("2"), false,
                        ConfrontationSecretType.MEURTRE, BigDecimal.ONE, 2),
                trace("partial-start", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE)
        ).confrontation();
        ConfrontationResult partialClose = ConfrontationEngine.applyEvidence(
                partial,
                trace("partial-off-topic-1", TraceType.BROKEN_GLASS, "2026-11-24T19:00:00Z", SCENE)
        );
        partialClose = ConfrontationEngine.applyEvidence(
                partialClose.confrontation(),
                trace("partial-off-topic-2", TraceType.PHYSICAL_TRACE, "2026-11-24T19:01:00Z", SCENE)
        );

        assertThat(defensiveClose.confrontation().state()).isEqualTo(ConfrontationState.FERME);
        assertThat(partialClose.confrontation().state()).isEqualTo(ConfrontationState.FERME);
    }

    @Test
    void fullConfrontationScenarioReplaysAllSixSpecificationTurns() {
        List<ConfrontationResult> results = playExample();

        assertThat(results).hasSize(6);
        assertThat(results.get(0).confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("fallback-1");
        assertThat(results.get(1).composureChange()).isEqualByComparingTo("0.5");
        assertThat(results.get(2).confrontation().activeVersion()).get().extracting(ConfrontationVersion::id)
                .isEqualTo("fallback-2");
        assertThat(results.get(3).events()).contains(ConfrontationEvent.NO_MORE_TO_SAY);
        assertThat(results.get(4).confrontation().state()).isEqualTo(ConfrontationState.AVEU_PARTIEL);
        assertThat(results.get(4).revealedSecretTitle()).contains("Le vol caché");
        assertThat(results.get(5).confrontation().state()).isEqualTo(ConfrontationState.AVEU_COMPLET);
        assertThat(results.get(5).confrontation().composure()).isEqualByComparingTo("1.5");
    }

    private static List<ConfrontationResult> playExample() {
        Confrontation confrontation = eloiseConfrontation();
        List<ConfrontationResult> results = new ArrayList<>();
        for (Trace evidence : exampleTraces()) {
            ConfrontationResult result = ConfrontationEngine.applyEvidence(confrontation, evidence);
            results.add(result);
            confrontation = result.confrontation();
        }
        return List.copyOf(results);
    }

    private static List<Trace> firstFourExampleTraces() {
        return exampleTraces().subList(0, 4);
    }

    private static List<Trace> exampleTraces() {
        return List.of(
                trace("example-1", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z", SCENE),
                trace("example-2", TraceType.ACCESS_BADGE, "2026-11-24T20:16:00Z", SCENE),
                trace("example-3", TraceType.PHYSICAL_TRACE, "2026-11-24T20:24:00Z", LODGE),
                trace("example-4", TraceType.ACCESS_BADGE, "2026-11-24T20:26:00Z", SCENE),
                trace("example-5", TraceType.BROKEN_GLASS, "2026-11-24T20:27:00Z", SCENE),
                trace("example-6", TraceType.PHYSICAL_TRACE, "2026-11-24T20:28:00Z", SCENE)
        );
    }

    private static Confrontation eloiseConfrontation() {
        ConfrontationVersion fallbackOne = version(
                "fallback-1",
                declaration(ELOISE, SCENE, "21:00", "21:20"),
                declaration(ELOISE, "foyer", "21:20", "21:30")
        );
        ConfrontationVersion fallbackTwo = version(
                "fallback-2",
                declaration(ELOISE, SCENE, "21:00", "21:20"),
                declaration(ELOISE, LODGE, "21:20", "21:30")
        );
        return confrontation(
                ELOISE,
                List.of(fallbackOne, fallbackTwo),
                new BigDecimal("12"),
                new BigDecimal("4"),
                true,
                ConfrontationSecretType.VOL,
                new BigDecimal("-1"),
                3,
                List.of("gabriel", ELOISE)
        );
    }

    private static Confrontation confrontation(
            String suspectId,
            List<ConfrontationVersion> fallbackVersions,
            BigDecimal initialComposure,
            BigDecimal partialThreshold,
            boolean innocentOfMurder,
            ConfrontationSecretType secretType
    ) {
        return confrontation(
                suspectId,
                fallbackVersions,
                initialComposure,
                partialThreshold,
                innocentOfMurder,
                secretType,
                new BigDecimal("-1"),
                3,
                List.of(suspectId)
        );
    }

    private static Confrontation confrontation(
            String suspectId,
            List<ConfrontationVersion> fallbackVersions,
            BigDecimal initialComposure,
            BigDecimal partialThreshold,
            boolean innocentOfMurder,
            ConfrontationSecretType secretType,
            BigDecimal offTopicEffect,
            int closureThreshold
    ) {
        return confrontation(
                suspectId,
                fallbackVersions,
                initialComposure,
                partialThreshold,
                innocentOfMurder,
                secretType,
                offTopicEffect,
                closureThreshold,
                List.of(suspectId)
        );
    }

    private static Confrontation confrontation(
            String suspectId,
            List<ConfrontationVersion> fallbackVersions,
            BigDecimal initialComposure,
            BigDecimal partialThreshold,
            boolean innocentOfMurder,
            ConfrontationSecretType secretType,
            BigDecimal offTopicEffect,
            int closureThreshold,
            List<String> participants
    ) {
        ConfrontationProfile profile = new ConfrontationProfile(
                suspectId,
                fallbackVersions,
                initialComposure,
                partialThreshold,
                Map.of(
                        TraceType.ACCESS_BADGE, new BigDecimal("2"),
                        TraceType.BROKEN_GLASS, new BigDecimal("3"),
                        TraceType.PHYSICAL_TRACE, new BigDecimal("2")
                ),
                offTopicEffect,
                closureThreshold,
                innocentOfMurder
        );
        ConfrontationVersion principal = version(
                "principal",
                declaration(suspectId, LODGE, "21:00", "21:30")
        );
        ConfrontationSecret secret = new ConfrontationSecret(
                secretType,
                secretType == ConfrontationSecretType.MEURTRE
                        ? "Le meurtre de Victor Delatour"
                        : secretType == ConfrontationSecretType.VOL ? "Le vol caché" : "Secret de test",
                "Description du secret de test",
                participants,
                innocentOfMurder,
                false
        );
        return ConfrontationEngine.start(profile, principal, secret);
    }

    private static Confrontation withComposure(Confrontation confrontation, BigDecimal composure) {
        return new Confrontation(
                confrontation.profile(),
                confrontation.principalVersion(),
                confrontation.secret(),
                confrontation.state(),
                confrontation.activeVersion(),
                confrontation.lastVersion(),
                composure,
                confrontation.evidence(),
                confrontation.offTopicCount(),
                confrontation.playerScore(),
                confrontation.revealedSecretTitle(),
                confrontation.revealedSecretDescription(),
                confrontation.nextParticipantId());
    }

    private static ConfrontationVersion version(String id, Declaration... declarations) {
        return new ConfrontationVersion(id, List.of(declarations));
    }

    private static Declaration declaration(String suspectId, String placeId, String start, String end) {
        return new Declaration(
                suspectId,
                placeId,
                LocalTime.parse(start),
                LocalTime.parse(end),
                false
        );
    }

    private static Trace trace(String id, TraceType type, String timestamp, String locationId) {
        return new Trace(
                UUID.nameUUIDFromBytes(id.getBytes(StandardCharsets.UTF_8)),
                "#AF42",
                type,
                Instant.parse(timestamp),
                "Fixture F8",
                "Trace " + id,
                locationId
        );
    }
}
