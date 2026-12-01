-- Migration F2 : Plan des lieux et topologie
-- Auteure : Chaïma Mabrouki

CREATE TABLE place (
    id      VARCHAR(100)  PRIMARY KEY,
    name    VARCHAR(255)  NOT NULL,
    floor   INT           NOT NULL DEFAULT 0,
    type    VARCHAR(100)  NOT NULL
);

CREATE TABLE doorway (
    place_a_id       VARCHAR(100)      NOT NULL REFERENCES place(id) ON DELETE CASCADE,
    place_b_id       VARCHAR(100)      NOT NULL REFERENCES place(id) ON DELETE CASCADE,
    distance_metres  DOUBLE PRECISION  NOT NULL CHECK (distance_metres > 0),
    PRIMARY KEY (place_a_id, place_b_id)
);

-- Données de démonstration : le Théâtre des Astres, cohérent avec le front.
INSERT INTO place (id, name, floor, type) VALUES
    ('r1', 'La scène',       0, 'lieu du drame'),
    ('r2', 'Les coulisses',  0, 'accès réservé'),
    ('r3', 'La loge 3',      1, 'loge des artistes'),
    ('r4', 'La régie',       1, 'poste technique');

INSERT INTO doorway (place_a_id, place_b_id, distance_metres) VALUES
    ('r1', 'r2', 5.5),
    ('r2', 'r3', 4.0),
    ('r2', 'r4', 8.5),
    ('r3', 'r4', 6.0);
