package fr.miage.plottwist.investigation.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.plottwist.investigation.domain.model.LieMotif;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.SuspectProfile;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SecondaryPlotGeneratorTest {
    @Test
    void findsTheShortestBreadthFirstPathAndGeneratesBothMotifs() {
        UUID lena = UUID.randomUUID();
        UUID marc = UUID.randomUUID();
        UUID ines = UUID.randomUUID();
        UUID julien = UUID.randomUUID();

        List<SuspectProfile> profiles = List.of(
                new SuspectProfile(lena, "#AF42", "Lena", "Role", "Bio"),
                new SuspectProfile(marc, "#AF42", "Marc", "Role", "Bio"),
                new SuspectProfile(ines, "#AF42", "Ines", "Role", "Bio"),
                new SuspectProfile(julien, "#AF42", "Julien", "Role", "Bio"));
        SubjectiveEvent lenaMarc = new SubjectiveEvent(
                UUID.randomUUID(), "#AF42", "Lena et Marc", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, lena, List.of(lena, marc));
        SubjectiveEvent marcInes = new SubjectiveEvent(
                UUID.randomUUID(), "#AF42", "Marc et Ines", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, marc, List.of(marc, ines));
        SubjectiveEvent lenaJulien = new SubjectiveEvent(
                UUID.randomUUID(), "#AF42", "Lena et Julien", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, lena, List.of(lena, julien));

        SecondaryPlotGenerator generator = new SecondaryPlotGenerator();
        Map<UUID, Set<UUID>> adjacency = generator.buildAdjacency(
                profiles, List.of(lenaMarc, marcInes, lenaJulien));

        assertThat(generator.shortestPath(julien, ines, adjacency))
                .containsExactly(julien, lena, marc, ines);

        List<SecondaryPlot> plots = generator.generate(
                "#AF42", profiles, List.of(lenaMarc, marcInes, lenaJulien));
        assertThat(plots).hasSize(4);
        assertThat(plots.stream().map(SecondaryPlot::motif))
                .contains(
                        LieMotif.THEFT,
                        LieMotif.BLACKMAIL);
    }

    @Test
    void returnsAnEmptyPathWhenNoRouteExists() {
        UUID source = UUID.randomUUID();
        UUID target = UUID.randomUUID();
        Map<UUID, Set<UUID>> adjacency = new HashMap<>();
        adjacency.put(source, Set.of());
        adjacency.put(target, Set.of());

        assertThat(new SecondaryPlotGenerator().shortestPath(source, target, adjacency))
                .isEmpty();
    }
}
