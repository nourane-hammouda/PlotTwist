package fr.miage.plottwist.investigation.adapter.out.memory;

import fr.miage.plottwist.investigation.application.port.out.F8FixtureSource;
import fr.miage.plottwist.investigation.application.port.out.SecretSource;
import fr.miage.plottwist.investigation.domain.model.ConfrontationProfile;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecret;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecretType;
import fr.miage.plottwist.investigation.domain.model.ConfrontationTrace;
import fr.miage.plottwist.investigation.domain.model.ConfrontationVersion;
import fr.miage.plottwist.investigation.domain.model.Declaration;
import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class InMemoryF8FixtureAdapter implements F8FixtureSource, SecretSource {
    private static final String SEED = "#AF42";
    private static final String ELOISE = "s1";
    private static final String GABRIEL = "s2";
    private static final String THOMAS = "s5";
    private static final Map<String, String> LOCATION_NAMES = Map.of(
            "r1", "La scène",
            "r2", "Les coulisses",
            "r3", "La loge 3",
            "r4", "La régie",
            "foyer", "Le foyer");

    private final List<ConfrontationProfile> profiles = List.of(
            new ConfrontationProfile(
                    ELOISE,
                    List.of(
                            version(
                                    "eloise-repli-1",
                                    declaration(ELOISE, "r1", "21:00", "21:20"),
                                    declaration(ELOISE, "foyer", "21:20", "21:30")),
                            version(
                                    "eloise-repli-2",
                                    declaration(ELOISE, "r1", "21:00", "21:20"),
                                    declaration(ELOISE, "r3", "21:20", "21:30"))),
                    decimal("12"),
                    decimal("4"),
                    multipliers("2", "3", "2"),
                    decimal("-1"),
                    3,
                    true),
            new ConfrontationProfile(
                    GABRIEL,
                    List.of(version(
                            "gabriel-repli-1",
                            declaration(GABRIEL, "r1", "21:15", "21:25"),
                            declaration(GABRIEL, "r3", "21:25", "21:30"))),
                    decimal("8"),
                    decimal("3"),
                    multipliers("2", "2", "1"),
                    decimal("1"),
                    4,
                    true),
            new ConfrontationProfile(
                    THOMAS,
                    List.of(version(
                            "thomas-repli-1",
                            declaration(THOMAS, "r2", "21:10", "21:20"))),
                    decimal("6"),
                    decimal("2"),
                    multipliers("1", "1", "1"),
                    decimal("1"),
                    2,
                    true));

    private final List<ConfrontationTrace> traces = List.of(
            evidence(ELOISE, "f8-af42-badge-scene-2112", TraceType.ACCESS_BADGE, "2026-11-24T20:12:00Z",
                    "Badge du couloir des artistes", "Le badge d'Éloïse a ouvert l'accès à la scène.", "r1"),
            evidence(ELOISE, "f8-af42-badge-scene-2116", TraceType.ACCESS_BADGE, "2026-11-24T20:16:00Z",
                    "Lecteur de la scène", "Une seconde ouverture du badge est enregistrée sur la scène.", "r1"),
            evidence(ELOISE, "f8-af42-trace-loge-2124", TraceType.PHYSICAL_TRACE, "2026-11-24T20:24:00Z",
                    "Poussière de velours", "Des fibres de la loge 3 sont relevées sur la poignée.", "r3"),
            evidence(ELOISE, "f8-af42-badge-scene-2126", TraceType.ACCESS_BADGE, "2026-11-24T20:26:00Z",
                    "Registre électronique", "Un accès à la scène est confirmé après le changement de version.", "r1"),
            evidence(ELOISE, "f8-af42-glass-scene-2127", TraceType.BROKEN_GLASS, "2026-11-24T20:27:00Z",
                    "Éclat de verre", "Un éclat portant une trace récente est retrouvé sur la scène.", "r1"),
            evidence(ELOISE, "f8-af42-trace-scene-2128", TraceType.PHYSICAL_TRACE, "2026-11-24T20:28:00Z",
                    "Empreinte sur le rideau", "Une empreinte récente est relevée près du rideau de scène.", "r1"),
            evidence(GABRIEL, "f8-af42-gabriel-badge-scene-2116", TraceType.ACCESS_BADGE,
                    "2026-11-24T20:16:00Z", "Badge de la régie", "Le badge associé à Gabriel ouvre l'accès à la scène.", "r1"),
            evidence(GABRIEL, "f8-af42-gabriel-trace-loge-2121", TraceType.PHYSICAL_TRACE,
                    "2026-11-24T20:21:00Z", "Fibres près de la loge", "Des fibres de velours sont relevées près de la loge 3.", "r3"),
            evidence(GABRIEL, "f8-af42-gabriel-glass-foyer-2122", TraceType.BROKEN_GLASS,
                    "2026-11-24T20:22:00Z", "Éclat dans le foyer", "Un éclat provenant de la scène est retrouvé dans le foyer.", "foyer"),
            evidence(GABRIEL, "f8-af42-gabriel-trace-foyer-2123", TraceType.PHYSICAL_TRACE,
                    "2026-11-24T20:23:00Z", "Trace dans le foyer", "Une trace relie le foyer au passage vers la scène.", "foyer"),
            evidence(THOMAS, "f8-af42-thomas-trace-coulisses-2115", TraceType.PHYSICAL_TRACE,
                    "2026-11-24T20:15:00Z", "Poussière de colophane", "Des traces de colophane mènent du piano vers les coulisses.", "r2"),
            evidence(THOMAS, "f8-af42-thomas-badge-foyer-2116", TraceType.ACCESS_BADGE,
                    "2026-11-24T20:16:00Z", "Lecteur du foyer", "Un accès est enregistré dans le foyer pendant le créneau du piano.", "foyer"),
            evidence(THOMAS, "f8-af42-thomas-glass-foyer-2117", TraceType.BROKEN_GLASS,
                    "2026-11-24T20:17:00Z", "Éclat près du foyer", "Un éclat de verre est retrouvé près de l'accès au foyer.", "foyer"),
            evidence(THOMAS, "f8-af42-thomas-trace-foyer-2118", TraceType.PHYSICAL_TRACE,
                    "2026-11-24T20:18:00Z", "Empreinte dans le foyer", "Une empreinte récente traverse le foyer vers les coulisses.", "foyer"),
            evidence(THOMAS, "f8-af42-thomas-badge-foyer-2119", TraceType.ACCESS_BADGE,
                    "2026-11-24T20:19:00Z", "Second relevé du foyer", "Un second accès est confirmé dans le foyer.", "foyer"));

    private final Map<String, List<ConfrontationSecret>> secrets = Map.of(
            ELOISE,
            List.of(new ConfrontationSecret(
                    ConfrontationSecretType.VOL,
                    "Le vol caché",
                    "Secret provisoire : Gabriel a dérobé un objet précieux avec l'aide d'Éloïse. Leur mensonge sur leurs déplacements sert à cacher leur passage. L'objet et le récit définitif seront validés jeudi avec Nourane.",
                    List.of(GABRIEL, ELOISE),
                    true,
                    true)),
            GABRIEL,
            List.of(new ConfrontationSecret(
                    ConfrontationSecretType.VOL,
                    "Le vol caché",
                    "Secret provisoire : Gabriel a dérobé un objet précieux avec l'aide d'Éloïse. Leur mensonge sur leurs déplacements sert à cacher leur passage. L'objet et le récit définitif seront validés jeudi avec Nourane.",
                    List.of(GABRIEL, ELOISE),
                    true,
                    true)),
            THOMAS,
            List.of(new ConfrontationSecret(
                    ConfrontationSecretType.VOL,
                    "Les partitions disparues",
                    "Secret provisoire de la fixture : Thomas a dissimulé des partitions pour empêcher leur vente. Le détail narratif sera validé jeudi avec Nourane.",
                    List.of(THOMAS),
                    true,
                    true)));

    @Override
    public List<ConfrontationProfile> findProfilesBySeed(String seed) {
        return SEED.equals(seed) ? profiles : List.of();
    }

    @Override
    public List<ConfrontationTrace> findTracesBySeed(String seed) {
        return SEED.equals(seed) ? traces : List.of();
    }

    @Override
    public String findLocationNameBySeedAndId(String seed, String locationId) {
        if (!SEED.equals(seed)) {
            return null;
        }
        return LOCATION_NAMES.get(locationId);
    }

    @Override
    public List<ConfrontationSecret> findBySeedAndSuspectId(String seed, String suspectId) {
        if (!SEED.equals(seed)) {
            return List.of();
        }
        return secrets.getOrDefault(suspectId, List.of());
    }

    private static ConfrontationVersion version(String id, Declaration... declarations) {
        return new ConfrontationVersion(id, List.of(declarations));
    }

    private static Declaration declaration(String suspectId, String locationId, String start, String end) {
        return new Declaration(
                suspectId,
                locationId,
                LocalTime.parse(start),
                LocalTime.parse(end),
                false);
    }

    private static ConfrontationTrace evidence(
            String suspectId,
            String id,
            TraceType type,
            String timestamp,
            String source,
            String linkedFact,
            String locationId) {
        Trace trace = new Trace(
                UUID.nameUUIDFromBytes(id.getBytes(StandardCharsets.UTF_8)),
                SEED,
                type,
                Instant.parse(timestamp),
                source,
                linkedFact,
                locationId);
        return new ConfrontationTrace(trace, suspectId);
    }

    private static BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }

    private static Map<TraceType, BigDecimal> multipliers(
            String accessBadge,
            String brokenGlass,
            String physicalTrace) {
        EnumMap<TraceType, BigDecimal> values = new EnumMap<>(TraceType.class);
        values.put(TraceType.ACCESS_BADGE, decimal(accessBadge));
        values.put(TraceType.BROKEN_GLASS, decimal(brokenGlass));
        values.put(TraceType.PHYSICAL_TRACE, decimal(physicalTrace));
        return values;
    }
}
