package fr.miage.plottwist.investigation.config;

import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.SuspectProfile;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class F1Fixture {
    public static final String SEED = "#AF42";

    @Bean
    CommandLineRunner loadF1Fixture(F1UseCases useCases) {
        return args -> {
            if (!useCases.findProfiles(SEED).isEmpty()) {
                return;
            }

            SuspectProfile eloise = useCases.createProfile(SEED,
                    "Éloïse Varenne", "Première danseuse",
                    "Elle affirme avoir quitté le théâtre avant le dernier acte.");
            SuspectProfile gabriel = useCases.createProfile(SEED,
                    "Gabriel Moreau", "Régisseur lumière",
                    "Il contrôlait seul les lumières et les accès aux coulisses.");
            SuspectProfile leonard = useCases.createProfile(SEED,
                    "Léonard Faye", "Directeur artistique",
                    "La victime menaçait de révéler une affaire de plagiat.");
            SuspectProfile mina = useCases.createProfile(SEED,
                    "Mina Sorel", "Costumière",
                    "Elle connaît les passages dissimulés derrière la scène.");
            SuspectProfile thomas = useCases.createProfile(SEED,
                    "Thomas Rivière", "Pianiste",
                    "Il est resté au piano pendant presque toute la représentation.");

            createEvent(useCases, eloise.id(), List.of(eloise.id(), gabriel.id()),
                    "Éloïse affirme être restée seule", "Éloïse dit n'avoir rencontré personne.", "ALIBI");
            createEvent(useCases, gabriel.id(), List.of(gabriel.id(), mina.id()),
                    "Gabriel voit Mina dans la galerie", "Gabriel déclare avoir croisé Mina à 21 h.", "ACTIVITY");
            createEvent(useCases, mina.id(), List.of(mina.id(), thomas.id(), eloise.id()),
                    "Mina évoque une conversation", "Mina affirme avoir parlé avec Éloïse et Thomas.", "RELATION");
            createEvent(useCases, thomas.id(), List.of(thomas.id()),
                    "Thomas rappelle sa présence au piano",
                    "Thomas affirme être resté au piano pendant la représentation.", "LOCATION");
            createEvent(useCases, leonard.id(), List.of(leonard.id(), gabriel.id()),
                    "Léonard évoque une répétition",
                    "Léonard affirme avoir aperçu Gabriel près des coulisses.", "ACTIVITY");
        };
    }

    private void createEvent(
            F1UseCases useCases,
            UUID declaredBy,
            List<UUID> participants,
            String title,
            String description,
            String subjectType) {
        useCases.createEvent(
                SEED,
                title,
                description,
                Instant.parse("2026-11-24T20:30:00Z"),
                SubjectiveEvent.SubjectType.valueOf(subjectType),
                declaredBy,
                participants);
    }
}
