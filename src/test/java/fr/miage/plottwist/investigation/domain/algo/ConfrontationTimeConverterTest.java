package fr.miage.plottwist.investigation.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.plottwist.investigation.domain.model.Declaration;
import java.time.Instant;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class ConfrontationTimeConverterTest {
    @Test
    void convertsReferenceDateAndParisZoneToInstant() {
        Declaration declaration = declaration("21:00", "21:30");

        assertThat(ConfrontationTimeConverter.startInstant(declaration))
                .isEqualTo(Instant.parse("2026-11-24T20:00:00Z"));
        assertThat(ConfrontationTimeConverter.endInstant(declaration))
                .isEqualTo(Instant.parse("2026-11-24T20:30:00Z"));
    }

    @Test
    void placesEndOnNextDayWhenTimeSlotCrossesMidnight() {
        Instant start = ConfrontationTimeConverter.startInstant(LocalTime.of(23, 30));
        Instant end = ConfrontationTimeConverter.endInstant(
                LocalTime.of(23, 30),
                LocalTime.of(0, 30)
        );

        assertThat(start).isEqualTo(Instant.parse("2026-11-24T22:30:00Z"));
        assertThat(end).isEqualTo(Instant.parse("2026-11-24T23:30:00Z"));
        assertThat(end).isAfter(start);
    }

    private static Declaration declaration(String start, String end) {
        return new Declaration(
                "suspect",
                "place",
                LocalTime.parse(start),
                LocalTime.parse(end),
                false
        );
    }
}
