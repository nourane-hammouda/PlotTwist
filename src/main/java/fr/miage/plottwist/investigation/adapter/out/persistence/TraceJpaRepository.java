package fr.miage.plottwist.investigation.adapter.out.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TraceJpaRepository extends JpaRepository<TraceEntity, UUID> {
    List<TraceEntity> findBySeedOrderByTimestampAsc(String seed);
}
