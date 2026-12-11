package fr.miage.plottwist.investigation.config;

import fr.miage.plottwist.investigation.application.port.in.F4UseCases;
import fr.miage.plottwist.investigation.application.port.in.F6UseCases;
import fr.miage.plottwist.investigation.application.port.in.PlaceQueryPort;
import fr.miage.plottwist.investigation.application.service.F6Service;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class F6Configuration {
    @Bean
    public F6UseCases f6UseCases(F4UseCases f4UseCases, PlaceQueryPort placeQueryPort) {
        return new F6Service(f4UseCases, placeQueryPort);
    }
}
