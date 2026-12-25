-- Migration F2 : ajout du foyer au plan du Théâtre des Astres
-- Auteure : Chaïma Mabrouki
--
-- Le foyer du public ne donne que sur la scène. La scène a ainsi deux accès
-- (coulisses et foyer), ce qui rend l'énigme « La porte verrouillée » non triviale.
-- Le foyer est une impasse : le passage scène–foyer est un passage critique.
-- Les plus courts chemins F6 entre r1 et r4 restent inchangés (r1 → r2 → r4).

INSERT INTO place (id, name, floor, type) VALUES
    ('r5', 'Le foyer', 0, 'accueil du public');

INSERT INTO doorway (place_a_id, place_b_id, distance_metres) VALUES
    ('r1', 'r5', 7.0);
