package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.application.port.in.F7UseCases;
import fr.miage.plottwist.investigation.domain.model.Interference;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/f7")
public class F7Controller {

    private final F7UseCases useCases;

    public F7Controller(F7UseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/interferences")
    public List<InterferenceResponse> interferences(
            @RequestParam(defaultValue = "#AF42") @NotBlank @Size(max = 16) String seed) {
        return useCases.findInterferences(seed).stream().map(InterferenceResponse::from).toList();
    }

    public record InterferenceResponse(String type, String first, String second, String relation) {

        static InterferenceResponse from(Interference interference) {
            return new InterferenceResponse(
                    interference.type().name(),
                    interference.first(),
                    interference.second(),
                    interference.relation().name());
        }
    }
} 

