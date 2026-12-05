package fr.miage.plottwist.investigation.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import fr.miage.plottwist.investigation.application.port.in.F4UseCases;
import fr.miage.plottwist.investigation.application.port.in.F4UseCases.DeclarationView;
import fr.miage.plottwist.investigation.application.port.in.PlaceQueryPort;
import fr.miage.plottwist.investigation.domain.model.Place;
import fr.miage.plottwist.investigation.domain.model.SpatialGraph;
import java.util.List;
import org.junit.jupiter.api.Test;

class F6ServiceTest {
    private final F4UseCases declarations = org.mockito.Mockito.mock(F4UseCases.class);
    private final PlaceQueryPort places = org.mockito.Mockito.mock(PlaceQueryPort.class);
    private final F6Service service = new F6Service(declarations, places);

    @Test
    void analyzeTrajectories_combinesF4DeclarationsWithF2Graph() {
        when(declarations.findDeclarations()).thenReturn(List.of(
                new DeclarationView("d1", "s4", "Mina Sorel", "r1", "La scène", "21:40", "22:00", false),
                new DeclarationView("d2", "s4", "Mina Sorel", "r4", "La régie", "21:50", "22:10", false)));
        when(places.loadSpatialGraph()).thenReturn(theatreGraph());

        var result = service.analyzeTrajectories();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().routePlaceIds()).containsExactly("r1", "r2", "r4");
        assertThat(result.getFirst().distanceMetres()).isEqualTo(14.0);
        assertThat(result.getFirst().minimumTravelSeconds()).isEqualTo(10.0);
        assertThat(result.getFirst().availableSeconds()).isEqualTo(-600.0);
        assertThat(result.getFirst().feasible()).isFalse();
    }

    private SpatialGraph theatreGraph() {
        Place scene = Place.of("r1", "La scène", 0, "drame");
        Place backstage = Place.of("r2", "Les coulisses", 0, "passage");
        Place dressingRoom = Place.of("r3", "La loge 3", 1, "artistes");
        Place controlRoom = Place.of("r4", "La régie", 1, "technique");
        SpatialGraph graph = new SpatialGraph();
        graph.addPlace(scene);
        graph.addPlace(backstage);
        graph.addPlace(dressingRoom);
        graph.addPlace(controlRoom);
        graph.addDoorway(scene, backstage, 5.5);
        graph.addDoorway(backstage, dressingRoom, 4.0);
        graph.addDoorway(backstage, controlRoom, 8.5);
        graph.addDoorway(dressingRoom, controlRoom, 6.0);
        return graph;
    }
}
