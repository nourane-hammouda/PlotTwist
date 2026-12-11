package fr.miage.plottwist.investigation.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecondaryPlotJpaRepository extends JpaRepository<SecondaryPlotEntity, UUID> {
    List<SecondaryPlotEntity> findBySeedOrderByIdAsc(String seed);

    Optional<SecondaryPlotEntity> findByIdAndSeed(UUID id, String seed);
}
