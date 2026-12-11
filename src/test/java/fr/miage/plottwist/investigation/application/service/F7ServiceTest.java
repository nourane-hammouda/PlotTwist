package fr.miage.plottwist.investigation.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.miage.plottwist.investigation.application.port.out.ClaimSource;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.domain.model.Claim;
import fr.miage.plottwist.investigation.domain.model.InterferenceType;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.TimeInterval;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class F7ServiceTest {

    private static final String SEED = "#AF42";
    private static final Instant T0 = Instant.parse("2026-03-14T21:00:00Z");

    private final ClaimSource claimSource = mock(ClaimSource.class);
    private final TraceRepository traceRepository = mock(TraceRepository.class);
    private final F7Service service = new F7Service(claimSource, traceRepository);

    private Claim soloClaimInLoge3() {
        return new Claim(UUID.randomUUID(), PlaceId.of("loge-3"),
                new TimeInterval(T0, T0.plusSeconds(30 * 60L)), true, "Éloïse seule en loge 3");
    }

    private Trace trace(String locationId) {
        return new Trace(UUID.randomUUID(), SEED, TraceType.ACCESS_BADGE,
                T0.plusSeconds(20 * 60L), "Lecteur de badges", "Badge utilisé en loge 3", locationId);
    }

    @Test
    void aTraceInTheSamePlaceContradictsTheSoloClaim() {
        when(claimSource.findBySeed(SEED)).thenReturn(List.of(soloClaimInLoge3()));
        when(traceRepository.findBySeed(SEED)).thenReturn(List.of(trace("loge-3")));

        var result = service.findInterferences(SEED);

        assertThat(result).singleElement().satisfies(i -> {
            assertThat(i.type()).isEqualTo(InterferenceType.SOLITUDE_CONTRADICTED_BY_TRACE);
            assertThat(i.second()).isEqualTo("Badge utilisé en loge 3");
        });
    }

    @Test
    void aTraceWithoutPlaceIsIgnored() {
        when(claimSource.findBySeed(SEED)).thenReturn(List.of(soloClaimInLoge3()));
        when(traceRepository.findBySeed(SEED)).thenReturn(List.of(trace(null)));

        assertThat(service.findInterferences(SEED)).isEmpty();
    }
}