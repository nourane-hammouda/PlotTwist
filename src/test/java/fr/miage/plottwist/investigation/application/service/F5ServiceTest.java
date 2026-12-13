package fr.miage.plottwist.investigation.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.out.SecondaryPlotRepository;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.SuspectProfile;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class F5ServiceTest {
    private static final String SEED = "#AF42";

    @Mock
    private F1UseCases f1UseCases;

    @Mock
    private SecondaryPlotRepository plots;

    @InjectMocks
    private F5Service service;

    @Test
    void regeneratesAndReplacesPlotsUsingCurrentF1Data() {
        List<SuspectProfile> profiles = List.of(
                profile("Alice"), profile("Bob"), profile("Clara"), profile("David"));
        SubjectiveEvent connected = new SubjectiveEvent(
                UUID.randomUUID(), SEED, "Shared event", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, profiles.getFirst().id(),
                profiles.stream().map(SuspectProfile::id).toList());
        when(f1UseCases.findProfiles(SEED)).thenReturn(profiles);
        when(f1UseCases.findEvents(SEED)).thenReturn(List.of(connected), List.of());

        List<SecondaryPlot> firstGeneration = service.generatePlots(SEED);
        List<SecondaryPlot> secondGeneration = service.generatePlots(SEED);

        assertThat(firstGeneration).isNotEmpty();
        assertThat(secondGeneration).isEmpty();
        verify(plots).replaceBySeed(SEED, firstGeneration);
        verify(plots).replaceBySeed(SEED, List.of());
    }

    private SuspectProfile profile(String name) {
        return new SuspectProfile(UUID.randomUUID(), SEED, name, "Role", "Bio");
    }
}
