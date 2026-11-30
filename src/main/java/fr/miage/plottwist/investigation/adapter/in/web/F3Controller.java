package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.application.port.in.F3UseCases;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/f3")
public class F3Controller {
    private final F3UseCases useCases;

    public F3Controller(F3UseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/traces")
    public List<TraceResponse> traces(
            @RequestParam(defaultValue = "#AF42") @NotBlank @Size(max = 16) String seed) {
        return useCases.findTraces(seed).stream().map(TraceResponse::from).toList();
    }

    @PostMapping("/traces")
    @ResponseStatus(HttpStatus.CREATED)
    public TraceResponse createTrace(
            @RequestParam(defaultValue = "#AF42") @NotBlank @Size(max = 16) String seed,
            @Valid @RequestBody CreateTraceRequest request) {
        return TraceResponse.from(useCases.createTrace(
                seed,
                request.type(),
                request.timestamp(),
                request.source(),
                request.linkedFact(),
                request.locationId()));
    }

    public record CreateTraceRequest(
            @NotNull TraceType type,
            @NotNull Instant timestamp,
            @NotBlank @Size(max = 500) String source,
            @NotBlank @Size(max = 1000) String linkedFact,
            @Size(max = 120) String locationId) {}

    public record TraceResponse(
            UUID id,
            String seed,
            TraceType type,
            Instant timestamp,
            String source,
            String linkedFact,
            String locationId) {
        static TraceResponse from(Trace trace) {
            return new TraceResponse(
                    trace.id(),
                    trace.seed(),
                    trace.type(),
                    trace.timestamp(),
                    trace.source(),
                    trace.linkedFact(),
                    trace.locationId());
        }
    }
}
