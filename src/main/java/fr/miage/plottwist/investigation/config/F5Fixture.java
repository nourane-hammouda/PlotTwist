package fr.miage.plottwist.investigation.config;

import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.in.F5UseCases;
import fr.miage.plottwist.investigation.application.port.out.SecondaryPlotRepository;
import fr.miage.plottwist.investigation.application.service.F5Service;
import org.springframework.context.annotation.DependsOn;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class F5Fixture {
    @Bean
    @DependsOn("loadF1Fixture")
    F5UseCases f5UseCases(F1UseCases f1UseCases, SecondaryPlotRepository plots) {
        return new F5Service(f1UseCases, plots);
    }

    @Bean
    @DependsOn("loadF1Fixture")
    CommandLineRunner loadF5Fixture(F5UseCases useCases) {
        return args -> useCases.generatePlots("#AF42");
    }
}
