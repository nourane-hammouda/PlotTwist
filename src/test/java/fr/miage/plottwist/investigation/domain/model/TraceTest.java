package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidTraceException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TraceTest {

    private static final Instant WHEN = Instant.parse("2026-11-20T21:30:00Z");

    private Trace trace(Instant timestamp, String source, String fact, String location) {
        return new Trace(UUID.randomUUID(), UUID.randomUUID(),
                TraceType.ACCESS_BADGE, timestamp, source, fact, location);
    }

    @Test
    void createsAValidTrace() {
        Trace t = trace(WHEN, "lecteur de badge porte B", "la porte du bureau a ete ouverte", "bureau");

        assertThat(t.timestamp()).isEqualTo(WHEN);
        assertThat(t.locationId()).isEqualTo("bureau");
    }

    @Test
    void locationIsOptional() {
        Trace t = trace(WHEN, "camera", "un verre est brise", null);

        assertThat(t.locationId()).isNull();
    }

    @Test
    void rejectsMissingTimestamp() {
        assertThatThrownBy(() -> trace(null, "camera", "fait", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("timestamp");
    }

    @Test
    void rejectsBlankSource() {
        assertThatThrownBy(() -> trace(WHEN, "  ", "fait", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("source");
    }

    @Test
    void rejectsBlankLinkedFact() {
        assertThatThrownBy(() -> trace(WHEN, "camera", "", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("linkedFact");
    }
}