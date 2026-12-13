package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.investigation.adapter.out.persistence.SpringTraceRepository;
import fr.miage.plottwist.investigation.adapter.out.persistence.TraceEntity;
import fr.miage.plottwist.investigation.adapter.out.persistence.TraceJpaRepository;
import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.application.service.F7Service;
import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        classes = F7ApiIntegrationTest.TestApplication.class,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:f7;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.flyway.enabled=false"
        })
@AutoConfigureMockMvc
class F7ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TraceRepository traceRepository;

    @Autowired
    private TraceJpaRepository traceJpaRepository;

    @Autowired
    private F1UseCases f1UseCases;

    @BeforeEach
    void startWithoutTraces() {
        traceJpaRepository.deleteAll();
        reset(f1UseCases);
        when(f1UseCases.findEvents("#AF42")).thenReturn(demoEvents());
        when(f1UseCases.findEvents("F7-UNKNOWN")).thenReturn(List.of());
    }

    @Test
    void reportsInterferencesFromF1Alibis() throws Exception {
        mockMvc.perform(get("/api/v1/f7/interferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type", is("SOLITUDE_CONTRADICTED_BY_SUSPECT")))
                .andExpect(jsonPath("$[0].relation", is("CONTAINS")))
                .andExpect(jsonPath("$[0].first", is("Éloïse affirme être seule en loge 3")))
                .andExpect(jsonPath("$[0].second", is("Gabriel affirme être seul en loge 3")));
    }

    @Test
    void addsInterferencesCausedByATraceAgainstBothSolitudeClaims() throws Exception {
        traceRepository.save(new Trace(UUID.randomUUID(), "#AF42", TraceType.ACCESS_BADGE,
                Instant.parse("2026-11-24T20:20:00Z"), "Lecteur de badges",
                "Badge utilisé en loge 3", "loge-3"));

        mockMvc.perform(get("/api/v1/f7/interferences").queryParam("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.type=='SOLITUDE_CONTRADICTED_BY_TRACE')]", hasSize(2)))
                .andExpect(jsonPath("$[?(@.type=='SOLITUDE_CONTRADICTED_BY_TRACE')].second",
                        contains("Badge utilisé en loge 3", "Badge utilisé en loge 3")));
    }

    @Test
    void returnsAnEmptyListForAnUnknownSeed() throws Exception {
        mockMvc.perform(get("/api/v1/f7/interferences").queryParam("seed", "F7-UNKNOWN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsASeedLongerThanSixteenCharacters() throws Exception {
        mockMvc.perform(get("/api/v1/f7/interferences").queryParam("seed", "12345678901234567"))
                .andExpect(status().isBadRequest());
    }

    private static List<SubjectiveEvent> demoEvents() {
        UUID eloise = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID gabriel = UUID.fromString("00000000-0000-0000-0000-000000000002");
        return List.of(
                new SubjectiveEvent(
                        UUID.randomUUID(),
                        "#AF42",
                        "Éloïse affirme être seule en loge 3",
                        null,
                        Instant.parse("2026-11-24T20:00:00Z"),
                        SubjectiveEvent.SubjectType.ALIBI,
                        eloise,
                        List.of(eloise),
                        "loge-3",
                        Instant.parse("2026-11-24T20:30:00Z")),
                new SubjectiveEvent(
                        UUID.randomUUID(),
                        "#AF42",
                        "Gabriel affirme être seul en loge 3",
                        null,
                        Instant.parse("2026-11-24T20:15:00Z"),
                        SubjectiveEvent.SubjectType.ALIBI,
                        gabriel,
                        List.of(gabriel),
                        "loge-3",
                        Instant.parse("2026-11-24T20:25:00Z")));
    }

    @TestConfiguration
    static class F1TestConfiguration {
        @Bean
        F1UseCases f1UseCases() {
            return mock(F1UseCases.class);
        }
    }

    @Configuration
    @EnableAutoConfiguration
    @EntityScan(basePackageClasses = TraceEntity.class)
    @EnableJpaRepositories(basePackageClasses = TraceJpaRepository.class)
    @Import({
        F7Controller.class,
        F7Service.class,
        SpringTraceRepository.class,
        F1TestConfiguration.class
    })
    static class TestApplication {}
}  