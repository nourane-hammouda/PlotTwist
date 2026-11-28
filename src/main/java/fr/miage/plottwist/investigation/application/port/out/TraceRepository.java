package fr.miage.plottwist.investigation.application.port.out;

import fr.miage.plottwist.investigation.domain.model.Trace;
import java.util.List;

public interface TraceRepository {
    Trace save(Trace trace);

    List<Trace> findBySeed(String seed);
}
