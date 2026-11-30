package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.application.port.in.PlaceQueryPort;
import fr.miage.plottwist.investigation.domain.exception.PlaceNotFoundException;
import fr.miage.plottwist.investigation.domain.model.Place;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.SpatialGraph;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlaceController.class)
class PlaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlaceQueryPort placeQueryPort;

    @Test
    void listAllPlaces_returnsPlaceDtos() throws Exception {
        when(placeQueryPort.listAllPlaces())
                .thenReturn(List.of(Place.of("scene", "La scène", 0, "lieu du drame")));

        mockMvc.perform(get("/api/v1/places"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("scene"))
                .andExpect(jsonPath("$[0].name").value("La scène"));
    }

    @Test
    void getPlace_returnsPlaceAndAdjacentPlaces() throws Exception {
        Place scene = Place.of("scene", "La scène", 0, "lieu du drame");
        Place coulisses = Place.of("coulisses", "Les coulisses", 0, "accès réservé");
        SpatialGraph graph = new SpatialGraph();
        graph.addPlace(scene);
        graph.addPlace(coulisses);
        graph.addDoorway(scene, coulisses, 5.5);

        when(placeQueryPort.getPlaceById(PlaceId.of("scene"))).thenReturn(scene);
        when(placeQueryPort.loadSpatialGraph()).thenReturn(graph);

        mockMvc.perform(get("/api/v1/places/scene"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.place.id").value("scene"))
                .andExpect(jsonPath("$.adjacentPlaces[0].id").value("coulisses"));
    }

    @Test
    void getPlace_returnsNotFoundForUnknownId() throws Exception {
        when(placeQueryPort.getPlaceById(PlaceId.of("absent")))
                .thenThrow(new PlaceNotFoundException("absent"));

        mockMvc.perform(get("/api/v1/places/absent"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getPlace_returnsBadRequestForInvalidId() throws Exception {
        when(placeQueryPort.getPlaceById(PlaceId.of("invalide")))
                .thenThrow(new IllegalArgumentException("Identifiant invalide"));

        mockMvc.perform(get("/api/v1/places/invalide"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTopology_returnsDisconnectedGraph() throws Exception {
        Place scene = Place.of("scene", "La scène", 0, "lieu du drame");
        Place coulisses = Place.of("coulisses", "Les coulisses", 0, "accès réservé");
        Place loge = Place.of("loge", "La loge", 1, "loge des artistes");
        SpatialGraph graph = new SpatialGraph();
        graph.addPlace(scene);
        graph.addPlace(coulisses);
        graph.addPlace(loge);
        graph.addDoorway(scene, coulisses, 5.5);
        when(placeQueryPort.loadSpatialGraph()).thenReturn(graph);

        mockMvc.perform(get("/api/v1/places/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nodes.length()").value(3))
                .andExpect(jsonPath("$.connected").value(false));
    }

    @Test
    void getTopology_returnsNodesEdgesAndConnectivity() throws Exception {
        Place scene = Place.of("scene", "La scène", 0, "lieu du drame");
        Place coulisses = Place.of("coulisses", "Les coulisses", 0, "accès réservé");
        SpatialGraph graph = new SpatialGraph();
        graph.addPlace(scene);
        graph.addPlace(coulisses);
        graph.addDoorway(scene, coulisses, 5.5);
        when(placeQueryPort.loadSpatialGraph()).thenReturn(graph);

        mockMvc.perform(get("/api/v1/places/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nodes.length()").value(2))
                .andExpect(jsonPath("$.edges.length()").value(1))
                .andExpect(jsonPath("$.edges[0].distanceMetres").value(5.5))
                .andExpect(jsonPath("$.connected").value(true));
    }
}