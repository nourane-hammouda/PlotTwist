package fr.miage.plottwist.investigation.application.service;

import fr.miage.plottwist.investigation.application.port.in.F3UseCases;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class F3Service implements F3UseCases {
    private final TraceRepository traces;

    public F3Service(TraceRepository traces) {
        this.traces = traces;
    }

    @Override
    public Trace createTrace(
            String seed,
            TraceType type,
            Instant timestamp,
            String source,
            String linkedFact,
            String locationId) {
        return traces.save(new Trace(
                UUID.randomUUID(), seed, type, timestamp, source, linkedFact, locationId));
    }

    @Override
    public List<Trace> findTraces(String seed) {
        return traces.findBySeed(seed);
    }
}
