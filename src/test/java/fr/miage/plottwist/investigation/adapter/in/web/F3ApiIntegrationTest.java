package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.investigation.adapter.out.persistence.SpringTraceRepository;
import fr.miage.plottwist.investigation.adapter.out.persistence.TraceEntity;
import fr.miage.plottwist.investigation.adapter.out.persistence.TraceJpaRepository;
import fr.miage.plottwist.investigation.application.service.F3Service;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        classes = F3ApiIntegrationTest.TestApplication.class,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:f3;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.jpa.hibernate.ddl-auto=validate",
            "spring.flyway.enabled=true"
        })
@AutoConfigureMockMvc
class F3ApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsAndReadsTraceForSeed() throws Exception {
        String seed = "F3-" + UUID.randomUUID().toString().substring(0, 8);

        mockMvc.perform(post("/api/v1/f3/traces")
                        .queryParam("seed", seed)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "ACCESS_BADGE",
                                  "timestamp": "2026-11-20T21:30:00Z",
                                  "source": "lecteur de badge porte B",
                                  "linkedFact": "la porte du bureau a été ouverte",
                                  "locationId": "bureau"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.seed", is(seed)))
                .andExpect(jsonPath("$.type", is("ACCESS_BADGE")))
                .andExpect(jsonPath("$.timestamp", is("2026-11-20T21:30:00Z")));

        mockMvc.perform(get("/api/v1/f3/traces").queryParam("seed", seed))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].linkedFact", is("la porte du bureau a été ouverte")))
                .andExpect(jsonPath("$[0].locationId", is("bureau")));
    }

    @Test
    void usesF1DefaultSeedWhenQueryParameterIsOmitted() throws Exception {
        mockMvc.perform(post("/api/v1/f3/traces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "PHYSICAL_TRACE",
                                  "timestamp": "2026-11-20T21:30:00Z",
                                  "source": "trace de pas",
                                  "linkedFact": "passage détecté"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.seed", is("#AF42")));

        mockMvc.perform(get("/api/v1/f3/traces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].seed", is("#AF42")));
    }

    @Test
    void rejectsInvalidTraceRequest() throws Exception {
        mockMvc.perform(post("/api/v1/f3/traces")
                        .queryParam("seed", "F3-INVALID")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "ACCESS_BADGE",
                                  "timestamp": "2026-11-20T21:30:00Z",
                                  "source": " ",
                                  "linkedFact": "fait lié"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackageClasses = TraceEntity.class)
    @EnableJpaRepositories(basePackageClasses = TraceJpaRepository.class)
    @Import({
        F3Controller.class,
        F3ExceptionHandler.class,
        F3Service.class,
        SpringTraceRepository.class
    })
    static class TestApplication {}
}
