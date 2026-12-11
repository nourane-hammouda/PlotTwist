package fr.miage.plottwist.investigation.application.service;

import fr.miage.plottwist.investigation.application.port.in.F7UseCases;
import fr.miage.plottwist.investigation.application.port.out.ClaimSource;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.domain.algo.InterferenceDetector;
import fr.miage.plottwist.investigation.domain.model.Claim;
import fr.miage.plottwist.investigation.domain.model.Interference;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.TimeInterval;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceMark;
import java.time.Duration;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class F7Service implements F7UseCases {

    /** Tolérance autour de l'instant d'une trace (cf. spécification, section 5). */
    private static final Duration TRACE_TOLERANCE = Duration.ofMinutes(1);

    private final ClaimSource claimSource;
    private final TraceRepository traceRepository;
    private final InterferenceDetector detector = new InterferenceDetector();

    public F7Service(ClaimSource claimSource, TraceRepository traceRepository) {
        this.claimSource = claimSource;
        this.traceRepository = traceRepository;
    }

    @Override
    public List<Interference> findInterferences(String seed) {
        List<Claim> claims = claimSource.findBySeed(seed);
        List<TraceMark> marks = traceRepository.findBySeed(seed).stream()
                .filter(trace -> trace.locationId() != null)
                .map(F7Service::toMark)
                .toList();
        return detector.detect(claims, marks);
    }

    private static TraceMark toMark(Trace trace) {
        TimeInterval interval = new TimeInterval(
                trace.timestamp().minus(TRACE_TOLERANCE),
                trace.timestamp().plus(TRACE_TOLERANCE));
        return new TraceMark(PlaceId.of(trace.locationId()), interval, trace.linkedFact());
    }
}   








