# F6 — Trajectoires et cinématique

## Objectif

F6 vérifie si un suspect pouvait rejoindre le lieu de sa déclaration suivante
dans le temps disponible. Le joueur choisit un suspect et un déplacement ; le
plan met alors en évidence le plus court chemin et la frise explique le verdict.

## Règles de déplacement

- Les lieux et les distances viennent du graphe F2.
- Les présences et leurs créneaux viennent des déclarations F4.
- Pour chaque suspect, F6 trie les déclarations par heure de début puis compare
  les déclarations consécutives.
- Le temps disponible est la différence entre la fin de la première présence et
  le début de la suivante. Des créneaux qui se chevauchent donnent un temps
  négatif et rendent le déplacement impossible si les lieux diffèrent.
- Le trajet est le plus court chemin calculé par Dijkstra sur les distances F2.
- La vitesse retenue est de **1,4 m/s** (marche normale). Le trajet est faisable
  si le temps disponible est supérieur ou égal à distance / vitesse.
- Deux déclarations dans le même lieu ne nécessitent aucun déplacement, même si
  leurs créneaux se chevauchent.
- Si aucun chemin n’existe, le trajet est impossible et le plan n’invente pas
  d’itinéraire.

Les heures F4 sont des `LocalTime` sans date. Cette première version se limite à
la soirée représentée par la fixture ; les intervalles traversant minuit ne sont
pas pris en charge.

## API

`GET /api/v1/f6/trajectories` renvoie les déplacements entre déclarations
consécutives, avec les deux lieux et créneaux, la liste ordonnée des pièces du
trajet, la distance minimale, le temps nécessaire, le temps disponible et le
verdict `feasible`. Si aucun chemin n’existe, `routeFound` vaut `false`, la liste
`routePlaceIds` est vide et la distance ainsi que le temps de trajet sont nuls.

## Parcours visuel

Dans l’onglet **Chronologie**, la joueuse choisit un suspect et un déplacement.
Elle compare les deux lieux, les horaires, la distance du plus court chemin
calculée à **1,4 m/s** et l’itinéraire mis en évidence sur le plan, puis
répond **Possible** ou **Impossible**. Si un suspect n’a qu’une seule
déclaration enregistrée, celle-ci reste affichée pour contextualiser son alibi.
Le jeu révèle ensuite si sa déduction est correcte et explique le résultat. Les
choix précédents sont conservés dans la sauvegarde locale. L’animation du trajet
respecte le réglage de réduction des animations du navigateur.
