DELETE FROM f4_ground_truth_lying_declaration;
DELETE FROM f4_declaration;
DELETE FROM doorway;
DELETE FROM place;

INSERT INTO place (id, name, floor, type) VALUES
    ('r1', 'La scène', 0, 'lieu du drame'),
    ('r2', 'Les coulisses', 0, 'accès réservé'),
    ('r3', 'La loge 3', 1, 'loge des artistes'),
    ('r4', 'La régie', 1, 'poste technique'),
    ('r5', 'Le foyer', 0, 'accueil du public');

INSERT INTO doorway (place_a_id, place_b_id, distance_metres) VALUES
    ('r1', 'r2', 5.5),
    ('r2', 'r3', 4.0),
    ('r2', 'r4', 8.5),
    ('r3', 'r4', 6.0),
    ('r1', 'r5', 7.0);

INSERT INTO f4_declaration
    (id, seed, suspect_id, suspect_name, place_id, place_name, start_time, end_time, claims_alone)
VALUES
    ('d1', '#AF42', 's1', 'Éloïse Varenne', 'r3', 'La loge 3', '21:00', '21:30', TRUE),
    ('d2', '#AF42', 's2', 'Gabriel Moreau', 'r3', 'La loge 3', '21:15', '21:25', FALSE),
    ('d3', '#AF42', 's4', 'Mina Sorel', 'r1', 'La scène', '21:40', '22:00', FALSE),
    ('d4', '#AF42', 's4', 'Mina Sorel', 'r4', 'La régie', '21:50', '22:10', FALSE),
    ('d5', '#AF42', 's5', 'Thomas Rivière', 'r1', 'La scène', '21:10', '21:20', FALSE),
    ('d6', '#AF42', 's3', 'Léonard Faye', 'r2', 'Les coulisses', '21:30', '21:40', FALSE),
    ('d7', '#AF42', 's5', 'Thomas Rivière', 'r4', 'La régie', '21:20:10', '21:21', FALSE),
    ('d8', '#AF42', 's5', 'Thomas Rivière', 'r1', 'La scène', '21:21:01', '21:22', FALSE);

INSERT INTO f4_ground_truth_lying_declaration (id, seed, declaration_id) VALUES
    ('#AF42:d1', '#AF42', 'd1'),
    ('#AF42:d3', '#AF42', 'd3');
