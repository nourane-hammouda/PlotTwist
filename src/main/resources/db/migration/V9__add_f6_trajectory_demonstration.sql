-- Deplacements sans chevauchement pour rendre visible l'apport cinematique de F6.
INSERT INTO f4_declaration
    (id, seed, suspect_id, suspect_name, place_id, place_name, start_time, end_time, claims_alone)
VALUES
    ('d7', '#AF42', 's5', 'Thomas Rivière', 'r4', 'La régie', '21:20:10', '21:21:00', FALSE),
    ('d8', '#AF42', 's5', 'Thomas Rivière', 'r1', 'La scène', '21:21:01', '21:22:00', FALSE);
