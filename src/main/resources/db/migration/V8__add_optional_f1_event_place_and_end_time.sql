ALTER TABLE subjective_event
    ADD COLUMN place_id VARCHAR(100);

ALTER TABLE subjective_event
    ADD COLUMN ends_at TIMESTAMP WITH TIME ZONE;
