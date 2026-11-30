package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidTraceException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TraceTest {

    private static final Instant WHEN = Instant.parse("2026-11-20T21:30:00Z");
    private static final String SEED = "#AF42";

    private Trace trace(String seed, Instant timestamp, String source, String fact, String location) {
        return new Trace(UUID.randomUUID(), seed,
                TraceType.ACCESS_BADGE, timestamp, source, fact, location);
    }

    @Test
    void createsAValidTrace() {
        Trace t = trace(SEED, WHEN, "lecteur de badge porte B", "la porte du bureau a ete ouverte", "bureau");

        assertThat(t.seed()).isEqualTo(SEED);
        assertThat(t.timestamp()).isEqualTo(WHEN);
        assertThat(t.locationId()).isEqualTo("bureau");
    }

    @Test
    void locationIsOptional() {
        Trace t = trace(SEED, WHEN, "camera", "un verre est brise", null);

        assertThat(t.locationId()).isNull();
    }

    @Test
    void rejectsMissingSeed() {
        assertThatThrownBy(() -> trace(null, WHEN, "camera", "fait", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("seed");
    }

    @Test
    void rejectsMissingTimestamp() {
        assertThatThrownBy(() -> trace(SEED, null, "camera", "fait", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("timestamp");
    }

    @Test
    void rejectsBlankSource() {
        assertThatThrownBy(() -> trace(SEED, WHEN, "  ", "fait", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("source");
    }

    @Test
    void rejectsBlankLinkedFact() {
        assertThatThrownBy(() -> trace(SEED, WHEN, "camera", "", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("linkedFact");
    } 
        @Test
    void rejectsBlankSeed() {
        assertThatThrownBy(() -> trace("  ", WHEN, "camera", "fait", null))
                .isInstanceOf(InvalidTraceException.class)
                .hasMessageContaining("seed");
    }
}   
