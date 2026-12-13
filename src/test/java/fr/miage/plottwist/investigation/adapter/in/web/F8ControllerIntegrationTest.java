package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.investigation.adapter.out.f5.F5ConfrontationSecretAdapter;
import fr.miage.plottwist.investigation.adapter.out.memory.InMemoryF8FixtureAdapter;
import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.in.F5UseCases;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository.F4DeclarationRecord;
import fr.miage.plottwist.investigation.config.F4Fixture;
import fr.miage.plottwist.investigation.config.F8Configuration;
import fr.miage.plottwist.investigation.domain.model.LieMotif;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import fr.miage.plottwist.investigation.domain.model.SuspectProfile;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(classes = F8ControllerIntegrationTest.TestApplication.class)
@AutoConfigureMockMvc
class F8ControllerIntegrationTest {
    private static final String ELOISE = "s1";
    private static final String GABRIEL = "s2";
    private static final String THOMAS = "s5";

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void resetFixtureState() throws Exception {
        mockMvc.perform(post("/api/v1/f8/reset"))
                .andExpect(status().isOk());
    }

    @Test
    void returnsTheThreeConfrontableSuspectsAndTheirInitialState() throws Exception {
        mockMvc.perform(get("/api/v1/f8/suspects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id", is("s1")))
                .andExpect(jsonPath("$[0].name", is("Éloïse Varenne")))
                .andExpect(jsonPath("$[0].state", is("ASSURE")))
                .andExpect(jsonPath("$[0].composure", is(12)))
                .andExpect(jsonPath("$[0].activeVersionId", is("principal")))
                .andExpect(jsonPath("$[0].activeVersion", hasSize(1)));
    }

    @Test
    void returnsTheFifteenReproducibleAf42TracesWithTheirTargetSuspects() throws Exception {
        mockMvc.perform(get("/api/v1/f8/traces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(15)))
                .andExpect(jsonPath("$[0].type", is("ACCESS_BADGE")))
                .andExpect(jsonPath("$[0].subjectSuspectId", is(ELOISE)))
                .andExpect(jsonPath("$[1].subjectSuspectId", is(ELOISE)))
                .andExpect(jsonPath("$[2].subjectSuspectId", is(ELOISE)))
                .andExpect(jsonPath("$[3].subjectSuspectId", is(ELOISE)))
                .andExpect(jsonPath("$[4].subjectSuspectId", is(ELOISE)))
                .andExpect(jsonPath("$[5].subjectSuspectId", is(ELOISE)))
                .andExpect(jsonPath("$[6].subjectSuspectId", is(GABRIEL)))
                .andExpect(jsonPath("$[7].subjectSuspectId", is(GABRIEL)))
                .andExpect(jsonPath("$[8].subjectSuspectId", is(GABRIEL)))
                .andExpect(jsonPath("$[9].subjectSuspectId", is(GABRIEL)))
                .andExpect(jsonPath("$[10].subjectSuspectId", is(THOMAS)))
                .andExpect(jsonPath("$[11].subjectSuspectId", is(THOMAS)))
                .andExpect(jsonPath("$[12].subjectSuspectId", is(THOMAS)))
                .andExpect(jsonPath("$[13].subjectSuspectId", is(THOMAS)))
                .andExpect(jsonPath("$[14].subjectSuspectId", is(THOMAS)))
                .andExpect(jsonPath("$[0].timestamp", is("2026-11-24T20:12:00Z")))
                .andExpect(jsonPath("$[0].locationName", is("La scène")))
                .andExpect(jsonPath("$[6].timestamp", is("2026-11-24T20:16:00Z")))
                .andExpect(jsonPath("$[10].timestamp", is("2026-11-24T20:15:00Z")));
    }

    @Test
    void returnsTheConfrontationProgressAndConfessionDetails() throws Exception {
        postEvidence("f8-af42-badge-scene-2112")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state", is("SUR_LA_DEFENSIVE")))
                .andExpect(jsonPath("$.composure", is(10)))
                .andExpect(jsonPath("$.activeVersionId", is("eloise-repli-1")));

        postEvidence("f8-af42-badge-scene-2116")
                .andExpect(jsonPath("$.assessment", is("COMPATIBLE")))
                .andExpect(jsonPath("$.composure", is(10.5)));
        postEvidence("f8-af42-trace-loge-2124")
                .andExpect(jsonPath("$.activeVersionId", is("eloise-repli-2")));
        postEvidence("f8-af42-badge-scene-2126")
                .andExpect(jsonPath("$.versionsExhausted", is(true)))
                .andExpect(jsonPath("$.lastVersionId", is("eloise-repli-2")))
                .andExpect(jsonPath("$.lastVersion[1].contradicted", is(true)))
                .andExpect(jsonPath("$.reply", is("Je n'ai plus rien à dire.")));
        postEvidence("f8-af42-glass-scene-2127")
                .andExpect(jsonPath("$.state", is("AVEU_PARTIEL")))
                .andExpect(jsonPath("$.revealedSecret.type", is("VOL")))
                .andExpect(jsonPath("$.revealedSecret.title", is("La bijouterie disparue")))
                .andExpect(jsonPath("$.revealedSecret.provisional", is(true)))
                .andExpect(jsonPath("$.revealedSecret.participants[0]", is("Gabriel Moreau")))
                .andExpect(jsonPath("$.revealedSecret.participants[1]", is("Éloïse Varenne")))
                .andExpect(jsonPath("$.revealedSecret.description", nullValue()));
        postEvidence("f8-af42-trace-scene-2128")
                .andExpect(jsonPath("$.state", is("AVEU_COMPLET")))
                .andExpect(jsonPath("$.revealedSecret.description",
                        is("Un bijou précieux manque et la déclaration protège son véritable détenteur.")));

        mockMvc.perform(get("/api/v1/f8/suspects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].journal", hasSize(6)))
                .andExpect(jsonPath("$[0].journal[0].traceSource", is("Empreinte sur le rideau")))
                .andExpect(jsonPath("$[0].journal[0].suspectName", is("Éloïse Varenne")));
    }

    @Test
    void evidenceAboutEloiseCannotExhaustGabrielsTrueF4Version() throws Exception {
        postConfrontation("s2", traceId("f8-af42-badge-scene-2116"))
                .andExpect(jsonPath("$.assessment", is("OFF_TOPIC")))
                .andExpect(jsonPath("$.state", is("ASSURE")))
                .andExpect(jsonPath("$.activeVersionId", is("principal")))
                .andExpect(jsonPath("$.versionsExhausted", is(false)));
        postConfrontation("s2", traceId("f8-af42-trace-loge-2124"))
                .andExpect(jsonPath("$.assessment", is("OFF_TOPIC")))
                .andExpect(jsonPath("$.activeVersionId", is("principal")))
                .andExpect(jsonPath("$.versionsExhausted", is(false)));
        postConfrontation("s2", traceId("f8-af42-badge-scene-2126"))
                .andExpect(jsonPath("$.assessment", is("OFF_TOPIC")))
                .andExpect(jsonPath("$.state", is("ASSURE")))
                .andExpect(jsonPath("$.activeVersionId", is("principal")))
                .andExpect(jsonPath("$.versionsExhausted", is(false)));

        postConfrontation("s5", traceId("f8-af42-badge-scene-2126"))
                .andExpect(jsonPath("$.assessment", is("OFF_TOPIC")))
                .andExpect(jsonPath("$.state", is("ASSURE")));
        postConfrontation("s5", traceId("f8-af42-glass-scene-2127"))
                .andExpect(jsonPath("$.state", is("FERME")));
    }

    @Test
    void gabrielCanBeConfrontedWithHisOwnEvidenceUntilHeRevealsTheSecondarySecret() throws Exception {
        postConfrontation(GABRIEL, traceId("f8-af42-gabriel-badge-scene-2116"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessment", is("CONTRADICTION")))
                .andExpect(jsonPath("$.composure", is(6)))
                .andExpect(jsonPath("$.activeVersionId", is("gabriel-repli-1")));
        postConfrontation(GABRIEL, traceId("f8-af42-gabriel-trace-loge-2121"))
                .andExpect(jsonPath("$.assessment", is("CONTRADICTION")))
                .andExpect(jsonPath("$.composure", is(5)))
                .andExpect(jsonPath("$.versionsExhausted", is(true)));
        postConfrontation(GABRIEL, traceId("f8-af42-gabriel-glass-foyer-2122"))
                .andExpect(jsonPath("$.state", is("AVEU_PARTIEL")))
                .andExpect(jsonPath("$.revealedSecret.title", is("La bijouterie disparue")))
                .andExpect(jsonPath("$.nextParticipantId", is(ELOISE)));
        postConfrontation(GABRIEL, traceId("f8-af42-gabriel-trace-foyer-2123"))
                .andExpect(jsonPath("$.state", is("AVEU_COMPLET")));
    }

    @Test
    void thomasCanBeConfrontedWithHisOwnEvidenceAndHisComposureDoesNotGoBelowZero() throws Exception {
        postConfrontation(THOMAS, traceId("f8-af42-thomas-trace-coulisses-2115"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessment", is("CONTRADICTION")))
                .andExpect(jsonPath("$.composure", is(5)))
                .andExpect(jsonPath("$.activeVersionId", is("thomas-repli-1")));
        postConfrontation(THOMAS, traceId("f8-af42-thomas-badge-foyer-2116"))
                .andExpect(jsonPath("$.versionsExhausted", is(true)))
                .andExpect(jsonPath("$.composure", is(4)));
        postConfrontation(THOMAS, traceId("f8-af42-thomas-glass-foyer-2117"))
                .andExpect(jsonPath("$.state", is("SUR_LA_DEFENSIVE")))
                .andExpect(jsonPath("$.composure", is(3)));
        postConfrontation(THOMAS, traceId("f8-af42-thomas-trace-foyer-2118"))
                .andExpect(jsonPath("$.state", is("AVEU_PARTIEL")))
                .andExpect(jsonPath("$.composure", is(2)));
        postConfrontation(THOMAS, traceId("f8-af42-thomas-badge-foyer-2119"))
                .andExpect(jsonPath("$.state", is("AVEU_COMPLET")))
                .andExpect(jsonPath("$.composure", is(1)))
                .andExpect(jsonPath("$.revealedSecret.title", is("Le vol du badge")))
                .andExpect(jsonPath("$.revealedSecret.participants[0]", is("Léonard Faye")))
                .andExpect(jsonPath("$.revealedSecret.participants[1]", is("Gabriel Moreau")))
                .andExpect(jsonPath("$.revealedSecret.participants[2]", is("Éloïse Varenne")))
                .andExpect(jsonPath("$.revealedSecret.participants[3]", is("Thomas Rivière")));
    }

    @Test
    void resetRestoresAllSuspectsAndUnknownResourcesReturnNotFound() throws Exception {
        postEvidence("f8-af42-badge-scene-2112")
                .andExpect(jsonPath("$.state", is("SUR_LA_DEFENSIVE")));

        mockMvc.perform(post("/api/v1/f8/reset"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reset", is(true)))
                .andExpect(jsonPath("$.suspectCount", is(3)));
        mockMvc.perform(get("/api/v1/f8/suspects"))
                .andExpect(jsonPath("$[0].state", is("ASSURE")))
                .andExpect(jsonPath("$[0].composure", is(12)))
                .andExpect(jsonPath("$[0].activeVersionId", is("principal")))
                .andExpect(jsonPath("$[0].journal", hasSize(0)));

        postConfrontation("unknown", traceId("f8-af42-badge-scene-2112"))
                .andExpect(status().isNotFound());
        postConfrontation(ELOISE, UUID.randomUUID())
                .andExpect(status().isNotFound());
    }

    private ResultActions postEvidence(String fixtureId) throws Exception {
        return postConfrontation(ELOISE, traceId(fixtureId));
    }

    private ResultActions postConfrontation(String suspectId, UUID traceId) throws Exception {
        return mockMvc.perform(post("/api/v1/f8/confrontations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "suspectId": "%s",
                          "traceId": "%s"
                        }
                        """.formatted(suspectId, traceId)));
    }

    private UUID traceId(String fixtureId) {
        return UUID.nameUUIDFromBytes(fixtureId.getBytes(StandardCharsets.UTF_8));
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class F8TestConfiguration {
        private static final UUID F1_ELOISE = UUID.fromString("00000000-0000-0000-0000-000000000001");
        private static final UUID F1_GABRIEL = UUID.fromString("00000000-0000-0000-0000-000000000002");
        private static final UUID F1_LEONARD = UUID.fromString("00000000-0000-0000-0000-000000000003");
        private static final UUID F1_MINA = UUID.fromString("00000000-0000-0000-0000-000000000004");
        private static final UUID F1_THOMAS = UUID.fromString("00000000-0000-0000-0000-000000000005");

        @Bean
        F1UseCases f1UseCases() {
            F1UseCases useCases = mock(F1UseCases.class);
            when(useCases.findProfiles(F4Fixture.SEED)).thenReturn(List.of(
                    profile(F1_ELOISE, "Éloïse Varenne"),
                    profile(F1_GABRIEL, "Gabriel Moreau"),
                    profile(F1_LEONARD, "Léonard Faye"),
                    profile(F1_MINA, "Mina Sorel"),
                    profile(F1_THOMAS, "Thomas Rivière")));
            return useCases;
        }

        @Bean
        F5UseCases f5UseCases() {
            F5UseCases useCases = mock(F5UseCases.class);
            when(useCases.findPlots(F4Fixture.SEED)).thenReturn(List.of(
                    plot("La bijouterie disparue", LieMotif.THEFT,
                            "Un bijou précieux manque et la déclaration protège son véritable détenteur.",
                            F1_GABRIEL, F1_ELOISE),
                    plot("Le vol du badge", LieMotif.THEFT,
                            "Un badge a été dérobé et le mensonge dissimule le passage des suspects.",
                            F1_LEONARD, F1_GABRIEL, F1_ELOISE, F1_THOMAS),
                    plot("Le secret familial", LieMotif.BLACKMAIL,
                            "Un secret personnel est utilisé pour contrôler les déclarations d'un autre suspect.",
                            F1_GABRIEL, F1_MINA),
                    plot("La menace de Mina", LieMotif.BLACKMAIL,
                            "Une menace fait pression sur le témoin pour qu'il garde le silence.",
                            F1_LEONARD, F1_GABRIEL, F1_ELOISE)));
            return useCases;
        }

        @Bean
        F4DeclarationRepository f4DeclarationRepository() {
            List<F4DeclarationRecord> fixture = List.of(
                    declaration("d1", "s1", "Éloïse Varenne", "r3", "La loge 3", "21:00", "21:30", true),
                    declaration("d2", "s2", "Gabriel Moreau", "r3", "La loge 3", "21:15", "21:25", false),
                    declaration("d3", "s3", "Léonard Faye", "r4", "La régie", "21:00", "21:30", false),
                    declaration("d4", "s4", "Mina Sorel", "r1", "La scène", "21:40", "22:00", false),
                    declaration("d5", "s5", "Thomas Rivière", "r1", "La scène", "21:10", "21:20", false));
            return new F4DeclarationRepository() {
                @Override
                public List<F4DeclarationRecord> findBySeed(String seed) {
                    return F4Fixture.SEED.equals(seed) ? fixture : List.of();
                }

                @Override
                public Optional<F4DeclarationRecord> findByIdAndSeed(String id, String seed) {
                    return findBySeed(seed).stream()
                            .filter(record -> record.id().equals(id))
                            .findFirst();
                }
            };
        }

        private static SuspectProfile profile(UUID id, String name) {
            return new SuspectProfile(id, F4Fixture.SEED, name, "Témoin", "Profil de test");
        }

        private static SecondaryPlot plot(
                String title,
                LieMotif motif,
                String description,
                UUID... path) {
            List<UUID> suspectPath = List.of(path);
            return new SecondaryPlot(
                    UUID.nameUUIDFromBytes(title.getBytes(StandardCharsets.UTF_8)),
                    F4Fixture.SEED,
                    motif,
                    suspectPath.getFirst(),
                    suspectPath.getLast(),
                    title,
                    description,
                    suspectPath);
        }

        private static F4DeclarationRecord declaration(
                String id,
                String suspectId,
                String suspectName,
                String placeId,
                String placeName,
                String startTime,
                String endTime,
                boolean claimsAlone) {
            return new F4DeclarationRecord(
                    id,
                    suspectId,
                    suspectName,
                    placeId,
                    placeName,
                    LocalTime.parse(startTime),
                    LocalTime.parse(endTime),
                    claimsAlone);
        }
    }

    @Configuration
    @EnableAutoConfiguration(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        JpaRepositoriesAutoConfiguration.class,
        FlywayAutoConfiguration.class
    })
    @Import({
        F8Controller.class,
        F8ExceptionHandler.class,
        F8Configuration.class,
        F5ConfrontationSecretAdapter.class,
        InMemoryF8FixtureAdapter.class,
        F8TestConfiguration.class
    })
    static class TestApplication {}
}
