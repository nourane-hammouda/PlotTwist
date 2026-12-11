package fr.miage.plottwist.investigation.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.investigation.application.port.in.F6UseCases;
import fr.miage.plottwist.investigation.application.port.in.F6UseCases.TrajectoryView;
import fr.miage.plottwist.investigation.domain.exception.PlaceNotFoundException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class F6ControllerTest {
    private final F6UseCases useCases = mock(F6UseCases.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new F6Controller(useCases))
                .setControllerAdvice(new F6ExceptionHandler())
                .build();
    }

    @Test
    void getTrajectories_returnsConflictWhenADeclarationReferencesAnUnknownPlace() throws Exception {
        when(useCases.analyzeTrajectories()).thenThrow(new PlaceNotFoundException("r9"));

        mockMvc.perform(get("/api/v1/f6/trajectories"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Données d'enquête incohérentes"))
                .andExpect(jsonPath("$.detail").value(containsString("r9")));
    }

    @Test
    void getTrajectories_returnsShortestPathAndFeasibility() throws Exception {
        when(useCases.analyzeTrajectories()).thenReturn(List.of(new TrajectoryView(
                "s4",
                "Mina Sorel",
                "d3",
                "r1",
                "La scène",
                "21:40",
                "22:00",
                "d4",
                "r4",
                "La régie",
                "21:50",
                "22:10",
                List.of("r1", "r2", "r4"),
                true,
                14.0,
                -600.0,
                10.0,
                false)));

        mockMvc.perform(get("/api/v1/f6/trajectories").header("Origin", "http://localhost:8000"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:8000"))
                .andExpect(jsonPath("$[0].suspectName").value("Mina Sorel"))
                .andExpect(jsonPath("$[0].routePlaceIds[1]").value("r2"))
                .andExpect(jsonPath("$[0].availableSeconds").value(-600.0))
                .andExpect(jsonPath("$[0].feasible").value(false));
    }
}
