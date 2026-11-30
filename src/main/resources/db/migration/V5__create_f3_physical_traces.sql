CREATE TABLE physical_trace (
    id UUID PRIMARY KEY,
    seed VARCHAR(16) NOT NULL,
    type VARCHAR(32) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    source VARCHAR(500) NOT NULL,
    linked_fact VARCHAR(1000) NOT NULL,
    location_id VARCHAR(120)
);

CREATE INDEX idx_physical_trace_seed_timestamp
    ON physical_trace(seed, occurred_at);
