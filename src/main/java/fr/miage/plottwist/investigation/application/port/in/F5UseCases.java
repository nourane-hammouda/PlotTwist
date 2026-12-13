package fr.miage.plottwist.investigation.application.port.in;

import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import java.util.List;
import java.util.UUID;

public interface F5UseCases {
    List<SecondaryPlot> findPlots(String seed);

    SecondaryPlot findPlot(String seed, UUID id);

    List<SecondaryPlot> generatePlots(String seed);

    record F5Summary(int plotCount, int theftCount, int blackmailCount) {}

    F5Summary summary(String seed);
}
