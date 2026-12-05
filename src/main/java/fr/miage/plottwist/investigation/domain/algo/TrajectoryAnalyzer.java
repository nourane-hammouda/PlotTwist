package fr.miage.plottwist.investigation.domain.algo;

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

    public List<TravelAssessment> analyze(List<LocationClaim> claims, SpatialGraph graph) {
        Map<String, List<LocationClaim>> claimsBySuspect = new TreeMap<>();
        for (LocationClaim claim : claims) {
            claimsBySuspect.computeIfAbsent(claim.suspectId(), ignored -> new ArrayList<>()).add(claim);
        }

        List<TravelAssessment> assessments = new ArrayList<>();
        Comparator<LocationClaim> chronology = Comparator
                .comparing(LocationClaim::startTime)
                .thenComparing(LocationClaim::endTime)
                .thenComparing(LocationClaim::declarationId);

        claimsBySuspect.values().forEach(suspectClaims -> {
            suspectClaims.sort(chronology);
            for (int index = 1; index < suspectClaims.size(); index++) {
                LocationClaim from = suspectClaims.get(index - 1);
                LocationClaim to = suspectClaims.get(index);
                double availableSeconds = Duration.between(from.endTime(), to.startTime()).toMillis() / 1000.0;
                var route = graph.findShortestRoute(from.placeId(), to.placeId());
                double minimumTravelSeconds = route
                        .map(SpatialRoute::distanceMetres)
                        .map(distance -> distance / walkingSpeedMetresPerSecond)
                        .orElse(0.0);
                boolean samePlace = from.placeId().equals(to.placeId());
                boolean feasible = route.isPresent()
                        && (samePlace || availableSeconds >= minimumTravelSeconds);
                assessments.add(new TravelAssessment(
                        from,
                        to,
                        route,
                        availableSeconds,
                        minimumTravelSeconds,
                        feasible));
            }
        });

        return List.copyOf(assessments);
    }
}
