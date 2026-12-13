package fr.miage.plottwist.investigation.domain.algo;

import fr.miage.plottwist.investigation.domain.exception.PlaceNotFoundException;
import fr.miage.plottwist.investigation.domain.model.LocationClaim;
import fr.miage.plottwist.investigation.domain.model.SpatialGraph;
import fr.miage.plottwist.investigation.domain.model.SpatialRoute;
import fr.miage.plottwist.investigation.domain.model.TravelAssessment;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class TrajectoryAnalyzer {
    private final double walkingSpeedMetresPerSecond;

    public TrajectoryAnalyzer(double walkingSpeedMetresPerSecond) {
        if (!Double.isFinite(walkingSpeedMetresPerSecond) || walkingSpeedMetresPerSecond <= 0) {
            throw new IllegalArgumentException("Walking speed must be finite and strictly positive");
        }
        this.walkingSpeedMetresPerSecond = walkingSpeedMetresPerSecond;
    }

    /**
     * Évalue les déplacements successifs de chaque suspect.
     *
     * @throws PlaceNotFoundException si une déclaration référence une pièce absente du plan
     */
    public List<TravelAssessment> analyze(List<LocationClaim> claims, SpatialGraph graph) {
        Map<String, List<LocationClaim>> claimsBySuspect = new TreeMap<>();
        for (LocationClaim claim : claims) {
            if (!graph.containsPlace(claim.placeId())) {
                throw new PlaceNotFoundException(claim.placeId().value());
            }
            claimsBySuspect.computeIfAbsent(claim.suspectId(), ignored -> new ArrayList<>()).add(claim);
        }

        List<TravelAssessment> assessments = new ArrayList<>();
        Comparator<LocationClaim> chronology = Comparator
                .comparing(LocationClaim::startTime)
                .thenComparing(LocationClaim::endTime)
                .thenComparing(LocationClaim::declarationId);

        claimsBySuspect.values().forEach(suspectClaims -> {
            suspectClaims.sort(chronology);
            for (int toIndex = 1; toIndex < suspectClaims.size(); toIndex++) {
                LocationClaim to = suspectClaims.get(toIndex);
                List<LocationClaim> overlappingClaims = suspectClaims.subList(0, toIndex).stream()
                        .filter(from -> from.startTime().isBefore(to.endTime())
                                && to.startTime().isBefore(from.endTime()))
                        .toList();

                List<LocationClaim> conflictingClaims = overlappingClaims.stream()
                        .filter(from -> !from.placeId().equals(to.placeId()))
                        .toList();
                if (!conflictingClaims.isEmpty()) {
                    conflictingClaims.forEach(from -> assessments.add(assess(from, to, graph)));
                    continue;
                }
                if (!overlappingClaims.isEmpty()) {
                    LocationClaim samePlace = overlappingClaims.stream()
                            .max(Comparator.comparing(LocationClaim::endTime)
                                    .thenComparing(LocationClaim::startTime)
                                    .thenComparing(LocationClaim::declarationId))
                            .orElseThrow();
                    assessments.add(assess(samePlace, to, graph));
                    continue;
                }

                suspectClaims.subList(0, toIndex).stream()
                        .filter(from -> !from.endTime().isAfter(to.startTime()))
                        .max(Comparator.comparing(LocationClaim::endTime)
                                .thenComparing(LocationClaim::startTime)
                                .thenComparing(LocationClaim::declarationId))
                        .ifPresent(from -> assessments.add(assess(from, to, graph)));
            }
        });

        return List.copyOf(assessments);
    }

    private TravelAssessment assess(LocationClaim from, LocationClaim to, SpatialGraph graph) {
        double availableSeconds = Duration.between(from.endTime(), to.startTime()).toMillis() / 1000.0;
        var route = graph.findShortestRoute(from.placeId(), to.placeId());
        double minimumTravelSeconds = route
                .map(SpatialRoute::distanceMetres)
                .map(distance -> distance / walkingSpeedMetresPerSecond)
                .orElse(0.0);
        boolean samePlace = from.placeId().equals(to.placeId());
        boolean feasible = route.isPresent()
                && (samePlace || availableSeconds >= minimumTravelSeconds);
        return new TravelAssessment(
                from,
                to,
                route,
                availableSeconds,
                minimumTravelSeconds,
                feasible);
    }
}
