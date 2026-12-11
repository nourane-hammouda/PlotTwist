::: {.feature-sheet}
# F6 — Trajectoires et cinématique

**Version :** v0.2.0 · **Responsable :** Chaïma Mabrouki · **Moyenne IA déclarée :** 45 %.

## 1. Objectif et valeur métier

F6 répond à une question simple : **un suspect avait-il le temps d’aller d’un lieu à l’autre ?**

Chaque suspect déclare où il était et à quelle heure (données F4). Le plan du théâtre donne les distances entre les pièces (données F2). F6 combine les deux. Si le suspect n’avait pas le temps de faire le trajet à pied, son alibi est impossible : il ment forcément quelque part.

## 2. Périmètre et scénarios

Dans l’onglet **Chronologie**, le joueur :

1. choisit un suspect ;
2. choisit un de ses trajets ;
3. compare le temps disponible et la distance, puis répond **Possible** ou **Impossible**.

Le jeu lui dit ensuite s’il a raison et explique pourquoi.

La fixture `#AF42` contient trois cas :

- **Mina Sorel** (`d3` → `d4`) : ses deux déclarations se chevauchent. Elle ne peut pas être à deux endroits en même temps, donc le trajet est impossible.
- **Thomas Rivière** (`d5` → `d7`) : il a juste assez de temps. Le trajet est possible.
- **Thomas Rivière** (`d7` → `d8`) : il n’a pas assez de temps pour la distance à parcourir. Le trajet est impossible.

F6 lit les déclarations mais ne les modifie jamais.

## 3. Modèle métier et invariants

F6 utilise trois objets :

- `LocationClaim` : une déclaration (« tel suspect était dans tel lieu, de telle heure à telle heure »).
- `SpatialGraph` : le plan du théâtre, repris de F2. Les pièces sont reliées par des passages, chacun avec une distance en mètres.
- `TravelAssessment` : le résultat pour un trajet. Il contient les deux déclarations, le chemin, le temps disponible, le temps de marche nécessaire et le verdict.

Règles toujours vérifiées :

- une déclaration commence avant de finir (`startTime < endTime`) ;
- les identifiants et les noms ne sont jamais vides ;
- les distances sont toujours positives ;
- si une déclaration cite une pièce absente du plan, F6 refuse de calculer. L’API renvoie alors une erreur `409 Conflict` qui nomme la pièce manquante.

## 4. Algorithme et résultat métier

Pour chaque suspect, F6 suit quatre étapes :

1. **Trier** ses déclarations par heure de début.
2. **Former les trajets.** Chaque déclaration est comparée à celle qui s’est terminée juste avant. Si deux déclarations dans des lieux différents se chevauchent, F6 les compare aussi, même si elles ne se suivent pas dans le tri.
3. **Chercher le plus court chemin** entre les deux pièces avec l’algorithme de **Dijkstra**, sur le plan F2.
4. **Comparer les temps.** Le temps de marche est la distance divisée par **1,4 m/s**, la vitesse moyenne d’un piéton. Si le temps disponible est suffisant, le trajet est possible. Sinon, il est impossible.

Cas particuliers :

- deux déclarations dans **la même pièce** : pas de trajet, donc toujours possible ;
- deux pièces **sans chemin** entre elles : trajet impossible.

## 5. Architecture et responsabilités

F6 suit l’architecture hexagonale du projet. Chaque classe a un seul rôle :

- `F6Controller` reçoit la requête HTTP.
- `F6ExceptionHandler` transforme une pièce inconnue en erreur `409`.
- `F6Service` récupère les déclarations (via `F4UseCases`) et le plan (via `PlaceQueryPort`), puis met en forme la réponse.
- `TrajectoryAnalyzer` applique les règles de la section 4. Il ne dépend ni de Spring ni de la base de données, ce qui le rend facile à tester.

![Architecture F6 : de l’interface au domaine, avec les données lues dans F4 et F2](../diagrams/f6-architecture.svg){.feature-radar}

## 6. Persistance et schéma

F6 ne crée aucune table. Elle lit les données de F4 et F2 à chaque appel et n’enregistre rien.

Deux migrations sont tout de même liées à F6 :

- **V7** ajoute deux déclarations de démonstration pour Thomas (`d7` et `d8`). Elles ne créent aucun nouveau conflit pour F4.
- **V6** a été corrigée. Elle utilisait une syntaxe propre à PostgreSQL que H2, la base des tests, ne comprend pas, et les tests échouaient. La nouvelle version insère exactement les mêmes données. Une base PostgreSQL qui a déjà appliqué l’ancienne V6 doit lancer `mvn flyway:repair` une fois.

## 7. API REST

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/api/v1/f6/trajectories` | La liste des trajets à vérifier, avec leur verdict |

Pour chaque trajet, la réponse donne : le suspect, les deux déclarations (lieu et horaires), le chemin (`routePlaceIds`), la distance (`distanceMetres`), le temps disponible (`availableSeconds`), le temps de marche nécessaire (`minimumTravelSeconds`) et le verdict (`feasible`).

Exemple pour Mina Sorel (extrait, sans les identifiants) :

```json
{
  "suspectName": "Mina Sorel",
  "fromPlaceName": "La scène",
  "fromStartTime": "21:40",
  "fromEndTime": "22:00",
  "toPlaceName": "La régie",
  "toStartTime": "21:50",
  "toEndTime": "22:10",
  "routePlaceIds": ["r1", "r2", "r4"],
  "routeFound": true,
  "distanceMetres": 14.0,
  "availableSeconds": -600.0,
  "minimumTravelSeconds": 10.0,
  "feasible": false
}
```

Ici, `availableSeconds` vaut **−600** : Mina arrive à la régie dix minutes *avant* d’avoir quitté la scène. Le trajet est donc impossible.

Pour Thomas, il n’y a aucun chevauchement. Le trajet scène ↔ régie fait 14 mètres, soit 10 secondes de marche :

- de `d5` à `d7`, il a 10 secondes : c’est **possible**, de justesse ;
- de `d7` à `d8`, il a 1 seconde : c’est **impossible**.

Ce cas montre l’apport propre de F6. F4 ne voit aucune contradiction dans les horaires de Thomas. Seule la distance révèle le mensonge.

Autres réponses possibles :

- aucun chemin entre les deux pièces : `routeFound` vaut `false` et la distance vaut `null` ;
- pièce inconnue : erreur `409 Conflict`.

## 8. Interface et parcours

L’écran (`timeline-view.js`) guide le joueur en trois étapes numérotées : choisir un suspect, choisir un trajet, puis répondre.

- Seuls les suspects qui ont au moins un trajet à vérifier sont proposés.
- Le verdict reste caché jusqu’à la réponse du joueur.
- Le chemin peut être affiché sur le plan F2.
- Les réponses sont gardées dans la sauvegarde locale du navigateur.
- Si le serveur ne répond pas, l’écran calcule les trajets lui-même à partir des données de démonstration, avec les mêmes règles que le serveur. Un message prévient le joueur.
- L’animation du trajet est désactivée si le navigateur demande de réduire les animations.

## 9. Tests, validation et limites

Les tests F6 vérifient :

- le contrôleur, y compris l’erreur `409` ;
- le service ;
- le calcul du plus court chemin ;
- les trajets possibles et impossibles ;
- les chevauchements, même quand les déclarations ne se suivent pas ;
- le fonctionnement complet avec les vraies données `#AF42` et le vrai plan F2.

J’ai aussi vérifié le parcours à la main dans le navigateur.

La suite Maven complète a été lancée et tous les tests F6 passent. Un seul test échoue dans le projet : la règle d’architecture ArchUnit, à cause des annotations `@Service` de F1, F3 et F4. F6 respecte cette règle. Les migrations, dont V6 et V7, sont rejouées pendant les tests sur H2.

**Limites :**

- les heures n’ont pas de date, donc un créneau qui passe minuit n’est pas géré ;
- la vitesse de marche est fixe (1,4 m/s) pour tout le monde ;
- il n’y a pas encore de tests automatiques de l’interface.

## 10. Usage de l’IA et compétences

**Ce que j’ai fait :** cadrer le besoin, définir le périmètre et les scénarios de démonstration, repérer une incohérence dans le verdict, valider les choix métier et tester le parcours dans le navigateur.

**Ce que l’IA a fait** (GitHub Copilot, puis Claude Code) : écrire le code, backend et front, sous ma direction et avec ma relecture. Elle a aussi écrit et lancé la plupart des tests, aidé à résoudre les problèmes de démarrage et de connexion à PostgreSQL, et mis en forme cette fiche.

**CI/CD à 0 % :** F6 n’a demandé aucun changement du pipeline d’intégration continue.

![Radar F6 : part IA déclarée par compétence et plafonds communs](../diagrams/f6-part-ia.svg){.feature-radar}

| Compétence | Part IA F6 | Plafond commun |
|---|---:|---:|
| Idéation | 10 % | 30 % |
| Conception | 25 % | 30 % |
| Spécification | 30 % | 30 % |
| Algorithmique | 20 % | 25 % |
| Validation | 40 % | 25 % |
| Code | 90 % | 90 % |
| Tests | 80 % | 80 % |
| CI/CD | 0 % | 60 % |
| Rédaction | 70 % | 60 % |
| Débogage | 85 % | 60 % |

La moyenne est de **45 %**. Trois compétences dépassent le plafond commun :

- **Validation** : l’IA a lancé une partie des vérifications.
- **Rédaction** : l’IA a mis en forme cette fiche.
- **Débogage** : l’IA a trouvé la cause des problèmes de démarrage et de connexion à PostgreSQL.
:::
