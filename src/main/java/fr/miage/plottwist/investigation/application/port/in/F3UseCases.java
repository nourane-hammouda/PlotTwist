package fr.miage.plottwist.investigation.application.port.in;

import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.time.Instant;
import java.util.List;

public interface F3UseCases {
    Trace createTrace(
            String seed,
            TraceType type,
            Instant timestamp,
            String source,
            String linkedFact,
            String locationId);

    List<Trace> findTraces(String seed);
}
