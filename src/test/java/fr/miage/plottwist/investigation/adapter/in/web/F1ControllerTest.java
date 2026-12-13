package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.PlotTwistApplication;
import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = PlotTwistApplication.class)
@AutoConfigureMockMvc
class F1ControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private F1UseCases useCases;

    @Test
    void exposesTheDeterministicF1FixtureAndGraphSummary() throws Exception {
        mockMvc.perform(get("/api/v1/f1/profiles").param("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder(
                        "Éloïse Varenne",
                        "Gabriel Moreau",
                        "Léonard Faye",
                        "Mina Sorel",
                        "Thomas Rivière")));

        mockMvc.perform(get("/api/v1/f1/graph").param("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suspectCount").value(5))
                .andExpect(jsonPath("$.eventCount").value(7));

        mockMvc.perform(get("/api/v1/f1/events").param("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title == 'Éloïse affirme être seule en loge 3')].placeId")
                        .value(contains("r3")))
                .andExpect(jsonPath("$[?(@.title == 'Gabriel affirme être seul en loge 3')].endsAt")
                        .value(contains("2026-11-24T20:25:00Z")));
    }

    @Test
    void createsAndReadsAnEventWithOptionalPlaceAndEndTime() throws Exception {
        String seed = UUID.randomUUID().toString().substring(0, 16);
        UUID declarer = useCases.createProfile(seed, "F7 declarer", "Witness", "Test profile").id();
        String request = """
                {
                  "title": "F7 interval test",
                  "description": "Event with optional location and end time",
                  "occurredAt": "2026-12-01T10:00:00Z",
                  "endsAt": "2026-12-01T10:30:00Z",
                  "placeId": "r1",
                  "subjectType": "LOCATION",
                  "declaredBy": "%s",
                  "participants": ["%s"]
                }
                """.formatted(declarer, declarer);

        mockMvc.perform(post("/api/v1/f1/events")
                        .param("seed", seed)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placeId").value("r1"))
                .andExpect(jsonPath("$.endsAt").value("2026-12-01T10:30:00Z"));

        mockMvc.perform(get("/api/v1/f1/events").param("seed", seed))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title == 'F7 interval test')].placeId").value(contains("r1")))
                .andExpect(jsonPath("$[?(@.title == 'F7 interval test')].endsAt")
                        .value(contains("2026-12-01T10:30:00Z")));
    }

    @Test
    void creatingAnEventWithoutOptionalFieldsPreservesTheExistingContract() throws Exception {
        String seed = UUID.randomUUID().toString().substring(0, 16);
        UUID declarer = useCases.createProfile(seed, "Legacy declarer", "Witness", "Test profile").id();
        String request = """
                {
                  "title": "Legacy event",
                  "occurredAt": "2026-12-01T11:00:00Z",
                  "subjectType": "ALIBI",
                  "declaredBy": "%s",
                  "participants": ["%s"]
                }
                """.formatted(declarer, declarer);

        mockMvc.perform(post("/api/v1/f1/events")
                        .param("seed", seed)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placeId").value(nullValue()))
                .andExpect(jsonPath("$.endsAt").value(nullValue()));
    }

    @Test
    void rejectsBlankPlaceIdentifiers() throws Exception {
        String seed = UUID.randomUUID().toString().substring(0, 16);
        UUID declarer = useCases.createProfile(seed, "Invalid declarer", "Witness", "Test profile").id();
        String request = """
                {
                  "title": "Invalid place",
                  "occurredAt": "2026-12-01T11:00:00Z",
                  "subjectType": "LOCATION",
                  "declaredBy": "%s",
                  "participants": ["%s"],
                  "placeId": " "
                }
                """.formatted(declarer, declarer);

        mockMvc.perform(post("/api/v1/f1/events")
                        .param("seed", seed)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }
}
