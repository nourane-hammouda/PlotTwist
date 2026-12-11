package fr.miage.plottwist.investigation.config;

import fr.miage.plottwist.investigation.application.port.in.F8UseCases;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository;
import fr.miage.plottwist.investigation.application.port.out.F8FixtureSource;
import fr.miage.plottwist.investigation.application.port.out.SecretSource;
import fr.miage.plottwist.investigation.application.service.F8Service;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class F8Configuration {
    /** Date de référence de la soirée #AF42 (spec F8 §3). */
    static final LocalDate AF42_REFERENCE_DATE = LocalDate.of(2026, 11, 24);
    /** Fuseau de l'enquête (spec F8 §3). */
    static final ZoneId AF42_TIME_ZONE = ZoneId.of("Europe/Paris");

    @Bean
    public F8UseCases f8UseCases(
            F4DeclarationRepository declarations,
            F8FixtureSource fixture,
            SecretSource secrets) {
        return new F8Service(
                declarations,
                fixture,
                secrets,
                F4Fixture.SEED,
                AF42_REFERENCE_DATE,
                AF42_TIME_ZONE);
    }
}
