package fr.miage.plottwist.investigation.adapter.out.persistence;

import fr.miage.plottwist.investigation.application.port.out.TraceRepository;
import fr.miage.plottwist.investigation.domain.model.Trace;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class SpringTraceRepository implements TraceRepository {
    private final TraceJpaRepository jpa;

    public SpringTraceRepository(TraceJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Trace save(Trace trace) {
        return jpa.save(new TraceEntity(trace)).toDomain();
    }

    @Override
    public List<Trace> findBySeed(String seed) {
        return jpa.findBySeedOrderByTimestampAsc(seed).stream()
                .map(TraceEntity::toDomain)
                .toList();
    }
}
