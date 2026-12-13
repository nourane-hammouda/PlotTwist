package fr.miage.plottwist.investigation.adapter.in.web;

import fr.miage.plottwist.investigation.application.port.in.F6UseCases;
import fr.miage.plottwist.investigation.application.port.in.F6UseCases.TrajectoryView;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = {
        "http://localhost:8000", "http://127.0.0.1:8000",
        "http://localhost:8001", "http://127.0.0.1:8001"
})
@RequestMapping("/api/v1/f6")
public class F6Controller {
    private final F6UseCases useCases;

    public F6Controller(F6UseCases useCases) {
        this.useCases = useCases;
    }

    @GetMapping("/trajectories")
    public List<TrajectoryView> getTrajectories() {
        return useCases.analyzeTrajectories();
    }
}
