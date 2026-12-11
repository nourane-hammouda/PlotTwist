package fr.miage.plottwist.investigation.application.service;

import fr.miage.plottwist.investigation.application.port.in.F7UseCases;
import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.domain.algo.InterferenceDetector;
import fr.miage.plottwist.investigation.domain.model.Claim;
import fr.miage.plottwist.investigation.domain.model.Interference;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.TimeInterval;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceMark;
import java.time.Duration;
import java.util.List;

public class F7Service implements F7UseCases {

    /** Tolérance autour de l'instant d'une trace (cf. spécification, section 5). */
    private static final Duration TRACE_TOLERANCE = Duration.ofMinutes(1);
    private static final Duration DEFAULT_CLAIM_DURATION = Duration.ofMinutes(15);

    private final F1UseCases f1UseCases;
    private final TraceRepository traceRepository;
    private final InterferenceDetector detector = new InterferenceDetector();

    public F7Service(F1UseCases f1UseCases, TraceRepository traceRepository) {
        this.f1UseCases = f1UseCases;
        this.traceRepository = traceRepository;
    }

    @Override
    public List<Interference> findInterferences(String seed) {
        List<Claim> claims = f1UseCases.findEvents(seed).stream()
                .filter(F7Service::isSolitaryLocation)
                .filter(event -> event.placeId() != null)
                .map(F7Service::toClaim)
                .toList();
        List<TraceMark> marks = traceRepository.findBySeed(seed).stream()
                .filter(trace -> trace.locationId() != null)
                .map(F7Service::toMark)
                .toList();
        return detector.detect(claims, marks);
    }

    private static boolean isSolitaryLocation(SubjectiveEvent event) {
        boolean locationOrAlibi = event.subjectType() == SubjectiveEvent.SubjectType.LOCATION
                || event.subjectType() == SubjectiveEvent.SubjectType.ALIBI;
        return locationOrAlibi
                && event.participants().size() == 1
                && event.participants().getFirst().equals(event.declaredBy());
    }

    private static Claim toClaim(SubjectiveEvent event) {
        var end = event.endsAt() == null
                ? event.occurredAt().plus(DEFAULT_CLAIM_DURATION)
                : event.endsAt();
        return new Claim(
                event.declaredBy(),
                PlaceId.of(event.placeId()),
                new TimeInterval(event.occurredAt(), end),
                true,
                event.title());
    }

    private static TraceMark toMark(Trace trace) {
        TimeInterval interval = new TimeInterval(
                trace.timestamp().minus(TRACE_TOLERANCE),
                trace.timestamp().plus(TRACE_TOLERANCE));
        return new TraceMark(PlaceId.of(trace.locationId()), interval, trace.linkedFact());
    }
}   








