package fr.miage.plottwist.investigation.adapter.out.fixture;

import fr.miage.plottwist.investigation.application.port.out.ClaimSource;
import fr.miage.plottwist.investigation.domain.model.Claim;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.TimeInterval;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Déclarations de démonstration pour la graine #AF42, en attendant que F1 fournisse
 * un lieu et une heure de fin. Les UUID sont des valeurs provisoires.
 */
@Component
public class FixtureClaimSource implements ClaimSource {

    private static final String DEMO_SEED = "#AF42";
    private static final Instant T0 = Instant.parse("2026-03-14T21:00:00Z");
    private static final UUID ELOISE = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID GABRIEL = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID MINA = UUID.fromString("00000000-0000-0000-0000-000000000003");

    @Override
    public List<Claim> findBySeed(String seed) {
        if (!DEMO_SEED.equals(seed)) {
            return List.of();
        }
        return List.of(
                claim(ELOISE, "loge-3", 0, 30, true, "Éloïse se dit seule en loge 3 (21:00-21:30)"),
                claim(GABRIEL, "loge-3", 15, 25, false, "Gabriel déclare être en loge 3 (21:15-21:25)"),
                claim(MINA, "scene", 40, 60, false, "Mina déclare être à la scène (21:40-22:00)"),
                claim(MINA, "regie", 50, 70, false, "Mina déclare être en régie (21:50-22:10)"));
    }

    private static Claim claim(UUID who, String place, int startMinute, int endMinute, boolean alone, String label) {
        TimeInterval interval = new TimeInterval(
                T0.plusSeconds(startMinute * 60L), T0.plusSeconds(endMinute * 60L));
        return new Claim(who, PlaceId.of(place), interval, alone, label);
    }
}
