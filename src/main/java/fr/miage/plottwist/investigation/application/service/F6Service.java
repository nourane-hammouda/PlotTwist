package fr.miage.plottwist.investigation.application.service;

import fr.miage.plottwist.investigation.application.port.in.F4UseCases;
import fr.miage.plottwist.investigation.application.port.in.F4UseCases.DeclarationView;
import fr.miage.plottwist.investigation.application.port.in.F6UseCases;
import fr.miage.plottwist.investigation.application.port.in.F6UseCases.TrajectoryView;
import fr.miage.plottwist.investigation.application.port.in.PlaceQueryPort;
import fr.miage.plottwist.investigation.domain.algo.TrajectoryAnalyzer;
import fr.miage.plottwist.investigation.domain.model.LocationClaim;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.SpatialRoute;
import fr.miage.plottwist.investigation.domain.model.TravelAssessment;
import java.time.LocalTime;
import java.util.List;

public class F6Service implements F6UseCases {
    private static final double WALKING_SPEED_METRES_PER_SECOND = 1.4;

    private final F4UseCases declarations;
    private final PlaceQueryPort places;
    private final TrajectoryAnalyzer analyzer =
            new TrajectoryAnalyzer(WALKING_SPEED_METRES_PER_SECOND);

    public F6Service(F4UseCases declarations, PlaceQueryPort places) {
        this.declarations = declarations;
        this.places = places;
    }

    @Override
    public List<TrajectoryView> analyzeTrajectories() {
        List<LocationClaim> claims = declarations.findDeclarations().stream()
                .map(this::toLocationClaim)
                .toList();

        return analyzer.analyze(claims, places.loadSpatialGraph()).stream()
                .map(this::toView)
                .toList();
    }

    private LocationClaim toLocationClaim(DeclarationView declaration) {
        return new LocationClaim(
                declaration.id(),
                declaration.suspectId(),
                declaration.suspectName(),
                PlaceId.of(declaration.placeId()),
                declaration.placeName(),
                LocalTime.parse(declaration.startTime()),
                LocalTime.parse(declaration.endTime()));
    }

    private TrajectoryView toView(TravelAssessment assessment) {
        SpatialRoute route = assessment.route().orElse(null);
        return new TrajectoryView(
                assessment.from().suspectId(),
                assessment.from().suspectName(),
                assessment.from().declarationId(),
                assessment.from().placeId().value(),
                assessment.from().placeName(),
                assessment.from().startTime().toString(),
                assessment.from().endTime().toString(),
                assessment.to().declarationId(),
                assessment.to().placeId().value(),
                assessment.to().placeName(),
                assessment.to().startTime().toString(),
                assessment.to().endTime().toString(),
                route == null
                        ? List.of()
                        : route.places().stream().map(place -> place.id().value()).toList(),
                route != null,
                route == null ? null : route.distanceMetres(),
                assessment.availableSeconds(),
                route == null ? null : assessment.minimumTravelSeconds(),
                assessment.feasible());
    }
}
