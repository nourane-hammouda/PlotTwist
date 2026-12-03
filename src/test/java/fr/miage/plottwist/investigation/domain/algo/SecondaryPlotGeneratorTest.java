package fr.miage.plottwist.investigation.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    private static final String SEED = "#AF42";

    @Test
    void findsTheShortestBreadthFirstPathAndGeneratesBothMotifs() {
        UUID lena = UUID.randomUUID();
        UUID marc = UUID.randomUUID();
        UUID ines = UUID.randomUUID();
        UUID julien = UUID.randomUUID();

        List<SuspectProfile> profiles = List.of(
                new SuspectProfile(lena, SEED, "Lena", "Role", "Bio"),
                new SuspectProfile(marc, SEED, "Marc", "Role", "Bio"),
                new SuspectProfile(ines, SEED, "Ines", "Role", "Bio"),
                new SuspectProfile(julien, SEED, "Julien", "Role", "Bio"));
        SubjectiveEvent lenaMarc = new SubjectiveEvent(
                UUID.randomUUID(), SEED, "Lena et Marc", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, lena, List.of(lena, marc));
        SubjectiveEvent marcInes = new SubjectiveEvent(
                UUID.randomUUID(), SEED, "Marc et Ines", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, marc, List.of(marc, ines));
        SubjectiveEvent lenaJulien = new SubjectiveEvent(
                UUID.randomUUID(), SEED, "Lena et Julien", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, lena, List.of(lena, julien));

        SecondaryPlotGenerator generator = new SecondaryPlotGenerator();
        Map<UUID, Set<UUID>> adjacency = generator.buildAdjacency(
                profiles, List.of(lenaMarc, marcInes, lenaJulien));

        assertThat(generator.shortestPath(julien, ines, adjacency))
                .containsExactly(julien, lena, marc, ines);

        List<SecondaryPlot> plots = generator.generate(
                SEED, profiles, List.of(lenaMarc, marcInes, lenaJulien));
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

    @Test
    void handlesCyclesRepeatedRelationsDisconnectedSuspectsAndIsolates() {
        UUID lena = UUID.randomUUID();
        UUID marc = UUID.randomUUID();
        UUID ines = UUID.randomUUID();
        UUID isolated = UUID.randomUUID();
        List<SuspectProfile> profiles = List.of(
                profile(lena, "Lena"),
                profile(marc, "Marc"),
                profile(ines, "Ines"),
                profile(isolated, "Zoe"));
        SubjectiveEvent lenaMarc = event(lena, List.of(lena, marc));
        SubjectiveEvent sameLenaMarc = event(marc, List.of(marc, lena));
        SubjectiveEvent marcInes = event(marc, List.of(marc, ines));
        SubjectiveEvent inesLena = event(ines, List.of(ines, lena));

        SecondaryPlotGenerator generator = new SecondaryPlotGenerator();
        Map<UUID, Set<UUID>> adjacency = generator.buildAdjacency(
                profiles, List.of(lenaMarc, sameLenaMarc, marcInes, inesLena));

        assertThat(adjacency.get(lena)).containsExactlyInAnyOrder(marc, ines);
        assertThat(adjacency.get(isolated)).isEmpty();
        assertThat(generator.shortestPath(lena, ines, adjacency)).hasSize(2);
        assertThat(generator.shortestPath(lena, isolated, adjacency)).isEmpty();
        assertThat(generator.generate(SEED, profiles, List.of(lenaMarc, marcInes, inesLena)))
                .allSatisfy(plot -> assertThat(plot.suspectPath()).doesNotContain(isolated));
    }

    @Test
    void selectsTheSamePathWhenSeveralShortestPathsExist() {
        UUID source = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID firstNeighbor = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID secondNeighbor = UUID.fromString("00000000-0000-0000-0000-000000000003");
        UUID target = UUID.fromString("00000000-0000-0000-0000-000000000004");
        Map<UUID, Set<UUID>> adjacency = Map.of(
                source, Set.of(secondNeighbor, firstNeighbor),
                firstNeighbor, Set.of(source, target),
                secondNeighbor, Set.of(source, target),
                target, Set.of(secondNeighbor, firstNeighbor));

        assertThat(new SecondaryPlotGenerator().shortestPath(source, target, adjacency))
                .containsExactly(source, firstNeighbor, target);
    }

    @Test
    void returnsNoPlotsForEmptyOrSingleSuspectInputs() {
        SecondaryPlotGenerator generator = new SecondaryPlotGenerator();

        assertThat(generator.generate(SEED, List.of(), List.of())).isEmpty();
        assertThat(generator.generate(SEED, List.of(profile(UUID.randomUUID(), "Lena")), List.of()))
                .isEmpty();
    }

    @Test
    void rejectsEventsFromAnotherSeed() {
        UUID suspect = UUID.randomUUID();
        SubjectiveEvent foreignEvent = new SubjectiveEvent(
                UUID.randomUUID(), "#OTHER", "Other case", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, suspect, List.of(suspect));

        assertThatThrownBy(() -> new SecondaryPlotGenerator().generate(
                SEED, List.of(profile(suspect, "Lena")), List.of(foreignEvent)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("requested seed");
    }

    private SuspectProfile profile(UUID id, String name) {
        return new SuspectProfile(id, SEED, name, "Role", "Bio");
    }

    private SubjectiveEvent event(UUID declarer, List<UUID> participants) {
        return new SubjectiveEvent(
                UUID.randomUUID(), SEED, "Event", null, Instant.now(),
                SubjectiveEvent.SubjectType.RELATION, declarer, participants);
    }
}
