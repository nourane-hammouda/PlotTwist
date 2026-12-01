package fr.miage.plottwist.investigation.application.port.out;

import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SecondaryPlotRepository {
    SecondaryPlot save(SecondaryPlot plot);

    List<SecondaryPlot> findBySeed(String seed);

    Optional<SecondaryPlot> findByIdAndSeed(UUID id, String seed);
}
