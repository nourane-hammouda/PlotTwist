UPDATE suspect_profile
SET name = 'Éloïse Varenne',
    role = 'Première danseuse',
    biography = 'Elle affirme avoir quitté le théâtre avant le dernier acte.'
WHERE seed = '#AF42' AND name = 'Lena Voss';

UPDATE suspect_profile
SET name = 'Gabriel Moreau',
    role = 'Régisseur lumière',
    biography = 'Il contrôlait seul les lumières et les accès aux coulisses.'
WHERE seed = '#AF42' AND name = 'Marc Diallo';

UPDATE suspect_profile
SET name = 'Mina Sorel',
    role = 'Costumière',
    biography = 'Elle connaît les passages dissimulés derrière la scène.'
WHERE seed = '#AF42' AND name = 'Inès Laurent';

UPDATE suspect_profile
SET name = 'Thomas Rivière',
    role = 'Pianiste',
    biography = 'Il est resté au piano pendant presque toute la représentation.'
WHERE seed = '#AF42' AND name = 'Théo Martin';

UPDATE subjective_event
SET title = 'Éloïse affirme être restée seule',
    description = 'Éloïse dit n''avoir rencontré personne.'
WHERE seed = '#AF42' AND title = 'Lena affirme être restée seule';

UPDATE subjective_event
SET title = 'Gabriel voit Mina dans la galerie',
    description = 'Gabriel déclare avoir croisé Mina à 21 h.'
WHERE seed = '#AF42' AND title = 'Marc voit Inès dans la galerie';

UPDATE subjective_event
SET title = 'Mina évoque une conversation',
    description = 'Mina affirme avoir parlé avec Éloïse et Thomas.'
WHERE seed = '#AF42' AND title = 'Inès évoque une conversation';

UPDATE subjective_event
SET title = 'Thomas rappelle sa présence au piano',
    description = 'Thomas affirme être resté au piano pendant la représentation.'
WHERE seed = '#AF42' AND title = 'Théo rappelle son passage réseau';

INSERT INTO suspect_profile (id, seed, name, role, biography)
SELECT gen_random_uuid(), '#AF42', 'Léonard Faye', 'Directeur artistique',
       'La victime menaçait de révéler une affaire de plagiat.'
WHERE EXISTS (
    SELECT 1 FROM suspect_profile
    WHERE seed = '#AF42'
      AND name IN ('Éloïse Varenne', 'Gabriel Moreau', 'Mina Sorel', 'Thomas Rivière')
)
AND NOT EXISTS (
    SELECT 1 FROM suspect_profile
    WHERE seed = '#AF42' AND name = 'Léonard Faye'
);

INSERT INTO subjective_event
    (id, seed, title, description, occurred_at, subject_type, declared_by)
SELECT gen_random_uuid(), '#AF42', 'Léonard évoque une répétition',
       'Léonard affirme avoir aperçu Gabriel près des coulisses.',
      TIMESTAMP WITH TIME ZONE '2026-11-24 20:30:00+00', 'ACTIVITY', leonard.id
FROM suspect_profile AS leonard
WHERE leonard.seed = '#AF42'
  AND leonard.name = 'Léonard Faye'
  AND EXISTS (
      SELECT 1 FROM suspect_profile
      WHERE seed = '#AF42' AND name = 'Gabriel Moreau'
  )
  AND NOT EXISTS (
      SELECT 1 FROM subjective_event
      WHERE seed = '#AF42' AND title = 'Léonard évoque une répétition'
  );

INSERT INTO subjective_event_participant (event_id, suspect_id)
SELECT event.id, participant.id
FROM subjective_event AS event
JOIN suspect_profile AS participant
  ON participant.seed = '#AF42'
 AND participant.name IN ('Léonard Faye', 'Gabriel Moreau')
WHERE event.seed = '#AF42'
  AND event.title = 'Léonard évoque une répétition'
  AND NOT EXISTS (
      SELECT 1 FROM subjective_event_participant AS existing
      WHERE existing.event_id = event.id
        AND existing.suspect_id = participant.id
  );
