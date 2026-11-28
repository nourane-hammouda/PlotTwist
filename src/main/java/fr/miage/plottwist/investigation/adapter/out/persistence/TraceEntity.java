package fr.miage.plottwist.investigation.adapter.out.persistence;

import fr.miage.plottwist.investigation.domain.model.Trace;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "physical_trace")
public class TraceEntity {
    @Id
    private UUID id;

    @Column(nullable = false, length = 16)
    private String seed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TraceType type;

    @Column(name = "occurred_at", nullable = false)
    private Instant timestamp;

    @Column(nullable = false, length = 500)
    private String source;

    @Column(name = "linked_fact", nullable = false, length = 1000)
    private String linkedFact;

    @Column(name = "location_id", length = 120)
    private String locationId;

    protected TraceEntity() {}

    public TraceEntity(Trace trace) {
        this.id = trace.id();
        this.seed = trace.seed();
        this.type = trace.type();
        this.timestamp = trace.timestamp();
        this.source = trace.source();
        this.linkedFact = trace.linkedFact();
        this.locationId = trace.locationId();
    }

    public Trace toDomain() {
        return new Trace(id, seed, type, timestamp, source, linkedFact, locationId);
    }
}
