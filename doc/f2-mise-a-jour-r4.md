---
title: "PlotTwist"
subtitle: "F2 — Plan des lieux : mise à jour pour le rendu R4"
author: "Chaïma Mabrouki"
date: 23 décembre 2026
lang: fr
---

<style>
  /* Document autonome : pas de saut de page avant la fiche, tableaux jamais coupés. */
  .feature-sheet { break-before: auto; }
  .feature-sheet table { break-inside: avoid; }
</style>

Ce document complète la fiche **F2 — Plan des lieux et topologie** du dossier de lancement (v0.1.0), qui reste inchangée. Il décrit ce que F2 apporte en plus pour le rendu R4 : l’énigme **« La porte verrouillée »** proposée dans la synthèse de l’enseignant, l’analyse des **passages critiques** et l’ajout du **foyer** au plan.

::: {.feature-sheet}
## F2 — Plan des lieux : « La porte verrouillée »

**Version :** amélioration R4 de F2 (v0.1.0) · **Responsable :** Chaïma Mabrouki · **Branche :** `feature/f2-porte-verrouillee` · **Moyenne IA déclarée :** 67,5 %.

### 1. Objectif et valeur métier

En v0.1.0, F2 décrivait le théâtre : pièces, étages, passages, distances et connexité. Le joueur pouvait le consulter, mais le plan ne l’aidait pas à raisonner sur l’enquête.

La mise à jour fait du plan un outil de déduction. Quand une porte est fermée à clé, certaines pièces deviennent inaccessibles : le joueur en déduit quels suspects pouvaient encore atteindre la scène du crime. La réponse est calculée par le serveur sur le graphe réel du théâtre, puis expliquée.

### 2. Périmètre et scénarios

Le plan compte désormais **cinq pièces et cinq passages** : le foyer est ajouté au rez-de-chaussée, relié à la scène.

1. **En tant que joueur**, je choisis le mode « La porte verrouillée » dans l’onglet Lieux et chronologie, puis une énigme.
2. **En tant que joueur**, je lis l’histoire et je ferme sur le plan les portes qu’elle cite ; le plan grise les pièces devenues inaccessibles et montre les passages critiques restants.
3. **En tant que joueur**, je désigne les suspects qui pouvaient atteindre la scène sans clé, ou « Personne ».
4. **En tant que joueur**, je reçois un verdict et une explication en français ; je peux recommencer.

Deux énigmes sont livrées :

| Énigme | Fenêtre | Porte(s) fermée(s) | Réponse attendue |
|---|---|---|---|
| Le rideau saboté | 21 h 30 – 21 h 45 | Scène – coulisses | Thomas Rivière, seul suspect au foyer |
| La double serrure | 22 h 05 – 22 h 11 | Scène – coulisses et scène – foyer | Personne : la scène est isolée, le coupable avait la clé |

Hors périmètre : les positions des suspects sont fixées dans les énigmes et ne sont pas encore déduites des récits F1, des traces F3 ou des trajets F6.

### 3. Modèle métier et invariants

| Type | Rôle | Invariants |
|---|---|---|
| `DoorwayRef` | Une porte entre deux pièces | Non orientée : `r1–r2` et `r2–r1` sont la même porte ; une pièce ne peut pas être reliée à elle-même |
| `AccessibilityReport` | Résultat d’une analyse | La pièce de départ est toujours atteignable ; pièces atteignables et coupées forment une partition du plan |
| `SuspectPosition` | Un suspect et la pièce où il se trouvait | Identifiant, nom et pièce obligatoires |
| `LockedDoorPuzzle` | Une énigme | Textes non vides, au moins une porte fermée, au moins un suspect, aucun suspect cité deux fois |

Une énigme n’est résolue que si ses portes et les pièces de ses suspects existent dans le plan ; sinon le solveur la refuse au lieu de produire une réponse fausse.

### 4. Algorithme et résultat métier

L’analyse d’accessibilité part de la pièce du crime et considère les portes fermées comme absentes :

1. `MaskSubgraph` (JGraphT) masque les portes fermées **sans copier le graphe** : le plan d’origine n’est jamais modifié.
2. `ConnectivityInspector` calcule la composante connexe de la pièce du crime : ce sont les pièces depuis lesquelles on peut encore l’atteindre.
3. `BiconnectivityInspector.getBridges()` calcule les **ponts** du plan restant. Un pont est une porte qui, fermée seule, coupe le plan en deux : ce sont les passages critiques.

`LockedDoorSolver` fait une seule analyse par énigme, puis retient les suspects dont la pièce est atteignable. Si aucun ne l’est, la réponse attendue est « Personne » : le coupable avait la clé. La vérification d’une réponse exige l’ensemble exact des suspects attendus ; un suspect inconnu est refusé.

Sur le plan complet, les ponts sont scène – coulisses et scène – foyer. Si l’on ferme loge 3 – régie, le cycle de l’étage disparaît et coulisses – loge 3 et coulisses – régie deviennent critiques à leur tour.

### 5. Architecture et diagramme de classes

L’extension suit la même architecture hexagonale que F2 et ne modifie pas `PlaceController` ni `PlaceService`.

| Couche | Classes | Rôle |
|---|---|---|
| Domaine | `DoorwayRef`, `AccessibilityReport`, `SuspectPosition`, `LockedDoorPuzzle` ; méthodes `analyzeAccessibility`, `getCriticalDoorways`, `getAllDoorways` de `SpatialGraph` ; `LockedDoorSolver` | Règles et calculs, sans Spring ni JPA |
| Application | Port entrant `LockedDoorUseCases`, service `LockedDoorService`, port sortant `LockedDoorPuzzleSource` | Orchestration, vues immuables triées, explication du verdict |
| Adaptateurs | `LockedDoorController` (web), `InMemoryLockedDoorPuzzleAdapter` (énigmes en mémoire) | Entrée REST et source des énigmes |
| Configuration | `PlaceConfiguration` | Assemble `LockedDoorService` avec le plan persistant et le solveur |

Les règles ArchUnit existantes passent : le domaine ne dépend pas de l’application, des adaptateurs, de Spring ou de JPA.

### 6. Persistance et schéma

La migration `V10__add_f2_foyer.sql` ajoute la pièce `r5` « Le foyer » (étage 0, accueil du public) et le passage scène – foyer de 7 m. Le schéma des tables `place` et `doorway` ne change pas.

Le foyer est un cul-de-sac : il ne crée aucun raccourci, donc les trajets et les verdicts F6 restent identiques. Les énigmes ne sont pas persistées ; elles sont fournies par un adaptateur en mémoire derrière le port `LockedDoorPuzzleSource`, ce qui permettra de les stocker plus tard sans toucher au domaine.

### 7. API REST

Les routes existantes de F2 sont inchangées. Quatre routes s’ajoutent sous `/api/v1/places` :

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/doorways/critical` | Passages critiques du plan complet |
| `POST` | `/accessibility` | Pièces atteignables et coupées depuis `fromId`, avec les portes `closedDoorways` fermées, et passages critiques restants |
| `GET` | `/puzzles` | Énigmes disponibles, **sans leur solution** |
| `POST` | `/puzzles/{id}/answer` | Verdict, suspects attendus, clé nécessaire ou non, explication |

Exemple d’analyse, porte scène – coulisses fermée :

```json
{"fromPlaceId":"r1","closedDoorways":[{"fromId":"r1","toId":"r2"}],
 "reachablePlaceIds":["r1","r5"],"unreachablePlaceIds":["r2","r3","r4"],
 "criticalDoorways":[{"fromId":"r1","toId":"r5"}],"everyPlaceReachable":false}
```

Les erreurs sont des `ProblemDetail` : `400` pour une porte ou une pièce inconnue, un suspect inconnu ; `404` pour une énigme introuvable.

### 8. Interface et parcours

L’onglet Lieux et chronologie propose deux modes de plan : « Les alibis tiennent-ils la route ? » (F6) et « La porte verrouillée ». Le panneau de l’énigme (`locked-door-view.js`) affiche l’histoire, une étape pour fermer les portes (chaque passage est un bouton, avec un message quand les portes fermées correspondent au récit), le résumé d’accessibilité, puis une étape pour désigner les suspects et le verdict.

Le plan (`timeline-view.js`) se met à jour à chaque fermeture : portes fermées en pointillés rouges, pièces coupées grisées, scène du crime encadrée, passages critiques en orange. Le foyer a son illustration (`assets/rooms/foyer.svg`).

Le dessin du plan a aussi été corrigé : sur un même étage, les pièces reliées sont placées côte à côte, et les passages entre étages passent dans l’espace entre les bandes. Un passage ne traverse plus la carte d’une autre pièce, ce qui profite aussi à F6.

### 9. Tests, validation et limites

32 tests ont été ajoutés ; la suite complète compte **193 tests, tous verts** (`mvn test`).

| Classe de test | Tests | Ce qui est vérifié |
|---|---:|---|
| `SpatialGraphAccessibilityTest` | 11 | Portes non orientées, accessibilité avec et sans fermeture, ponts du plan complet et après fermeture, absence d’effet de bord, porte ou pièce inconnue refusée |
| `LockedDoorSolverTest` | 10 | Bonne et mauvaise réponse, réponse « Personne », suspect inconnu, énigme incohérente avec le plan, invariants de l’énigme |
| `LockedDoorControllerIntegrationTest` | 11 | Les quatre routes avec les données Flyway, erreurs `400` et `404`, solution jamais exposée par `/puzzles` |
| `PlaceFlywayIntegrationTest` (mis à jour) | 1 | Cinq pièces et cinq passages après migration, foyer au rez-de-chaussée |

Le parcours a été vérifié dans l’application réelle (PostgreSQL 17) avec Chrome sans interface : bonne réponse, mauvaise réponse et réponse « Personne ».

La CI GitHub Actions ne démarrait plus depuis le 11 décembre pour toutes les branches : `ci.yml` contenait deux blocs `jobs:`, reste d’une fusion. Le bloc en double, qui ne faisait que relancer les tests, a été supprimé ; le job `build` (`mvn verify`, Java 21) et le job `doc` restent inchangés.

Limites : les deux énigmes sont écrites à la main ; les positions des suspects ne viennent pas encore des autres features ; la fermeture d’une porte n’alimente pas encore le carnet d’indices. Relier ces positions aux récits et aux trajets est une piste pour F10.

### 10. Usage de l’IA et compétences

Les estimations sont déclaratives et utilisent les plafonds communs du dossier.

La responsable a choisi d’améliorer F2 pour R4 à partir de la synthèse de l’enseignant, retenu le scénario « La porte verrouillée », décidé d’ajouter le foyer et l’analyse des passages critiques parmi les options proposées, puis validé le résultat dans l’application. Claude Code a proposé ces options, conçu le modèle et l’algorithme (masquage des portes, ponts), écrit le code back et front, écrit et lancé les tests, vérifié le parcours dans Chrome sans interface, corrigé le dessin du plan et rédigé cette fiche. Claude Code a aussi diagnostiqué pourquoi la CI GitHub Actions échouait pour toute l’équipe depuis le 11 décembre (un second bloc `jobs:` laissé par une fusion rendait `ci.yml` invalide) et l’a corrigée.

![Radar F2 R4 : part IA déclarée par compétence et plafonds communs](diagrams/f2-r4-part-ia.svg){.feature-radar}

| Compétence | Part IA F2 (R4) | Plafond |
|---|---:|---:|
| Idéation | 40 % | 30 % |
| Conception | 60 % | 30 % |
| Spécification | 60 % | 30 % |
| Algorithmique | 60 % | 25 % |
| Validation | 40 % | 25 % |
| Code | 90 % | 90 % |
| Tests | 85 % | 80 % |
| CI/CD | 80 % | 60 % |
| Rédaction | 80 % | 60 % |
| Débogage | 80 % | 60 % |

La moyenne est de 67,5 %, contre 44,5 % pour F2 en v0.1.0. Neuf compétences dépassent le plafond : la conception, la spécification et l’algorithmique (modèle et choix des ponts proposés par l’IA), l’idéation (options proposées par l’IA, choix humain), la validation et les tests (vérifications lancées par l’IA), la rédaction (fiche rédigée par l’IA), le débogage (correction du dessin du plan) et le CI/CD (diagnostic et correction de `ci.yml`). Les choix métier et la validation finale restent humains.
:::
