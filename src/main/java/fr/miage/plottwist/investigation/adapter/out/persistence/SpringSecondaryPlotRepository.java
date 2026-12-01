package fr.miage.plottwist.investigation.adapter.out.persistence;

import fr.miage.plottwist.investigation.application.port.out.SecondaryPlotRepository;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class SpringSecondaryPlotRepository implements SecondaryPlotRepository {
    private final SecondaryPlotJpaRepository jpa;

    public SpringSecondaryPlotRepository(SecondaryPlotJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public SecondaryPlot save(SecondaryPlot plot) {
        jpa.save(new SecondaryPlotEntity(
                plot.id(), plot.seed(), plot.motif(), plot.initiatorId(), plot.targetId(),
                plot.title(), plot.description(), plot.suspectPath()));
        return plot;
    }

    @Override
    public List<SecondaryPlot> findBySeed(String seed) {
        return jpa.findBySeed(seed).stream().map(this::toDomain).toList();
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
