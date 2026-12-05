package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.investigation.adapter.out.fixture.FixtureClaimSource;
import fr.miage.plottwist.investigation.adapter.out.persistence.SpringTraceRepository;
import fr.miage.plottwist.investigation.adapter.out.persistence.TraceEntity;
import fr.miage.plottwist.investigation.adapter.out.persistence.TraceJpaRepository;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.application.service.F7Service;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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

    @BeforeEach
    void startWithoutTraces() {
        traceJpaRepository.deleteAll();
    }

    @Test
    void reportsTheInterferencesOfTheDemoSeed() throws Exception {
        mockMvc.perform(get("/api/v1/f7/interferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type", is("SOLITUDE_CONTRADICTED_BY_SUSPECT")))
                .andExpect(jsonPath("$[0].relation", is("CONTAINS")))
                .andExpect(jsonPath("$[1].type", is("UBIQUITY")))
                .andExpect(jsonPath("$[1].relation", is("OVERLAPS")));
    }

    @Test
    void addsTheInterferenceCausedByATrace() throws Exception {
        traceRepository.save(new Trace(UUID.randomUUID(), "#AF42", TraceType.ACCESS_BADGE,
                Instant.parse("2026-03-14T21:20:00Z"), "Lecteur de badges",
                "Badge utilisé en loge 3", "loge-3"));

        mockMvc.perform(get("/api/v1/f7/interferences").queryParam("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.type=='SOLITUDE_CONTRADICTED_BY_TRACE')].second",
                        contains("Badge utilisé en loge 3")));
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

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackageClasses = TraceEntity.class)
    @EnableJpaRepositories(basePackageClasses = TraceJpaRepository.class)
    @Import({
        F7Controller.class,
        F7Service.class,
        FixtureClaimSource.class,
        SpringTraceRepository.class
    })
    static class TestApplication {}
}  