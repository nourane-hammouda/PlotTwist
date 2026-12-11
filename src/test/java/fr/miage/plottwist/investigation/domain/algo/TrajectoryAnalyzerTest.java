package fr.miage.plottwist.investigation.domain.algo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import fr.miage.plottwist.investigation.domain.exception.PlaceNotFoundException;
import fr.miage.plottwist.investigation.domain.model.LocationClaim;
import fr.miage.plottwist.investigation.domain.model.Place;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.SpatialGraph;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TrajectoryAnalyzerTest {
    private final TrajectoryAnalyzer analyzer = new TrajectoryAnalyzer(1.4);
    private SpatialGraph graph;
    private Place scene;
    private Place corridor;
    private Place office;
    private Place isolatedRoom;

    @BeforeEach
    void setUp() {
        graph = new SpatialGraph();
        scene = Place.of("scene", "La scène", 0, "drame");
        corridor = Place.of("corridor", "Les coulisses", 0, "passage");
        office = Place.of("office", "La régie", 1, "technique");
        isolatedRoom = Place.of("isolated", "La réserve", -1, "service");
        graph.addPlace(scene);
        graph.addPlace(corridor);
        graph.addPlace(office);
        graph.addPlace(isolatedRoom);
        graph.addDoorway(scene, corridor, 3.0);
        graph.addDoorway(corridor, office, 4.0);
        graph.addDoorway(scene, office, 12.0);
    }

    @Test
    void analyze_usesShortestPathAndApprovesAFeasibleTrip() {
        var result = analyzer.analyze(List.of(
                claim("d2", "suspect", "office", "20:01:05", "20:02"),
                claim("d1", "suspect", "scene", "20:00", "20:01")), graph);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().route()).isPresent();
        assertThat(result.getFirst().route().orElseThrow().places())
                .containsExactly(scene, corridor, office);
        assertThat(result.getFirst().route().orElseThrow().distanceMetres()).isEqualTo(7.0);
        assertThat(result.getFirst().minimumTravelSeconds()).isEqualTo(5.0);
        assertThat(result.getFirst().availableSeconds()).isEqualTo(5.0);
        assertThat(result.getFirst().feasible()).isTrue();
    }

    @Test
    void analyze_rejectsTripWhenTheTimeGapIsTooShort() {
        var result = analyzer.analyze(List.of(
                claim("d1", "suspect", "scene", "20:00", "20:01"),
                claim("d2", "suspect", "office", "20:01:04", "20:02")), graph);

        assertThat(result.getFirst().feasible()).isFalse();
    }

    @Test
    void analyze_rejectsOverlappingClaimsInDifferentRooms() {
        var result = analyzer.analyze(List.of(
                claim("d1", "suspect", "scene", "21:00", "21:30"),
                claim("d2", "suspect", "office", "21:25", "21:40")), graph);

        assertThat(result.getFirst().availableSeconds()).isEqualTo(-300.0);
        assertThat(result.getFirst().feasible()).isFalse();
    }

    @Test
    void analyze_detectsNestedOverlapThatIsNotAdjacentInStartOrder() {
        var result = analyzer.analyze(List.of(
                claim("d1", "suspect", "scene", "20:00", "20:30"),
                claim("d2", "suspect", "scene", "20:05", "20:10"),
                claim("d3", "suspect", "office", "20:20", "20:25")), graph);

        assertThat(result)
                .anySatisfy(assessment -> {
                    assertThat(assessment.from().declarationId()).isEqualTo("d1");
                    assertThat(assessment.to().declarationId()).isEqualTo("d3");
                    assertThat(assessment.availableSeconds()).isEqualTo(-600.0);
                    assertThat(assessment.feasible()).isFalse();
                });
    }

    @Test
    void analyze_acceptsTwoClaimsInTheSameRoomWithoutTravelTime() {
        var result = analyzer.analyze(List.of(
                claim("d1", "suspect", "scene", "20:00", "20:01"),
                claim("d2", "suspect", "scene", "20:02", "20:03")), graph);

        assertThat(result.getFirst().minimumTravelSeconds()).isZero();
        assertThat(result.getFirst().route().orElseThrow().places()).containsExactly(scene);
        assertThat(result.getFirst().feasible()).isTrue();
    }

    @Test
    void analyze_acceptsOverlappingClaimsInTheSameRoom() {
        var result = analyzer.analyze(List.of(
                claim("d1", "suspect", "scene", "21:00", "21:30"),
                claim("d2", "suspect", "scene", "21:20", "21:40")), graph);

        assertThat(result.getFirst().availableSeconds()).isEqualTo(-600.0);
        assertThat(result.getFirst().feasible()).isTrue();
    }

    @Test
    void analyze_marksDisconnectedRoomsAsUnreachable() {
        var result = analyzer.analyze(List.of(
                claim("d1", "suspect", "scene", "20:00", "20:01"),
                claim("d2", "suspect", "isolated", "20:02", "20:03")), graph);

        assertThat(result.getFirst().route()).isEmpty();
        assertThat(result.getFirst().feasible()).isFalse();
    }

    @Test
    void analyze_rejectsUnknownPlacesInsteadOfInventingARoute() {
        assertThatExceptionOfType(PlaceNotFoundException.class)
                .isThrownBy(() -> analyzer.analyze(List.of(
                        claim("d1", "suspect", "scene", "20:00", "20:01"),
                        claim("d2", "suspect", "unknown", "20:02", "20:03")), graph))
                .withMessageContaining("unknown");
    }

    @Test
    void analyze_rejectsAnUnknownPlaceEvenForASingleClaim() {
        assertThatExceptionOfType(PlaceNotFoundException.class)
                .isThrownBy(() -> analyzer.analyze(List.of(
                        claim("d1", "suspect", "unknown", "20:00", "20:01")), graph));
    }

    private LocationClaim claim(
            String declarationId,
            String suspectId,
            String placeId,
            String startTime,
            String endTime) {
        String placeName = switch (placeId) {
            case "scene" -> "La scène";
            case "office" -> "La régie";
            case "isolated" -> "La réserve";
            default -> "Les coulisses";
        };
        return new LocationClaim(
                declarationId,
                suspectId,
                "Suspect",
                PlaceId.of(placeId),
                placeName,
                LocalTime.parse(startTime),
                LocalTime.parse(endTime));
    }
}
