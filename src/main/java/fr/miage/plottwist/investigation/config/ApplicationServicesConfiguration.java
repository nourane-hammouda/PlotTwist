package fr.miage.plottwist.investigation.config;

import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.in.F3UseCases;
import fr.miage.plottwist.investigation.application.port.in.F4UseCases;
import fr.miage.plottwist.investigation.application.port.in.F7UseCases;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository;
import fr.miage.plottwist.investigation.application.port.out.F4GroundTruthRepository;
import fr.miage.plottwist.investigation.application.port.out.SubjectiveEventRepository;
import fr.miage.plottwist.investigation.application.port.out.SuspectProfileRepository;
import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.application.service.F1Service;
import fr.miage.plottwist.investigation.application.service.F3Service;
import fr.miage.plottwist.investigation.application.service.F4Service;
import fr.miage.plottwist.investigation.application.service.F7Service;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Déclare les services applicatifs F1, F3, F4 et F7. La couche application reste
 * indépendante de Spring (cf. ArchitectureHexagonaleTest), comme F5, F6 et F8.
 */
@Configuration
public class ApplicationServicesConfiguration {

    @Bean
    public F1UseCases f1UseCases(SuspectProfileRepository profiles, SubjectiveEventRepository events) {
        return new F1Service(profiles, events);
    }

    @Bean
    public F3UseCases f3UseCases(TraceRepository traces) {
        return new F3Service(traces);
    }

    @Bean
    public F4UseCases f4UseCases(F4DeclarationRepository declarations, F4GroundTruthRepository groundTruth) {
        return new F4Service(declarations, groundTruth);
    }

    @Bean
    public F7UseCases f7UseCases(F1UseCases f1UseCases, TraceRepository traces) {
        return new F7Service(f1UseCases, traces);
    }
}
