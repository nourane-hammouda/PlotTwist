package fr.miage.plottwist.investigation.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "fr.miage.plottwist.investigation")
class ArchitectureHexagonaleTest {

    @ArchTest
    static final ArchRule leDomaineRestePur = noClasses()
            .that().resideInAPackage("fr.miage.plottwist.investigation.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "fr.miage.plottwist.investigation.application..",
                    "fr.miage.plottwist.investigation.adapter..",
                    "org.springframework..",
                    "jakarta.persistence.."
            );

    @ArchTest
    static final ArchRule lApplicationIgnoreLesAdaptateurs = noClasses()
            .that().resideInAPackage("fr.miage.plottwist.investigation.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "fr.miage.plottwist.investigation.adapter..",
                    "org.springframework..",
                    "jakarta.persistence.."
            );
}
