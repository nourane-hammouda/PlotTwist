package fr.miage.plottwist.investigation.adapter.out.persistence;

import fr.miage.plottwist.investigation.application.port.out.SecondaryPlotRepository;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class SpringSecondaryPlotRepository implements SecondaryPlotRepository {
    private final SecondaryPlotJpaRepository jpa;

    public SpringSecondaryPlotRepository(SecondaryPlotJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public void replaceBySeed(String seed, List<SecondaryPlot> plots) {
        if (plots.stream().anyMatch(plot -> !seed.equals(plot.seed()))) {
            throw new IllegalArgumentException("All secondary plots must belong to the requested seed");
        }
        List<SecondaryPlotEntity> existing = jpa.findBySeedOrderByIdAsc(seed);
        Set<UUID> generatedIds = plots.stream()
                .map(SecondaryPlot::id)
                .collect(Collectors.toSet());
        jpa.deleteAll(existing.stream()
                .filter(plot -> !generatedIds.contains(plot.getId()))
                .toList());
        jpa.saveAll(plots.stream().map(plot -> new SecondaryPlotEntity(
                plot.id(), plot.seed(), plot.motif(), plot.initiatorId(), plot.targetId(),
                plot.title(), plot.description(), plot.suspectPath())).toList());
    }

    @Override
    public List<SecondaryPlot> findBySeed(String seed) {
        return jpa.findBySeedOrderByIdAsc(seed).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<SecondaryPlot> findByIdAndSeed(UUID id, String seed) {
        return jpa.findByIdAndSeed(id, seed).map(this::toDomain);
    }

    private SecondaryPlot toDomain(SecondaryPlotEntity entity) {
        return new SecondaryPlot(
                entity.getId(), entity.getSeed(), entity.getMotif(),
                entity.getInitiatorId(), entity.getTargetId(), entity.getTitle(),
                entity.getDescription(), entity.getSuspectPath());
    }
}
