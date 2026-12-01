package fr.miage.plottwist.investigation.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.plottwist.PlotTwistApplication;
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

    @Test
    void generatesAndExposesTwoSecondaryPlots() throws Exception {
        mockMvc.perform(post("/api/v1/f5/generate").param("seed", "#AF42"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[*].motif").value(org.hamcrest.Matchers.hasItems("THEFT", "BLACKMAIL")));

        mockMvc.perform(get("/api/v1/f5/summary").param("seed", "#AF42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plotCount").value(4))
                .andExpect(jsonPath("$.theftCount").value(2))
                .andExpect(jsonPath("$.blackmailCount").value(2));
    }
}
