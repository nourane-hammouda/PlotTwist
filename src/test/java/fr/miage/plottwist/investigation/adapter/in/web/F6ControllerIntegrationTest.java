package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Sql("/sql/af42-fixture.sql")
class F6ControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void distinguishesDistanceLimitedJourneysFromF4IntervalConflicts() throws Exception {
        mockMvc.perform(get("/api/v1/f6/trajectories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.fromDeclarationId == 'd5' && @.toDeclarationId == 'd7')].distanceMetres",
                        org.hamcrest.Matchers.hasItem(14.0)))
                .andExpect(jsonPath("$[?(@.fromDeclarationId == 'd5' && @.toDeclarationId == 'd7')].availableSeconds",
                        org.hamcrest.Matchers.hasItem(10.0)))
                .andExpect(jsonPath("$[?(@.fromDeclarationId == 'd5' && @.toDeclarationId == 'd7')].feasible",
                        org.hamcrest.Matchers.hasItem(true)))
                .andExpect(jsonPath("$[?(@.fromDeclarationId == 'd7' && @.toDeclarationId == 'd8')].availableSeconds",
                        org.hamcrest.Matchers.hasItem(1.0)))
                .andExpect(jsonPath("$[?(@.fromDeclarationId == 'd7' && @.toDeclarationId == 'd8')].feasible",
                        org.hamcrest.Matchers.hasItem(false)))
                .andExpect(jsonPath("$[?(@.fromDeclarationId == 'd3' && @.toDeclarationId == 'd4')].availableSeconds",
                        org.hamcrest.Matchers.hasItem(-600.0)));
    }
}
