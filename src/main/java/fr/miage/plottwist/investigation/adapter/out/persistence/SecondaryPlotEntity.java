package fr.miage.plottwist.investigation.adapter.out.persistence;

import fr.miage.plottwist.investigation.domain.model.LieMotif;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "f5_secondary_plot")
public class SecondaryPlotEntity {
    @Id
    private UUID id;

    @Column(nullable = false, length = 16)
    private String seed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LieMotif motif;

    @Column(name = "initiator_id", nullable = false)
    private UUID initiatorId;

    @Column(name = "target_id", nullable = false)
    private UUID targetId;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "f5_secondary_plot_suspect",
            joinColumns = @JoinColumn(name = "plot_id"))
    @OrderColumn(name = "position")
    @Column(name = "suspect_id", nullable = false)
    private List<UUID> suspectPath = new ArrayList<>();

    protected SecondaryPlotEntity() {}

    public SecondaryPlotEntity(
            UUID id, String seed, LieMotif motif, UUID initiatorId, UUID targetId,
            String title, String description, List<UUID> suspectPath) {
        this.id = id;
        this.seed = seed;
        this.motif = motif;
        this.initiatorId = initiatorId;
        this.targetId = targetId;
        this.title = title;
        this.description = description;
        this.suspectPath = new ArrayList<>(suspectPath);
    }

    public UUID getId() { return id; }
    public String getSeed() { return seed; }
    public LieMotif getMotif() { return motif; }
    public UUID getInitiatorId() { return initiatorId; }
    public UUID getTargetId() { return targetId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<UUID> getSuspectPath() { return suspectPath; }
}
