package fr.miage.plottwist.investigation.application.port.in;

import java.util.List;

public interface F6UseCases {
    List<TrajectoryView> analyzeTrajectories();

    record TrajectoryView(
            String suspectId,
            String suspectName,
            String fromDeclarationId,
            String fromPlaceId,
            String fromPlaceName,
            String fromStartTime,
            String fromEndTime,
            String toDeclarationId,
            String toPlaceId,
            String toPlaceName,
            String toStartTime,
            String toEndTime,
            List<String> routePlaceIds,
            boolean routeFound,
            Double distanceMetres,
            double availableSeconds,
            Double minimumTravelSeconds,
            boolean feasible) {
        public TrajectoryView {
            routePlaceIds = List.copyOf(routePlaceIds);
        }
    }
}
