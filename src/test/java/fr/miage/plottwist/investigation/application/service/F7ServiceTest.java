package fr.miage.plottwist.investigation.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.domain.model.InterferenceType;
import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class F7ServiceTest {

    private static final String SEED = "#AF42";
    private static final Instant T0 = Instant.parse("2026-11-24T20:00:00Z");
    private static final UUID ELOISE = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID GABRIEL = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private final F1UseCases f1UseCases = mock(F1UseCases.class);
    private final TraceRepository traceRepository = mock(TraceRepository.class);
    private final F7Service service = new F7Service(f1UseCases, traceRepository);

    @Test
    void derivesAlibisFromSingleParticipantLocationAndAlibiEvents() {
        when(f1UseCases.findEvents(SEED)).thenReturn(List.of(
                event("Éloïse seule", SubjectiveEvent.SubjectType.ALIBI, ELOISE, List.of(ELOISE), "loge-3",
                        T0.plusSeconds(30 * 60L)),
                event("Gabriel seul", SubjectiveEvent.SubjectType.LOCATION, GABRIEL, List.of(GABRIEL), "loge-3",
                        T0.plusSeconds(25 * 60L))));
        when(traceRepository.findBySeed(SEED)).thenReturn(List.of());

        assertThat(service.findInterferences(SEED))
                .singleElement()
                .satisfies(interference -> {
                    assertThat(interference.type())
                            .isEqualTo(InterferenceType.SOLITUDE_CONTRADICTED_BY_SUSPECT);
                    assertThat(interference.first()).isEqualTo("Éloïse seule");
                    assertThat(interference.second()).isEqualTo("Gabriel seul");
                });
    }

    @Test
    void ignoresEventsThatCannotEstablishSolitudeOrHaveNoPlace() {
        when(f1UseCases.findEvents(SEED)).thenReturn(List.of(
                event("Activity", SubjectiveEvent.SubjectType.ACTIVITY, ELOISE, List.of(ELOISE), "loge-3", null),
                event("Relation", SubjectiveEvent.SubjectType.RELATION, ELOISE, List.of(ELOISE), "loge-3", null),
                event("Shared alibi", SubjectiveEvent.SubjectType.ALIBI, ELOISE, List.of(ELOISE, GABRIEL),
                        "loge-3", null),
                event("No place", SubjectiveEvent.SubjectType.LOCATION, ELOISE, List.of(ELOISE), null, null)));
        when(traceRepository.findBySeed(SEED)).thenReturn(List.of(trace("loge-3", T0.plusSeconds(5 * 60L), "Trace")));

        assertThat(service.findInterferences(SEED)).isEmpty();
    }

    @Test
    void defaultsMissingEndTimeToFifteenMinutes() {
        when(f1UseCases.findEvents(SEED)).thenReturn(List.of(
                event("Alibi sans fin", SubjectiveEvent.SubjectType.ALIBI, ELOISE, List.of(ELOISE), "loge-3", null)));
        when(traceRepository.findBySeed(SEED)).thenReturn(List.of(
                trace("loge-3", T0.plusSeconds(14 * 60L), "Trace à 14 min"),
                trace("loge-3", T0.plusSeconds(16 * 60L), "Trace à 16 min")));

        assertThat(service.findInterferences(SEED))
                .singleElement()
                .satisfies(interference -> {
                    assertThat(interference.type()).isEqualTo(InterferenceType.SOLITUDE_CONTRADICTED_BY_TRACE);
                    assertThat(interference.second()).isEqualTo("Trace à 14 min");
                });
    }

    @Test
    void usesTheExplicitF1EndTime() {
        when(f1UseCases.findEvents(SEED)).thenReturn(List.of(
                event("Alibi avec fin", SubjectiveEvent.SubjectType.ALIBI, ELOISE, List.of(ELOISE), "loge-3",
                        T0.plusSeconds(30 * 60L))));
        when(traceRepository.findBySeed(SEED)).thenReturn(List.of(
                trace("loge-3", T0.plusSeconds(20 * 60L), "Trace à 20 min")));

        assertThat(service.findInterferences(SEED))
                .singleElement()
                .satisfies(interference ->
                        assertThat(interference.second()).isEqualTo("Trace à 20 min"));
    }

    @Test
    void ignoresTracesWithoutPlace() {
        when(f1UseCases.findEvents(SEED)).thenReturn(List.of(
                event("Alibi", SubjectiveEvent.SubjectType.ALIBI, ELOISE, List.of(ELOISE), "loge-3", null)));
        when(traceRepository.findBySeed(SEED)).thenReturn(List.of(
                trace(null, T0.plusSeconds(5 * 60L), "Trace sans lieu")));

        assertThat(service.findInterferences(SEED)).isEmpty();
    }

    private static SubjectiveEvent event(
            String title,
            SubjectiveEvent.SubjectType type,
            UUID declarer,
            List<UUID> participants,
            String place,
            Instant endsAt) {
        return new SubjectiveEvent(
                UUID.randomUUID(), SEED, title, null, T0, type, declarer, participants, place, endsAt);
    }

    private static Trace trace(String locationId, Instant timestamp, String label) {
        return new Trace(
                UUID.randomUUID(), SEED, TraceType.ACCESS_BADGE, timestamp, "Lecteur de badges", label, locationId);
    }
}
