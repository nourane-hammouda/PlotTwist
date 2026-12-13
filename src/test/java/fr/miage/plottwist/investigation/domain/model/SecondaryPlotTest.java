package fr.miage.plottwist.investigation.domain.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SecondaryPlotTest {
    @Test
    void rejectsRepeatedSuspectsInsteadOfSilentlyRewritingThePath() {
        UUID initiator = UUID.randomUUID();
        UUID intermediary = UUID.randomUUID();

        assertThatThrownBy(() -> new SecondaryPlot(
                UUID.randomUUID(), "#AF42", LieMotif.THEFT, initiator, initiator,
                "Vol", "Un secret", List.of(initiator, intermediary, initiator)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("repeated");
    }

    @Test
    void rejectsBlankOrOverlongPersistedText() {
        UUID initiator = UUID.randomUUID();
        UUID target = UUID.randomUUID();

        assertThatThrownBy(() -> new SecondaryPlot(
                UUID.randomUUID(), " ", LieMotif.THEFT, initiator, target,
                "Vol", "Un secret", List.of(initiator, target)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SecondaryPlot(
                UUID.randomUUID(), "#AF42", LieMotif.THEFT, initiator, target,
                "x".repeat(161), "Un secret", List.of(initiator, target)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
