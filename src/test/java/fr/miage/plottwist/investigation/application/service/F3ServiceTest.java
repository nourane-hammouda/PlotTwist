package fr.miage.plottwist.investigation.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class F3ServiceTest {
    private static final String SEED = "#AF42";
    private static final Instant TIMESTAMP = Instant.parse("2026-11-20T21:30:00Z");

    @Mock
    private TraceRepository traces;

    @InjectMocks
    private F3Service service;

    @Test
    void createsTraceWithinTheRequestedSeed() {
        when(traces.save(any(Trace.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Trace created = service.createTrace(
                SEED, TraceType.ACCESS_BADGE, TIMESTAMP, "badge porte B", "porte ouverte", "bureau");

        assertThat(created.id()).isNotNull();
        assertThat(created.seed()).isEqualTo(SEED);
        assertThat(created.timestamp()).isEqualTo(TIMESTAMP);
    }

    @Test
    void findsTracesBySeed() {
        Trace trace = new Trace(
                UUID.randomUUID(), SEED, TraceType.BROKEN_GLASS,
                TIMESTAMP, "scène", "verre brisé", null);
        when(traces.findBySeed(SEED)).thenReturn(List.of(trace));

        assertThat(service.findTraces(SEED)).containsExactly(trace);
        verify(traces).findBySeed(SEED);
    }
}
