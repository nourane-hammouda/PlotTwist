CREATE TABLE f5_secondary_plot (
    id UUID PRIMARY KEY,
    seed VARCHAR(16) NOT NULL,
    motif VARCHAR(32) NOT NULL,
    initiator_id UUID NOT NULL,
    target_id UUID NOT NULL,
    title VARCHAR(160) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    CONSTRAINT fk_f5_plot_initiator FOREIGN KEY (initiator_id) REFERENCES suspect_profile(id),
    CONSTRAINT fk_f5_plot_target FOREIGN KEY (target_id) REFERENCES suspect_profile(id)
);

CREATE TABLE f5_secondary_plot_suspect (
    plot_id UUID NOT NULL,
    position INTEGER NOT NULL,
    suspect_id UUID NOT NULL,
    PRIMARY KEY (plot_id, position),
    CONSTRAINT fk_f5_plot_suspect_plot FOREIGN KEY (plot_id) REFERENCES f5_secondary_plot(id) ON DELETE CASCADE,
    CONSTRAINT fk_f5_plot_suspect_profile FOREIGN KEY (suspect_id) REFERENCES suspect_profile(id)
);

CREATE INDEX idx_f5_secondary_plot_seed ON f5_secondary_plot(seed);
