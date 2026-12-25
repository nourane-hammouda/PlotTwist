package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Parcours complet de l'énigme « La porte verrouillée » sur le plan chargé par Flyway (V2_1 + V10).
 */
@SpringBootTest
@AutoConfigureMockMvc
class LockedDoorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void theTopologyIncludesTheFoyer() throws Exception {
        mockMvc.perform(get("/api/v1/places/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nodes", hasSize(5)))
                .andExpect(jsonPath("$.edges", hasSize(5)))
                .andExpect(jsonPath("$.connected").value(true));
    }

    @Test
    void listsTheCriticalDoorwaysOfTheTheatre() throws Exception {
        mockMvc.perform(get("/api/v1/places/doorways/critical"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].fromId").value("r1"))
                .andExpect(jsonPath("$[0].toId").value("r2"))
                .andExpect(jsonPath("$[1].toId").value("r5"));
    }

    @Test
    void closingTheBackstageDoorLeavesOnlyTheFoyerConnectedToTheStage() throws Exception {
        mockMvc.perform(post("/api/v1/places/accessibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromId": "r1", "closedDoorways": [{"fromId": "r2", "toId": "r1"}]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reachablePlaceIds", containsInAnyOrder("r1", "r5")))
                .andExpect(jsonPath("$.unreachablePlaceIds", containsInAnyOrder("r2", "r3", "r4")))
                .andExpect(jsonPath("$.everyPlaceReachable").value(false))
                .andExpect(jsonPath("$.closedDoorways[0].fromId").value("r1"));
    }

    @Test
    void accessibilityWithoutClosedDoorwaysReachesEverything() throws Exception {
        mockMvc.perform(post("/api/v1/places/accessibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromId\": \"r3\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.everyPlaceReachable").value(true))
                .andExpect(jsonPath("$.reachablePlaceIds", hasSize(5)));
    }

    @Test
    void rejectsAnUnknownDoorway() throws Exception {
        mockMvc.perform(post("/api/v1/places/accessibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromId": "r1", "closedDoorways": [{"fromId": "r1", "toId": "r4"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("Aucun passage direct")));
    }

    @Test
    void listsPuzzlesWithoutTheirSolution() throws Exception {
        mockMvc.perform(get("/api/v1/places/puzzles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value("rideau-sabote"))
                .andExpect(jsonPath("$[0].crimePlaceName").value("La scène"))
                .andExpect(jsonPath("$[0].suspects", hasSize(5)))
                .andExpect(jsonPath("$[0].suspects[4].placeName").value("Le foyer"))
                .andExpect(jsonPath("$[0].expectedSuspectIds").doesNotExist());
    }

    @Test
    void theSabotagedCurtainCouldOnlyBeReachedFromTheFoyer() throws Exception {
        mockMvc.perform(post("/api/v1/places/puzzles/rideau-sabote/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectIds\": [\"s5\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.expectedSuspectIds", containsInAnyOrder("s5")))
                .andExpect(jsonPath("$.keyRequired").value(false))
                .andExpect(jsonPath("$.explanation", containsString("Thomas Rivière")));
    }

    @Test
    void aWrongAnswerIsCorrectedWithTheExpectedSuspects() throws Exception {
        mockMvc.perform(post("/api/v1/places/puzzles/rideau-sabote/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectIds\": [\"s3\", \"s5\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.expectedSuspectIds", containsInAnyOrder("s5")));
    }

    @Test
    void theDoubleLockMeansTheCulpritHadTheKey() throws Exception {
        mockMvc.perform(post("/api/v1/places/puzzles/double-serrure/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectIds\": []}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.keyRequired").value(true))
                .andExpect(jsonPath("$.reachablePlaceIds", containsInAnyOrder("r1")))
                .andExpect(jsonPath("$.explanation", containsString("avait forcément la clé")));
    }

    @Test
    void anUnknownPuzzleReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/places/puzzles/absente/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectIds\": []}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void anUnknownSuspectReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/places/puzzles/rideau-sabote/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"suspectIds\": [\"s9\"]}"))
                .andExpect(status().isBadRequest());
    }
}
