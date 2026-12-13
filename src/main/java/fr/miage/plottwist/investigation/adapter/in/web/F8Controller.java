package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.application.port.in.F8UseCases;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/f8")
public class F8Controller {
    private final F8UseCases useCases;

    public F8Controller(F8UseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/suspects")
    public List<F8UseCases.SuspectView> getSuspects() {
        return useCases.findSuspects();
    }

    @GetMapping("/traces")
    public List<F8UseCases.TraceView> getTraces() {
        return useCases.findTraces();
    }

    @PostMapping("/confrontations")
    public F8UseCases.ConfrontationResponse postConfrontation(
            @Valid @RequestBody ConfrontationRequest request) {
        return useCases.confront(request.suspectId(), request.traceId());
    }

    @PostMapping("/reset")
    public F8UseCases.ResetView reset() {
        return useCases.reset();
    }

    public record ConfrontationRequest(
            @NotBlank String suspectId,
            @NotNull UUID traceId) {}
}
