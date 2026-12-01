package fr.miage.plottwist.investigation.application.service;

import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.in.F5UseCases;
import fr.miage.plottwist.investigation.application.port.out.SecondaryPlotRepository;
import fr.miage.plottwist.investigation.domain.algo.SecondaryPlotGenerator;
import fr.miage.plottwist.investigation.domain.exception.ResourceNotFoundException;
import fr.miage.plottwist.investigation.domain.model.LieMotif;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import java.util.List;
import java.util.UUID;

public class F5Service implements F5UseCases {
    private final F1UseCases f1UseCases;
    private final SecondaryPlotRepository plots;
    private final SecondaryPlotGenerator generator = new SecondaryPlotGenerator();

    public F5Service(F1UseCases f1UseCases, SecondaryPlotRepository plots) {
        this.f1UseCases = f1UseCases;
        this.plots = plots;
    }

    @Override
    public List<SecondaryPlot> findPlots(String seed) {
        return plots.findBySeed(seed);
    }

    @Override
    public SecondaryPlot findPlot(String seed, UUID id) {
        return plots.findByIdAndSeed(id, seed)
                .orElseThrow(() -> new ResourceNotFoundException("Secondary plot not found: " + id));
    }

    @Override
    public List<SecondaryPlot> generatePlots(String seed) {
        List<SecondaryPlot> existing = plots.findBySeed(seed);
        if (!existing.isEmpty()) {
            return existing;
        }
        List<SecondaryPlot> generated = generator.generate(
                seed, f1UseCases.findProfiles(seed), f1UseCases.findEvents(seed));
        return generated.stream().map(plots::save).toList();
    }

    @Override
    public F5Summary summary(String seed) {
        List<SecondaryPlot> seedPlots = findPlots(seed);
        int theftCount = (int) seedPlots.stream().filter(plot -> plot.motif() == LieMotif.THEFT).count();
        int blackmailCount = (int) seedPlots.stream().filter(plot -> plot.motif() == LieMotif.BLACKMAIL).count();
        return new F5Summary(seedPlots.size(), theftCount, blackmailCount);
    }
}
