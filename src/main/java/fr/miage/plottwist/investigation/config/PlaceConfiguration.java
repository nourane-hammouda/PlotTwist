package fr.miage.plottwist.investigation.config;

import fr.miage.plottwist.investigation.application.port.in.LockedDoorUseCases;
import fr.miage.plottwist.investigation.application.port.in.PlaceQueryPort;
import fr.miage.plottwist.investigation.application.port.out.LockedDoorPuzzleSource;
import fr.miage.plottwist.investigation.application.port.out.PlacePersistencePort;
import fr.miage.plottwist.investigation.application.port.out.SpatialGraphPersistencePort;
import fr.miage.plottwist.investigation.application.service.LockedDoorService;
import fr.miage.plottwist.investigation.application.service.PlaceService;
import fr.miage.plottwist.investigation.domain.algo.LockedDoorSolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PlaceConfiguration {

    @Bean
    public PlaceQueryPort placeQueryPort(PlacePersistencePort placePersistencePort,
                                         SpatialGraphPersistencePort spatialGraphPersistencePort) {
        return new PlaceService(placePersistencePort, spatialGraphPersistencePort);
    }

    @Bean
    public LockedDoorUseCases lockedDoorUseCases(SpatialGraphPersistencePort spatialGraphPersistencePort,
                                                 LockedDoorPuzzleSource lockedDoorPuzzleSource) {
        return new LockedDoorService(spatialGraphPersistencePort, lockedDoorPuzzleSource, new LockedDoorSolver());
    }
}
