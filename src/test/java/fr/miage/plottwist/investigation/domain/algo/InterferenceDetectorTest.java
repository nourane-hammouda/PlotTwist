package fr.miage.plottwist.investigation.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.plottwist.investigation.domain.model.AllenRelation;
import fr.miage.plottwist.investigation.domain.model.Claim;
import fr.miage.plottwist.investigation.domain.model.InterferenceType;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.TimeInterval;
import fr.miage.plottwist.investigation.domain.model.TraceMark;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InterferenceDetectorTest {

    private static final Instant T0 = Instant.parse("2026-03-14T21:00:00Z");
    private static final UUID ELOISE = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID GABRIEL = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID MINA = UUID.fromString("00000000-0000-0000-0000-000000000003");

    private final InterferenceDetector detector = new InterferenceDetector();

    private static TimeInterval iv(int startMinute, int endMinute) {
        return new TimeInterval(T0.plusSeconds(startMinute * 60L), T0.plusSeconds(endMinute * 60L));
    }

    private static Claim claim(UUID who, String place, int start, int end, boolean alone, String label) {
        return new Claim(who, PlaceId.of(place), iv(start, end), alone, label);
    }

    private static TraceMark trace(String place, int start, int end, String label) {
        return new TraceMark(PlaceId.of(place), iv(start, end), label);
    }

    @Test
    void detectsUbiquityWhenOneSuspectIsInTwoPlacesAtOnce() {
        var result = detector.detect(List.of(
                claim(MINA, "scene", 40, 60, false, "Mina à la scène"),
                claim(MINA, "regie", 50, 70, false, "Mina en régie")), List.of());

        assertThat(result).singleElement().satisfies(i -> {
            assertThat(i.type()).isEqualTo(InterferenceType.UBIQUITY);
            assertThat(i.relation()).isEqualTo(AllenRelation.OVERLAPS);
        });
    }

    @Test
    void touchingIntervalsAreNotAContradiction() {
        var result = detector.detect(List.of(
                claim(MINA, "scene", 40, 50, false, "Mina à la scène"),
                claim(MINA, "regie", 50, 60, false, "Mina en régie")), List.of());

        assertThat(result).isEmpty();
    }

    @Test
    void detectsASoloClaimContradictedByAnotherSuspect() {
        var result = detector.detect(List.of(
                claim(ELOISE, "loge3", 0, 30, true, "Éloïse seule en loge 3"),
                claim(GABRIEL, "loge3", 15, 25, false, "Gabriel en loge 3")), List.of());

        assertThat(result).singleElement().satisfies(i -> {
            assertThat(i.type()).isEqualTo(InterferenceType.SOLITUDE_CONTRADICTED_BY_SUSPECT);
            assertThat(i.relation()).isEqualTo(AllenRelation.CONTAINS);
        });
    }

    @Test
    void twoSuspectsInTheSamePlaceWithoutSoloClaimDoNotContradict() {
        var result = detector.detect(List.of(
                claim(ELOISE, "loge3", 0, 30, false, "Éloïse en loge 3"),
                claim(GABRIEL, "loge3", 15, 25, false, "Gabriel en loge 3")), List.of());

        assertThat(result).isEmpty();
    }

    @Test
    void detectsASoloClaimContradictedByATrace() {
        var result = detector.detect(
                List.of(claim(ELOISE, "loge3", 0, 30, true, "Éloïse seule en loge 3")),
                List.of(trace("loge3", 19, 21, "Badge d'accès en loge 3")));

        assertThat(result).singleElement().satisfies(i -> {
            assertThat(i.type()).isEqualTo(InterferenceType.SOLITUDE_CONTRADICTED_BY_TRACE);
            assertThat(i.relation()).isEqualTo(AllenRelation.CONTAINS);
        });
    }

    @Test
    void aTraceInAnotherPlaceDoesNotContradictTheSoloClaim() {
        var result = detector.detect(
                List.of(claim(ELOISE, "loge3", 0, 30, true, "Éloïse seule en loge 3")),
                List.of(trace("regie", 19, 21, "Badge d'accès en régie")));

        assertThat(result).isEmpty();
    }

    @Test
    void eachPairIsReportedOnlyOnce() {
        var result = detector.detect(List.of(
                claim(GABRIEL, "loge3", 15, 25, false, "Gabriel en loge 3"),
                claim(ELOISE, "loge3", 0, 30, true, "Éloïse seule en loge 3")), List.of());

        assertThat(result).hasSize(1);
    }
} 