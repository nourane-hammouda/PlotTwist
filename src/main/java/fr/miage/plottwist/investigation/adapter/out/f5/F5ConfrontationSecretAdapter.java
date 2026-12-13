package fr.miage.plottwist.investigation.adapter.out.f5;

import fr.miage.plottwist.investigation.application.port.in.F1UseCases;
import fr.miage.plottwist.investigation.application.port.in.F5UseCases;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository;
import fr.miage.plottwist.investigation.application.port.out.F4DeclarationRepository.F4DeclarationRecord;
import fr.miage.plottwist.investigation.application.port.out.F8FixtureSource;
import fr.miage.plottwist.investigation.application.port.out.SecretSource;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecret;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecretType;
import fr.miage.plottwist.investigation.domain.model.ConfrontationProfile;
import fr.miage.plottwist.investigation.domain.model.LieMotif;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import fr.miage.plottwist.investigation.domain.model.SuspectProfile;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class F5ConfrontationSecretAdapter implements SecretSource {
    private final F1UseCases f1UseCases;
    private final F5UseCases f5UseCases;
    private final F4DeclarationRepository declarations;
    private final F8FixtureSource fixture;

    public F5ConfrontationSecretAdapter(
            F1UseCases f1UseCases,
            F5UseCases f5UseCases,
            F4DeclarationRepository declarations,
            F8FixtureSource fixture) {
        this.f1UseCases = f1UseCases;
        this.f5UseCases = f5UseCases;
        this.declarations = declarations;
        this.fixture = fixture;
    }

    @Override
    public List<ConfrontationSecret> findBySeedAndSuspectId(String seed, String suspectId) {
        List<ConfrontationProfile> activeProfiles = fixture.findProfilesBySeed(seed);
        if (activeProfiles.isEmpty()) {
            return List.of();
        }

        List<F4DeclarationRecord> f4Records = declarations.findBySeed(seed);
        List<SuspectProfile> f1Profiles = f1UseCases.findProfiles(seed);
        Map<String, String> nameByF8Id = new HashMap<>();
        Map<String, String> f8IdByName = new HashMap<>();
        f4Records.forEach(record -> {
            nameByF8Id.putIfAbsent(record.suspectId(), record.suspectName());
            f8IdByName.putIfAbsent(record.suspectName(), record.suspectId());
        });

        Map<String, UUID> f1IdByName = new HashMap<>();
        f1Profiles.forEach(profile -> f1IdByName.putIfAbsent(profile.name(), profile.id()));

        Map<String, UUID> activeF1Ids = new HashMap<>();
        activeProfiles.forEach(profile -> {
            String name = nameByF8Id.get(profile.suspectId());
            UUID f1Id = name == null ? null : f1IdByName.get(name);
            if (f1Id == null) {
                throw new IllegalStateException(
                        "Impossible de relier le profil F8 " + profile.suspectId() + " à un profil F1.");
            }
            activeF1Ids.put(profile.suspectId(), f1Id);
        });

        UUID requestedF1Id = activeF1Ids.get(suspectId);
        if (requestedF1Id == null) {
            return List.of();
        }

        Map<UUID, String> f8IdByF1Id = new HashMap<>();
        f1Profiles.forEach(profile -> {
            String f8Id = f8IdByName.get(profile.name());
            if (f8Id != null) {
                f8IdByF1Id.putIfAbsent(profile.id(), f8Id);
            }
        });
        Set<UUID> activeIds = Set.copyOf(activeF1Ids.values());

        return f5UseCases.findPlots(seed).stream()
                .filter(plot -> plot.suspectPath().contains(requestedF1Id))
                .filter(plot -> plot.suspectPath().stream()
                        .filter(activeIds::contains)
                        .distinct()
                        .count() > 1)
                .sorted(Comparator.comparingInt((SecondaryPlot plot) -> plot.suspectPath().size())
                        .thenComparing(SecondaryPlot::title)
                        .thenComparing(plot -> plot.id().toString()))
                .findFirst()
                .map(plot -> toSecret(plot, f8IdByF1Id))
                .map(List::of)
                .orElseGet(List::of);
    }

    private static ConfrontationSecret toSecret(SecondaryPlot plot, Map<UUID, String> f8IdByF1Id) {
        List<String> participants = plot.suspectPath().stream()
                .map(id -> {
                    String f8Id = f8IdByF1Id.get(id);
                    if (f8Id == null) {
                        throw new IllegalStateException(
                                "Le complot F5 " + plot.id() + " référence un suspect absent des déclarations F4 : "
                                        + id);
                    }
                    return f8Id;
                })
                .toList();
        ConfrontationSecretType type = switch (plot.motif()) {
            case THEFT -> ConfrontationSecretType.VOL;
            case BLACKMAIL -> ConfrontationSecretType.CHANTAGE;
        };
        return new ConfrontationSecret(type, plot.title(), plot.description(), participants, true, true);
    }
}
