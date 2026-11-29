package fr.miage.plottwist.investigation.config;

import fr.miage.plottwist.investigation.application.port.in.PlaceQueryPort;
import fr.miage.plottwist.investigation.application.port.out.PlacePersistencePort;
import fr.miage.plottwist.investigation.application.port.out.SpatialGraphPersistencePort;
import fr.miage.plottwist.investigation.application.service.PlaceService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PlaceConfiguration {

    @Bean
    public PlaceQueryPort placeQueryPort(PlacePersistencePort placePersistencePort,
                                         SpatialGraphPersistencePort spatialGraphPersistencePort) {
        return new PlaceService(placePersistencePort, spatialGraphPersistencePort);
    }
}
