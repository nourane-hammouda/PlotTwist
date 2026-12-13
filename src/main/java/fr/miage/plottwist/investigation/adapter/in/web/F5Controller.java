package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.application.port.in.F5UseCases;
import fr.miage.plottwist.investigation.domain.model.LieMotif;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/f5")
public class F5Controller {
    private final F5UseCases useCases;

    public F5Controller(F5UseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/plots")
    public List<SecondaryPlotResponse> plots(
            @RequestParam(defaultValue = "#AF42") String seed) {
        return useCases.findPlots(seed).stream().map(SecondaryPlotResponse::from).toList();
    }

    @GetMapping("/plots/{id}")
    public SecondaryPlotResponse plot(
            @RequestParam(defaultValue = "#AF42") String seed,
            @PathVariable UUID id) {
        return SecondaryPlotResponse.from(useCases.findPlot(seed, id));
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public List<SecondaryPlotResponse> generate(
            @RequestParam(defaultValue = "#AF42") String seed) {
        return useCases.generatePlots(seed).stream().map(SecondaryPlotResponse::from).toList();
    }

    @GetMapping("/summary")
    public F5UseCases.F5Summary summary(
            @RequestParam(defaultValue = "#AF42") String seed) {
        return useCases.summary(seed);
    }

    public record SecondaryPlotResponse(
            UUID id,
            String seed,
            LieMotif motif,
            UUID initiatorId,
            UUID targetId,
            String title,
            String description,
            List<UUID> suspectPath) {
        static SecondaryPlotResponse from(SecondaryPlot plot) {
            return new SecondaryPlotResponse(
                    plot.id(), plot.seed(), plot.motif(), plot.initiatorId(), plot.targetId(),
                    plot.title(), plot.description(), plot.suspectPath());
        }
    }
}
