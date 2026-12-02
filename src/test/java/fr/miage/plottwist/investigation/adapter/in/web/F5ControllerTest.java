package fr.miage.plottwist.investigation.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.PlotTwistApplication;
import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.out.SecondaryPlotRepository;
import fr.miage.plottwist.investigation.domain.model.LieMotif;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = PlotTwistApplication.class)
@AutoConfigureMockMvc
class F5ControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private F1UseCases f1UseCases;

    @Autowired
    private SecondaryPlotRepository plots;

    @Test
    void generatesAndExposesFourSecondaryPlots() throws Exception {
        mockMvc.perform(post("/api/v1/f5/generate").param("seed", "#AF42"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[*].motif").value(org.hamcrest.Matchers.hasItems("THEFT", "BLACKMAIL")));

        mockMvc.perform(get("/api/v1/f5/summary").param("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plotCount").value(4))
                .andExpect(jsonPath("$.theftCount").value(2))
                .andExpect(jsonPath("$.blackmailCount").value(2));

        mockMvc.perform(get("/api/v1/f5/plots").param("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void reportsASeedScopedNotFoundProblemForUnknownPlots() throws Exception {
        mockMvc.perform(get("/api/v1/f5/plots/{id}", "00000000-0000-0000-0000-000000000001")
                        .param("seed", "#AF42"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    @Test
    void repositoryReplacementRemovesStalePlotsAndTheirPaths() {
        List<UUID> path = f1UseCases.findProfiles("#AF42").stream()
                .limit(2)
                .map(profile -> profile.id())
                .toList();
        SecondaryPlot plot = new SecondaryPlot(
                UUID.randomUUID(), "F5TEST", LieMotif.THEFT, path.getFirst(), path.getLast(),
                "Test plot", "A test-only secondary plot", path);

        plots.replaceBySeed("F5TEST", List.of(plot));
        assertThat(plots.findBySeed("F5TEST")).containsExactly(plot);

        plots.replaceBySeed("F5TEST", List.of());
        assertThat(plots.findBySeed("F5TEST")).isEmpty();
    }
}
