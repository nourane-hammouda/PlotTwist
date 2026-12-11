---
title: "PlotTwist"
subtitle: "Dossier de lancement — Rendu R1"
author: "Nourane Hammouda · Chaïma Mabrouki · Ornela Mothu · Zaineb BenMahmoud"
date: 1 décembre 2026
lang: fr
---

**Formation :** Master 1 MIAGE Apprentissage · année universitaire 2026–2027  
**Version du document :** 1.8 · **État du projet :** v0.1.0 / rapports F1 à F4 intégrés
**Dépôt principal :** <https://github.com/nourane-hammouda/PlotTwist>  
**Page de projet :** à publier ; URL à ajouter dès qu’elle sera disponible.

# Équipe, comptes développeurs et dépôt

PlotTwist est conçu et développé par quatre étudiantes de M1 MIAGE réunies en une équipe unique, sans laisser de binôme ou d’étudiant isolé.

| Membre | Compte développeur GitHub | Adresse configurée pour les commits |
|---|---|---|
| Nourane Hammouda | [@nourane-hammouda](https://github.com/nourane-hammouda) | `nouranehamouda09@gmail.com` |
| Chaïma Mabrouki | [@Chaimambk](https://github.com/Chaimambk) | `chaima.mbk21@gmail.com` |
| Ornela Mothu | [@ornelamt](https://github.com/ornelamt) | `ornelamothu4@gmail.com` |
| Zaineb BenMahmoud | [@zainebbmn](https://github.com/zainebbmn) | `zeyneb.b.mah04@gmail.com` |

Chaque membre a configuré son client Git avec son identifiant et son adresse officielle afin de garantir la traçabilité des commits et des pull requests. Le dépôt unique héberge l'ensemble du projet : back Java, API REST, front web et ce dossier versionné dans `/doc`.

# Projet et caractère innovant : « Chrono-Rashōmon »

PlotTwist est un **jeu d’enquête policière procédurale à reconstitution temporelle multi-points de vue** (*Chrono-Rashōmon*). L'enquêteur est placé devant un magnétoscope criminel interactif : il doit confronter les versions subjectives et contradictoires de quatre suspects pour reconstituer la **Vérité Objective** et démasquer le coupable.

**Le concept : l'Effet Rashōmon sur timeline interactive.** Chaque suspect présente sa propre piste temporelle de la soirée (sa version des faits, ses trajets et ses alibis). Lorsque le joueur superpose les récits sur la frise temporelle, le moteur surligne automatiquement les **anomalies spatio-temporelles** : deux suspects prétendant être seuls au même endroit, ou des déplacements physiquement impossibles. En récoltant des preuves matérielles (badges d'accès, verres brisés, traces), le joueur « verrouille » des faits physiques irréfutables et fait s'effondrer les faux alibis.

**Le Plot Twist : la bascule temporelle.** Les mensonges des innocents s'expliquent par un délit secondaire (vol, chantage). Mais au moment où l'étau se resserre, une découverte médico-légale révèle un **décalage temporel délibéré** (poison à retardement, corps refroidi) : **toute la frise temporelle glisse de 45 minutes**, anéantissant l'alibi du vrai coupable qui se croyait intouchable !

::: {.comparison-table}
| Dimension | Cluedo | MindCrime | PlotTwist (Chrono-Rashōmon) |
|---|---|---|---|
| **Question centrale** | Énigme statique sous contraintes CSP | Détection de mensonges & duel de bluff | **« Comment réconcilier 4 récits contradictoires jusqu'au twist ? »** |
| **Le temps** | Donnée figée à vérifier | Fenêtres horaires basiques | **Magnétoscope interactif multipiste (récits superposés)** |
| **Les personnages** | Porteurs passifs d'indices | Adversaires / menteurs | **Témoins subjectifs (Effet Rashōmon) aux alibis fragiles** |
| **Ce qui compte** | Preuve formelle, combinaison | Stratégie d’interrogatoire | **Résolution d'interférences temporelles et glissement du twist** |
| **Mode de jeu** | Solo académique | 2 modes (enquêteur / criminel) | **Solo d'analyse temporelle et de reconstitution de la vérité** |
| **Algorithmes clés** | AC-3, logique épistémique | Expectimax, Dijkstra basique | **Algèbre d'intervalles d'Allen, Dijkstra cinématique, sous-graphes, LCS** |
:::

La graine déterministe (*Seed* `#AF42`) assure une reproductibilité totale pour les démonstrations en soutenance.

![Parcours d’une enquête Chrono-Rashōmon : du magnétoscope multi-récits à la vérité objective](diagrams/parcours-enquete.svg)

# Scénarios d’usage

1. **En tant que joueur**, je démarre une enquête sur graine déterministe (`#AF42`) avec le plan des lieux et les récits des 4 suspects.
2. **En tant que joueur**, je navigue sur le magnétoscope temporel, observe les silhouettes sur le plan et repère les incohérences.
3. **En tant que joueur**, j’identifie les anomalies Rashōmon (interférences temporelles où deux versions s'excluent mutuellement).
4. **En tant que joueur**, j’injecte des preuves matérielles horodatées sur la timeline pour briser les faux alibis et révéler les secrets secondaires.
5. **En tant que joueur**, je subis la bascule du Plot Twist (recalibration temporelle) et isole la faille dans l'alibi du vrai coupable.
6. **En tant qu’enseignant**, je lance la reconstitution finale de la Vérité Objective pour vérifier le déterminisme et l'absence de biais.

# Plan des features

L’équipe s’appuie sur un **socle commun préliminaire (v0.0)** : squelette d'architecture hexagonale, pipeline CI/CD GitHub Actions, conteneurisation PostgreSQL 17 et entité pivot partagée `GameSession`.

Chaque livraison attribue **une feature nominative par membre** (soit 4 membres × 3 livraisons = 12 features au total). Chaque feature traverse l'ensemble des quatre couches (BD, back Java, API REST, front web) et est conçue pour être **utilisable et testable indépendamment**, en ne s'appuyant que sur les briques déjà livrées :

::: {.features-table}
| Version cible | Nourane Hammouda *(Récits & Relations)* | Chaïma Mabrouki *(Espace & Cinématique)* | Ornela Mothu *(Preuves & Conflits)* | Zaineb BenMahmoud *(Magnétoscope & Verdict)* |
|---|---|---|---|---|
| **v0.1.0 · 01/12** | **F1 · Profils et récits déclarés** : Multigraphe d'événements subjectifs sous contraintes d’arité. *(JGraphT)* | **F2 · Plan des lieux et topologie** : Graphe connexe des pièces et portes, calcul de distances. | **F3 · Traces matérielles horodatées** : Placement d’indices physiques avec horodatage, source et fait lié. | **F4 · Validation d'incohérence initiale** : Détection d'un conflit évident et comparaison booléenne avec la vérité terrain. |
| **v0.2.0 · 08/12** | **F5 · Motifs de mensonges et secrets** : Génération des complots secondaires (vol, chantage par BFS). *[sur F1]* | **F6 · Trajectoires et cinématique (Dijkstra)** : Plus courts chemins de marche et détection de téléportations impossibles. *[sur F2]* | **F7 · Détecteur d'interférences (Allen)** : Détection automatique des contradictions d'alibis par algèbre d'intervalles. *[sur F1, F3]* | **F8 · Mécanique de confrontation** : Application d’une preuve sur la piste d'un suspect pour forcer l'aveu. *[sur F3, F4]* |
| **v1.0.0 · 19/01** | **F9 · Le Plot Twist narratif** : Catalogue de twists, réécriture sous invariant de résolubilité (alibi masqué). *[sur F1, F3, F5]* | **F10 · Recalibration spatio-temporelle** : Glissement de la frise temporelle et convergence vers le lieu fatal. *[sur F2, F6]* | **F11 · La preuve pivot résolutoire** : Génération (par entropie de Shannon) de l'indice révélant le décalage temporel. *[sur F3, F7]* | **F12 · Reconstitution de la Vérité & Score** : Rejeu fluide animé de la vérité objective, alignement LCS et score. *[sur F4, F6, F8]* |
:::

Le rapport technique détaillé de F5, avec ses diagrammes de classes, de données
et l’estimation de la part de l’IA, est disponible dans
[Rapport F5 — Motifs de mensonges et secrets](feature-f5.md).

La v0.1.0 livre la boucle minimale ; la v0.2.0 active le moteur de confrontation (Dijkstra, algèbre d'Allen, aveux) ; la v1.0.0 déploie le retournement temporel (*twist*) et le rejeu animé complet. La résolubilité et le déterminisme sont des **invariants de test stricts** vérifiés automatiquement.

# Fiches techniques des features v0.1.0

Les quatre rapports ci-dessous suivent un plan identique afin de faciliter leur lecture et leur comparaison : **objectif**, **périmètre**, **modèle métier**, **algorithme**, **architecture**, **persistance**, **API**, **interface**, **tests et limites**, puis **usage de l’IA**. Les diagrammes et tableaux sont intégrés dans cette partie; aucun rapport individuel n’est nécessaire pour la lire.

::: {.feature-sheet}
## F1 — Profils de suspects et récits déclarés

**Version :** v0.1.0 · **Responsable :** Nourane Hammouda · **Moyenne IA déclarée :** 55 %.

### 1. Objectif et valeur métier

F1 fournit les données narratives de départ d’une enquête. Le joueur consulte les profils et les récits subjectifs des témoins, puis observe les liens entre les personnes impliquées. Une déclaration représente un point de vue et non une vérité objective; F1 ne détecte pas les mensonges et ne résout pas les contradictions.

### 2. Périmètre et scénarios

La graine de démonstration `#AF42` contient cinq profils et cinq récits. F1 permet de consulter tous les profils, ouvrir un profil par UUID, créer un profil, consulter et créer des récits datés, puis lire un résumé des nombres de profils, de récits et de liens.

### 3. Modèle métier et invariants

`SuspectProfile` porte un UUID, une graine, un nom, un rôle et une biographie. `SubjectiveEvent` porte un UUID, une graine, un titre, une description facultative, un instant `Instant`, un type, un déclarant et des participants. Il accepte aussi `placeId` (identifiant F2 facultatif de pièce, limité à 100 caractères) et `endsAt` (`Instant` facultatif) pour permettre aux features dépendantes de situer et borner un récit. Les anciens appels restent valides et produisent `null` pour ces deux champs.

| Type de récit | Signification |
|---|---|
| `LOCATION` | Déclaration de présence ou de lieu |
| `ACTIVITY` | Déclaration d’une action |
| `RELATION` | Déclaration d’une interaction |
| `ALIBI` | Déclaration ayant valeur d’alibi |

Un récit comprend de 1 à 4 participants distincts; son déclarant doit en faire partie. Le déclarant et chaque participant doivent exister dans la même graine. Le service applicatif vérifie cette règle avant l’écriture. Les participants sont dédupliqués et rendus immuables par le modèle. La description est facultative; les autres données obligatoires ne peuvent pas être nulles. Les limites HTTP sont de 120 caractères pour le nom et le rôle, 1 000 pour la biographie, 160 pour le titre et 2 000 pour la description.

### 4. Algorithme et résultat métier

`SubjectiveEventGraph` construit un multigraphe non orienté JGraphT. Les sommets sont les UUID des suspects participants. Un récit à `n` participants crée une relation pour chaque paire, soit `n × (n − 1) / 2`; les relations sont identifiées par le récit, ce qui autorise des arêtes parallèles entre deux personnes. Un récit à un seul participant ajoute un sommet sans arête.

Le résumé compte tous les profils de la graine, tous ses récits et les relations par paires. Pour la fixture `#AF42`, le résultat attendu est de 5 profils, 5 récits et 6 relations. Ce graphe représente des co-participations narratives, pas des contradictions ni une vérité terrain.

### 5. Architecture et diagramme de classes

Le flux est front → contrôleur REST → port entrant → `F1Service` → ports de persistance → adaptateurs JPA. Le contrôleur valide les entrées et convertit les réponses; le service orchestre les cas d’utilisation et vérifie l’appartenance des participants à la même graine. Les records du domaine restent indépendants de Spring et de JPA; les adaptateurs convertissent les modèles vers les entités.

![Diagramme de classes F1 : couches applicatives, domaine et persistance](diagrams/f1-class-model.svg)

### 6. Persistance et schéma

La migration Flyway V1 crée `suspect_profile`, `subjective_event` et `subjective_event_participant`. La migration V8 ajoute les colonnes nullables `place_id VARCHAR(100)` et `ends_at TIMESTAMP WITH TIME ZONE` sans modifier les données existantes. `place_id` conserve l’identifiant textuel de F2; sa résolution vers une pièce est laissée aux consommateurs du récit. Les événements référencent leur déclarant; les participants sont stockés sous forme d’UUID dans une collection JPA, sans association Java `@ManyToMany`. Les clés étrangères protègent les identifiants; la cohérence de graine est vérifiée dans le service.

![Schéma relationnel F1 : profils, événements et participants](diagrams/f1-data-model.svg)

La configuration principale cible PostgreSQL et demande à Hibernate de valider le schéma Flyway. `F1Fixture` charge la graine si elle ne possède pas déjà de profils. La migration V6 aligne les données persistées sur la fixture actuelle et ajoute le cinquième suspect et son récit si nécessaire. **Limite connue :** V6 utilise des constructions PostgreSQL qui ne passent pas sous H2; V6 est historique et reste inchangée. Les tests H2 désactivent donc Flyway (schéma Hibernate `create-drop`), tandis que l’exécution des migrations doit être validée sur PostgreSQL.

### 7. API REST

Les routes sont préfixées par `/api/v1/f1`; `seed` vaut `#AF42` par défaut.

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/profiles?seed=...` | Liste des profils |
| `GET` | `/profiles/{id}?seed=...` | Profil demandé, ou `404` |
| `POST` | `/profiles?seed=...` | Création, réponse `201` |
| `GET` | `/events?seed=...` | Liste des récits |
| `POST` | `/events?seed=...` | Création d’un récit, réponse `201` |
| `GET` | `/graph?seed=...` | Résumé des profils, récits et relations |

Exemple de création d’un récit :

```json
{
  "title": "Gabriel voit Mina dans la galerie",
  "description": "Gabriel déclare avoir croisé Mina à 21 h.",
  "occurredAt": "2026-11-24T20:30:00Z",
  "placeId": "r1",
  "endsAt": "2026-11-24T21:00:00Z",
  "subjectType": "ACTIVITY",
  "declaredBy": "550e8400-e29b-41d4-a716-446655440000",
  "participants": [
    "550e8400-e29b-41d4-a716-446655440000",
    "7b2c7d5e-2d46-4e51-9bd8-2ea11e4a77b0"
  ]
}
```

`placeId` et `endsAt` sont facultatifs; `placeId` utilise un identifiant de pièce de F2, par exemple `r1`. Les UUID illustrent le format et doivent être remplacés par des identifiants retournés par l’API pour la même graine. Une entrée invalide ou un invariant métier violé produit une erreur `400` au format `ProblemDetail`; une ressource absente produit `404`. La création d’un récit avec un profil inconnu échoue avant l’écriture.

### 8. Interface et parcours

`suspects-view.js` charge les profils, les récits et le résumé. La vue présente les fiches et biographies, la date et le contenu des récits, les participants et le graphe visuel. Le déclarant est mis en évidence. Les textes sont échappés; les états de chargement, d’erreur et de nouvelle tentative sont gérés. Dans l’interface actuelle, les données sont consultables; les routes API de création sont exposées mais ne sont pas proposées dans cette vue.

### 9. Tests, validation et limites

Les tests vérifient le nombre de participants, la présence du déclarant parmi ceux-ci, la création des relations par paire et le contrat du contrôleur avec la fixture. La suite se lance avec `mvn test`; les tests d’intégration utilisent H2 et ne valident pas Flyway sur PostgreSQL réel. La détection des incohérences, les preuves matérielles, le verdict et la vérité objective sont hors périmètre de F1.

### 10. Usage de l’IA et compétences

Les valeurs sont des estimations déclarées, non des mesures automatiques. Les plafonds communs sont indiqués entre parenthèses.

![Araignée IA F1 — contribution estimée et plafonds communs](diagrams/part-ia-f1.svg){.feature-radar}

| Compétence | Part IA F1 | Plafond |
|---|---:|---:|
| Idéation | 15 % | 30 % |
| Conception | 65 % | 30 % |
| Spécification | 45 % | 30 % |
| Algorithmique | 65 % | 25 % |
| Validation | 80 % | 25 % |
| Code | 95 % | 90 % |
| Tests | 90 % | 80 % |
| CI/CD | 0 % | 60 % |
| Rédaction | 10 % | 60 % |
| Débogage | 85 % | 60 % |

La moyenne non pondérée est de 55 %. Les dépassements déclarés concernent conception, spécification, algorithmique, validation, code, tests et débogage; ils restent à expliquer et à assumer par la responsable de la feature.
:::

::: {.feature-sheet}
## F2 — Plan des lieux et topologie

**Version :** v0.1.0 · **Responsable :** Chaïma Mabrouki · **Moyenne IA déclarée :** 44,5 %.

### 1. Objectif et valeur métier

F2 fournit une représentation navigable des pièces, étages et passages du Théâtre des Astres. Le joueur peut explorer un lieu et comprendre quelles pièces sont directement accessibles, tandis que le système peut vérifier que le plan est connexe.

### 2. Périmètre et scénarios

La fixture déterministe contient quatre pièces et quatre passages. Le joueur consulte la liste des lieux, ouvre une pièce et ses voisins directs, visualise la topologie et les distances. F2 ne calcule pas les trajets optimaux; cette capacité est prévue en F6.

### 3. Modèle métier et invariants

`PlaceId` est un identifiant textuel unique et normalisé. `Place` porte l’identifiant, le nom, l’étage et le type. `SpatialGraph` est un graphe simple non orienté pondéré; les sommets sont les pièces et les arêtes sont les passages.

Un identifiant ne peut pas représenter deux pièces dans le même graphe. Les pièces doivent exister avant la création d’un passage. Chaque distance doit être finie et strictement positive. Un graphe vide est considéré connexe.

### 4. Algorithme et résultat métier

JGraphT fournit `SimpleWeightedGraph` pour représenter le plan. L’ajout d’un passage vérifie ses extrémités puis associe le poids en mètres. Les voisins directs sont déterminés par les arêtes incidentes; la distance d’un passage est son poids. `ConnectivityInspector` vérifie la connexité. Les plus courts chemins ne sont pas calculés par F2.

### 5. Architecture et diagramme de classes

Le front appelle `PlaceController`, qui utilise le port entrant `PlaceQueryPort`. `PlaceService` orchestre la lecture du graphe via `SpatialGraphPersistencePort`; `PlacePersistenceAdapter` s’appuie sur les dépôts Spring Data JPA. `PlaceConfiguration` assemble les implémentations sans faire dépendre le domaine de Spring.

![Diagramme de classes F2 : domaine, ports et adaptateurs](diagrams/f2-classes.png)

### 6. Persistance et schéma

La migration `V2_1__create_place_schema.sql` crée `place` et `doorway` et charge quatre pièces et quatre passages de démonstration. PostgreSQL 17 est la base de développement. Les tests d’intégration utilisent H2 en mode PostgreSQL pour exécuter Flyway et JPA sans dépendre de Docker.

### 7. API REST

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/api/v1/places` | Liste des pièces |
| `GET` | `/api/v1/places/{id}` | Pièce et voisins directs |
| `GET` | `/api/v1/places/topology` | Nœuds, passages, distances et connexité |

Les réponses sont des records immuables. Une pièce absente produit `404`; un identifiant invalide produit `400`. Les erreurs métier ne sont pas converties silencieusement en `null`.

### 8. Interface et parcours

`timeline-view.js` présente le plan interactif par niveaux, les pièces illustrées et les distances des passages. Le joueur sélectionne une pièce, suit un passage voisin et revient au plan. Les pièces sont organisées par étage côté interface, car leurs coordonnées ne sont pas persistées.

### 9. Tests, validation et limites

Le rapport F2 fourni recense 25 tests et un `mvn verify` réussi : tests du graphe, validations de valeurs, voisins, distances et connexité; tests MockMvc pour la liste, le détail, les erreurs et la topologie; test Flyway/JPA des quatre pièces et quatre passages; test ArchUnit des frontières. Il indique également une vérification de l’API PostgreSQL réelle et du parcours front. Les tests automatisés du navigateur restent à ajouter. Les illustrations SVG sont indépendantes de la base.

### 10. Usage de l’IA et compétences

Les estimations sont déclaratives et utilisent les plafonds communs.

![Diagramme de contribution IA F2 harmonisé](diagrams/f2-part-ia.svg){.feature-radar}

| Compétence | Part IA F2 | Plafond |
|---|---:|---:|
| Idéation | 15 % | 30 % |
| Conception | 25 % | 30 % |
| Spécification | 30 % | 30 % |
| Algorithmique | 15 % | 25 % |
| Validation | 25 % | 25 % |
| Code | 85 % | 90 % |
| Tests | 65 % | 80 % |
| CI/CD | 55 % | 60 % |
| Rédaction | 55 % | 60 % |
| Débogage | 75 % | 60 % |

La moyenne non pondérée est de 44,5 %. Le débogage dépasse le plafond indiqué; l’autrice déclare avoir utilisé l’assistant pour proposer des tests et des premiers jets, analyser des erreurs et préparer des éléments front et documentation. Les choix métier, la relecture et les validations restent humains.
:::

::: {.feature-sheet}
## F3 — Traces matérielles horodatées

**Version :** v0.1.0 · **Responsable :** Ornela Mothu · **Moyenne IA de la synthèse :** 42,1 %.

### 1. Objectif et valeur métier

F3 consigne les indices matériels qui servent de points d’appui objectifs pour confronter les récits subjectifs. Une trace est rattachée à une graine d’enquête et peut représenter un badge d’accès, une vitre brisée ou une trace physique. Les features aval peuvent lire ces faits horodatés; F3 ne décide pas elle-même si un suspect ment.

### 2. Périmètre et scénarios

F3 permet de créer une trace, de lister les traces d’une graine de la plus ancienne à la plus récente, de valider les données et de les présenter dans un inventaire avec un formulaire de saisie. F1 (profils et récits), F2 (lieux), le verdict et la gestion d’une session de jeu sont hors périmètre. Le seed rattache les données logiquement, sans créer ni consulter une session.

### 3. Modèle métier et invariants

`Trace` contient un UUID, une graine, un `TraceType`, un instant, une source, un fait lié et un identifiant de lieu facultatif.

| Champ | Règle |
|---|---|
| `id`, `type`, `timestamp` | Obligatoires |
| `seed`, `source`, `linkedFact` | Obligatoires et non blancs |
| `locationId` | Facultatif; s’il est fourni, non vide |
| `source`, `linkedFact`, `locationId` | Limites respectives de 500, 1 000 et 120 caractères côté stockage/formulaire |

Les types sont `ACCESS_BADGE`, `BROKEN_GLASS` et `PHYSICAL_TRACE`. L’objet métier est immuable; ses règles sont vérifiées dans le constructeur afin que toutes les entrées, pas seulement HTTP, soient contrôlées.

### 4. Algorithme et résultat métier

F3 est un cycle de création et de consultation, sans détecteur de conflit. Le service construit une trace validée puis demande au port de persistance de l’enregistrer. La recherche filtre par seed et trie par instant croissant. Le format temporel partagé est `Instant` ISO 8601 UTC. Une correction importante du rapport source a renforcé la validation du seed vide (`requireNotBlank`), avec un test dédié.

### 5. Architecture et diagramme de classes

Le domaine `Trace` ne dépend ni de Spring ni de JPA. Le port applicatif est implémenté par le service; les adaptateurs REST et JPA relient les requêtes et la table au domaine. `TraceEntity` reste distincte de `Trace`; la conversion se fait dans l’adaptateur. Cette séparation permet de tester le domaine sans Spring.

Flux d’une requête : front → `F3Controller` → service et ports → adaptateur de persistance → dépôt JPA → PostgreSQL ou H2.

La pile déclarée pour le rapport est Java 21, Spring Boot 3.3.5, Spring Data JPA, Flyway et PostgreSQL 17 en cible. Les classes de transport HTTP restent séparées du record de domaine; le contrôleur d’exception F3 transforme les erreurs de validation en réponses normalisées.

![Diagramme de classes F3 : domaine, ports et adaptateurs](diagrams/f3-classes.png)

### 6. Persistance et schéma

La migration Flyway `V5__create_f3_physical_traces.sql` crée `physical_trace`. Les colonnes comprennent `id UUID`, `seed VARCHAR(16)`, `type VARCHAR(32)`, `occurred_at TIMESTAMP WITH TIME ZONE`, `source VARCHAR(500)`, `linked_fact VARCHAR(1000)` et `location_id VARCHAR(120)` nullable. Un index `(seed, occurred_at)` sert la recherche chronologique. Hibernate fonctionne en mode `validate`, sans modifier le schéma.

### 7. API REST

Le préfixe est `/api/v1/f3`.

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/traces?seed=#AF42` | Liste chronologique, seed par défaut `#AF42` |
| `POST` | `/traces?seed=#AF42` | Création d’une trace, réponse `201` |

Exemple de corps de création :

```json
{
  "type": "BROKEN_GLASS",
  "timestamp": "2026-03-14T21:42:10Z",
  "source": "Caméra du couloir",
  "linkedFact": "La vitre est brisée avant 22 h",
  "locationId": "salon"
}
```

`locationId` est facultatif. Les données invalides, un seed vide (ou supérieur à 16 caractères) ou un type inconnu produisent une erreur `400` au format RFC 9457 `ProblemDetail`, prise en charge par `F3ExceptionHandler`. La date reste un `Instant` ISO 8601 UTC, sans ambiguïté de fuseau.

### 8. Interface et parcours

`clues-view.js` présente les traces avec un libellé lisible par type et un formulaire. À l’envoi, la date locale est convertie avec `toISOString()`, l’API valide et enregistre la trace, puis l’inventaire est rechargé. Les erreurs sont affichées et les contenus textuels sont échappés avant rendu.

### 9. Tests, validation et limites

Le rapport source recense 12 tests : `TraceTest` (7 tests de domaine), `F3ServiceTest` (2 tests Mockito) et `F3ApiIntegrationTest` (3 tests MockMvc + H2 + Flyway). Ils couvrent la création valide, le refus des champs manquants ou vides, le seed vide, le lieu vide, l’appel du port de sortie, la recherche par graine, le cycle POST/GET et le schéma.

Le rapport cite `mvn test` comme réussi. La base d’intégration est H2 en mode PostgreSQL; un test Testcontainers sur PostgreSQL réel est proposé pour lever cette réserve. Les limites relevées sont : le seed n’est pas contrôlé contre une session existante; les messages `400` sont génériques; les longueurs maximales ne sont pas toutes portées par le domaine; et `locationId` n’est pas encore relié aux lieux de F2.

Pour l’intégration d’équipe, F3 utilise le seed partagé et le format `Instant` UTC; sa migration est V5. Le rapport individuel signalait que les fichiers communs `pom.xml`, `api.js`, `app.js` et `style.css` pouvaient créer des conflits et que le raccordement de l’écran de verdict restait à valider.

### 10. Usage de l’IA et compétences

L’autrice déclare l’usage de GitHub Copilot et Claude pour le code, les tests, la spécification, la revue et le débogage, puis une relecture et des corrections humaines. Les exemples de travail assisté cités comprennent la correction du seed vide, l’alignement du seed avec F1 et la résolution de conflits de `pom.xml`.

Pour garder une base comparable, le tableau ci-dessous reprend l’estimation de synthèse et les plafonds communs. Le rapport individuel fourni contenait une valeur différente pour le débogage (78 % au lieu de 30 %) et des plafonds antérieurs; cette divergence est conservée explicitement comme point à confirmer, et non masquée.

![Araignée IA F3 — contribution de synthèse et plafonds communs](diagrams/part-ia-f3.svg){.feature-radar}

| Compétence | Part IA F3 retenue dans la synthèse | Plafond |
|---|---:|---:|
| Idéation | 28 % | 30 % |
| Conception | 40 % | 30 % |
| Spécification | 35 % | 30 % |
| Algorithmique | 5 % | 25 % |
| Validation | 20 % | 25 % |
| Code | 90 % | 90 % |
| Tests | 95 % | 80 % |
| CI/CD | 0 % | 60 % |
| Rédaction | 78 % | 60 % |
| Débogage | 30 % | 60 % |

La moyenne non pondérée de ces valeurs est de 42,1 %. Elles restent déclaratives et doivent être confirmées par l’autrice avant la remise finale.
:::

::: {.feature-sheet .feature-sheet-last}
## F4 — Validation initiale d’incohérence

**Version :** v0.1.0 · **Responsable :** Zaineb BenMahmoud · **Moyenne IA déclarée :** 48 %.

### 1. Objectif et valeur métier

F4 repère des incompatibilités simples entre déclarations de suspects et permet au joueur de vérifier une accusation. Le détecteur révèle des conflits de lieu et d’horaire; le validateur compare ensuite le choix du joueur à la vérité terrain connue. F4 ne génère pas les déclarations et ne recherche pas de nouveaux indices.

### 2. Périmètre et scénarios

Pour la fixture `#AF42`, le joueur consulte les déclarations et leurs intervalles, observe les conflits détectés, choisit une paire en conflit puis désigne celle qu’il pense mensongère. Le serveur compare l’accusation à la vérité terrain et renvoie un verdict booléen.

### 3. Modèle métier et invariants

`Declaration` comprend un identifiant, un suspect, un lieu, `startTime`, `endTime` et `claimsAlone`. `Conflict` relie deux déclarations et un `ConflictType` (`UBIQUITY` ou `SOLITUDE_CONTREDITE`). `Accusation` lie deux déclarations distinctes à celle désignée comme mensongère. `GroundTruth` conserve une copie immuable de l’ensemble des déclarations mensongères.

Le début doit être strictement antérieur à la fin. Un conflit exige deux déclarations distinctes et un chevauchement temporel. Une accusation n’est correcte que si sa paire constitue un conflit et si la déclaration désignée appartient à la vérité terrain attendue.

| Élément | Rôle |
|---|---|
| `InconsistencyDetector` | Détecte toutes les paires incompatibles |
| `AccusationValidator` | Vérifie la paire conflictuelle et la déclaration désignée |
| `ConflictType` | Distingue l’ubiquité de la solitude contredite |
| `GroundTruth` | Ensemble immuable des déclarations connues comme mensongères |

### 4. Algorithme et résultat métier

Le détecteur trie les déclarations par heure de début. Il retire de la liste active les intervalles dont la fin est égale ou antérieure au début courant, puis compare le nouvel intervalle aux intervalles encore actifs. Le coût du tri est `O(n log n)`; la comparaison est en `O(n²)` au pire et l’espace de travail `O(n)`, hors conflits produits. Des intervalles qui se touchent sans se chevaucher ne créent pas de conflit.

La fixture contient :

| ID | Suspect | Lieu | Intervalle | Seul |
|---|---|---|---|---|
| d1 | Éloïse Varenne | Loge 3 | 21:00–21:30 | Oui |
| d2 | Gabriel Moreau | Loge 3 | 21:15–21:25 | Non |
| d3 | Mina Sorel | Scène | 21:40–22:00 | Non |
| d4 | Mina Sorel | Régie | 21:50–22:10 | Non |
| d5 | Thomas Rivière | Scène | 21:10–21:20 | Non |
| d6 | Léonard Faye | Coulisses | 21:30–21:40 | Non |
| d7 | Thomas Rivière | Régie | 21:20:10–21:21 | Non |
| d8 | Thomas Rivière | Scène | 21:21:01–21:22 | Non |

d1/d2 produisent `SOLITUDE_CONTREDITE` de 21:15 à 21:25; d3/d4 produisent `UBIQUITY` de 21:50 à 22:00. d3 et d6 se touchent à 21:40 sans chevauchement. d5/d7/d8 ajoutent deux déplacements sans chevauchement pour F6 : Thomas dispose de 10 secondes pour parcourir les 14 mètres entre la scène et la régie, puis d’une seule seconde pour revenir à la scène. La vérité terrain désigne d1 et d3 comme mensongères.

### 5. Architecture et diagramme de classes

`F4Controller` traite les routes HTTP et `F4ExceptionHandler` convertit les erreurs. Le port entrant `F4UseCases` est implémenté par `F4Service`, qui orchestre les règles métier et les ports de lecture des déclarations et de la vérité terrain. Les adaptateurs Spring/JPA convertissent les entités sans placer de dépendance Spring dans le domaine.

Flux : `verdict-view.js` → `F4Controller` → `F4Service` → `InconsistencyDetector` / `AccusationValidator` → ports de dépôts → adaptateurs JPA.

Le modèle d’entrée et les objets de sortie sont séparés des entités techniques `F4DeclarationEntity` et `F4GroundTruthEntity`. Les dépôts applicatifs sont `F4DeclarationRepository` et `F4GroundTruthRepository`; les implémentations Spring correspondantes lisent les tables F4.

![Diagramme de classes F4 : domaine, ports et adaptateurs](diagrams/f4-classes.png)

### 6. Persistance et schéma

La migration V2 crée `f4_declaration` et `f4_ground_truth_lying_declaration`. Les identifiants sont textuels (`VARCHAR`); les intervalles sont enregistrés comme `TIME`, sans date. La contrainte `start_time < end_time` interdit les intervalles nuls et ceux qui traversent minuit. L’index `(seed, start_time)` accompagne le tri; une clé étrangère composite rattache chaque mensonge à une déclaration de la même graine. V3 ajoute une seconde fixture puis V4 la retire; cet historique est conservé sans modification.

`f4_declaration` contient notamment `id`, `seed`, `suspect_id`, `suspect_name`, `place_id`, `place_name`, `start_time`, `end_time` et `claims_alone`; `(seed, id)` est unique. `f4_ground_truth_lying_declaration` contient `seed` et `declaration_id`; sa contrainte unique et sa clé étrangère composite garantissent qu’un mensonge appartient au même dossier.

### 7. API REST

Le préfixe commun est `/api/v1/f4`.

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/declarations` | Déclarations de la fixture |
| `GET` | `/conflicts` | Paires incompatibles et explications |
| `POST` | `/accusations` | Validation de l’accusation |

La requête d’accusation contient `firstDeclarationId`, `secondDeclarationId` et `designatedLiarDeclarationId`. Une requête valide reçoit `200` avec `{"correct":true}` ou `{"correct":false}`. Les champs invalides produisent `400`; un identifiant inconnu produit `404`. Les routes de génération et de découverte sont hors périmètre.

Exemple :

```json
{
  "firstDeclarationId": "d1",
  "secondDeclarationId": "d2",
  "designatedLiarDeclarationId": "d1"
}
```

Pour cette paire dans la fixture `#AF42`, la réponse attendue est `{"correct":true}`. `GET /declarations` expose les identifiants et noms du suspect et du lieu, les heures et `claimsAlone`; `GET /conflicts` expose le type, les deux identifiants, les heures de chevauchement et une explication lisible.

### 8. Interface et parcours

`verdict-view.js`, `api.js` et `f4-board.css` affichent les déclarations, les intervalles et les éléments de preuve. Le magnétoscope offre lecture, pause, retour, avance et réglage de vitesse. Les fiches sont accessibles au clavier (Entrée/Espace), les contrôles sont libellés et les retours utilisent `aria-live="polite"`. Une validation formelle avec lecteur d’écran reste à faire.

### 9. Tests, validation et limites

Le rapport F4 recense 12 tests dédiés :

| Groupe | Cas couverts |
|---|---|
| `InconsistencyDetectorTest` (3) | Ubiquité, solitude contredite, intervalles qui se touchent |
| `AccusationValidatorTest` (3) | Bonne déclaration mensongère, mauvais choix, paire non conflictuelle |
| `F4ControllerIntegrationTest` (6) | Fixture, conflits et chevauchements, routes hors périmètre, accusation correcte/incorrecte et identifiant inconnu |

Les rapports Surefire historiques mentionnés dans le document source comptaient 53 tests projet sans échec, mais ils ne constituent pas une nouvelle exécution. Le rapport source cite un historique JaCoCo de 80 % des instructions et 64 % des branches pour le projet; pour F4, il indique `InconsistencyDetector` à 97 % / 72 %, `AccusationValidator` à 100 % / 100 % et `F4Service` à 96 % / 70 % (instructions / branches).

Limites : la feature utilise la fixture `#AF42`; `LocalTime` ne représente pas les intervalles traversant minuit; les identifiants F4 sont textuels contrairement aux UUID de F1; les noms de l’enum mêlent anglais et français. Les migrations V3/V4 méritent une revue séparée. F8 pourra réutiliser les objets de déclaration et conflit, les ports et la validation contre la vérité terrain.

Le rapport original indique aussi que les conflits de fusion ont touché les fichiers communs (`pom.xml`, `application.properties`, `PlotTwistApplication.java`, `api.js` et `app.js`). La leçon retenue est de limiter les changements d’une branche de feature aux fichiers nécessaires et de ne pas réintroduire le socle commun depuis une branche feature.

### 10. Usage de l’IA et compétences

L’autrice déclare GitHub Copilot pour le code, les tests et le front, ainsi que Claude pour la spécification, la revue et le débogage. Les estimations restent déclaratives; les plafonds sont ceux de l’équipe.

Les propositions conservées comprenaient le balayage chronologique, le tableau de chronologie et la structure hexagonale. Les propositions de génération d’enquête et les routes `/generate`, `/seeds` et `/discoveries` ont été écartées comme hors périmètre. L’autrice déclare avoir recentré la feature, choisi les règles et validé le comportement dans le navigateur.

![Araignée IA F4 — contribution estimée et plafonds communs](diagrams/part-ia-f4.svg){.feature-radar}

| Compétence | Part IA F4 | Plafond |
|---|---:|---:|
| Idéation | 20 % | 30 % |
| Conception | 35 % | 30 % |
| Spécification | 40 % | 30 % |
| Algorithmique | 50 % | 25 % |
| Validation | 50 % | 25 % |
| Code | 75 % | 90 % |
| Tests | 60 % | 80 % |
| CI/CD | 40 % | 60 % |
| Rédaction | 50 % | 60 % |
| Débogage | 60 % | 60 % |

La moyenne non pondérée est de 48 %. L’autrice déclare prévoir pour F8 de rédiger elle-même la spécification et l’algorithme avant de recourir à l’IA.
:::

**Cohérence des migrations.** Les rapports sont présentés selon l’état actuel du dépôt : F1 crée son schéma en V1 et aligne sa fixture en V6; F4 utilise V2 à V4; F2 crée son schéma en V2.1; F3 utilise V5. Le rapport source F3 indiquait que F2 devrait employer V6 ou une version ultérieure; cette indication antérieure ne correspond pas à la migration F2 présente dans le dépôt. Les valeurs d’IA F3 sont également à confirmer, car son tableau source diverge de l’araignée consolidée retenue ci-dessus.

# Architecture et séparation des responsabilités

L’architecture respecte rigoureusement le flux unidirectionnel **front → API REST → back Java → base de données**. Le front ne communique qu’avec l’API et n’accède jamais directement à la base.

![Séparation des responsabilités et flux architectural de PlotTwist](diagrams/architecture.svg){.architecture-diagram}

::: {.architecture-table}
| Couche / besoin | Choix retenu | Rôle et responsabilités |
|---|---|---|
| Front | Web modulaire partagé (HTML5 / CSS3 / Vanilla JS) | Interface unique : plan 2D interactif, magnétoscope temporel multi-pistes, client strict de l'API |
| API REST | Spring Boot 3, Spring MVC, OpenAPI / Swagger | Endpoints sous `/api/v1`, DTOs validés (`@Valid`), documentation OpenAPI et RFC 9457 |
| Back Java | Java 21, architecture hexagonale, JGraphT | Domaine métier pur : graphes d'événements, algèbre d'intervalles d'Allen, cinématique, LCS |
| Base de données | PostgreSQL 17, Spring Data JPA, Flyway | Persistance relationnelle et schéma versionné (une migration Flyway isolée par feature) |
| Tests & Qualité | JUnit 5, Mockito, AssertJ, Testcontainers, ArchUnit | Tests unitaires (oracles d'intervalles), tests d’intégration BD/API et respect des frontières |
| Déploiement | Docker Compose, GitHub Actions | Environnement reproductible, intégration continue à chaque push, livraison versionnée |
:::

**Architecture hexagonale et packages.** Le dépôt s’organise sous `src/main/java/fr/miage/plottwist/investigation/`. Le package `domain/` isole les modèles, règles, algorithmes (Allen, Dijkstra, LCS) et graphes (JGraphT) en Java pur ; `application/` orchestre les cas d’utilisation et les ports ; `adapter/` regroupe les contrôleurs REST (`adapter/in/web`) et la persistance JPA (`adapter/out/persistence`).

**Socle Frontend commun : « Le Studio Chrono-Rashōmon ».** Pour garantir une identité graphique et une ergonomie unifiées sans dispersion, l'équipe partage un socle front unique dans `/front` :
1. *Design System unifié* : feuille de style commune (`style.css`), thème sombre polar, typographie et composants atomiques réutilisables (curseur temporel, modales, badges).
2. *Gestionnaire d'état & Client API centralisé (`api.js`)* : module singleton orchestrant les requêtes HTTP et maintenant l'état de session (`GameSession`, `seed`, progression temporelle).
3. *Dashboard modulaire en 4 vues dédiées* : chaque membre implémente son écran métier branché sur le layout commun : *Pistes des suspects* (`suspects-view.js` — Nourane), *Plan des lieux* (`timeline-view.js` — Chaïma), *Inventaire des preuves* (`clues-view.js` — Ornela), et *Table d'accusation & Reconstitution* (`verdict-view.js` — Zaineb).

# Organisation de l’équipe et démarche de réalisation

Pour allier rigueur collective et autonomie de développement, l'équipe applique un protocole méthodique en **trois temps** à chaque itération :

![Méthodologie en 3 temps : Cadrage collectif amont, Dév autonome vertical et Intégration conjointe](diagrams/cycle-feature.svg)

1. **Temps 1 — Cadrage collectif amont (Ensemble) :** Avant d’écrire la moindre ligne de code, les quatre membres se réunissent en atelier de co-conception. Elles définissent les scénarios d'interaction, formalisent les contrats d’interface REST (DTOs JSON OpenAPI), verrouillent l’entité pivot partagée `GameSession` et s'accordent sur les oracles de test d'intégration. Chacune sait exactement ce que son module attend et fournit.
2. **Temps 2 — Développement autonome vertical (Individuellement) :** Chaque membre développe sa feature de bout en bout sur sa branche Git dédiée (`feature/<nom>-<fId>`). Elle implémente verticalement les quatre couches : schéma relationnel Flyway, algorithme métier pur dans `domain/`, contrôleur REST Spring sous `/api/v1` et son composant Front dédié. Des tests unitaires rigoureux valident les propriétés de son composant en parfaite isolation.
3. **Temps 3 — Intégration collective, revues et recette (Ensemble) :** L'équipe se réunit pour la phase d'alliance. Chaque Pull Request est soumise avec sa traçabilité d'usage de l'IA et relue obligatoirement par un pair. Les branches sont fusionnées sur la branche de release : la suite de tests d'intégration (Testcontainers) s'assure que les modules fonctionnent en synergie, et une recette fonctionnelle complète est jouée à quatre sur le Dashboard unifié avant le tag de livraison.

::: {.steps-table}
| Étape | Responsabilité | Travail attendu | Critère de fin |
|---|---|---|---|
| 1. Cadrage & Spécification | **Collectif (4 membres)** | Scénario, DTOs OpenAPI, oracles et entité pivot `GameSession` | Contrats validés et branche Git créée |
| 2. Back métier & Algorithmes | **Individuel (par membre)** | Modèle métier pur Java, contraintes JGraphT, complexité et invariants | Tests unitaires de domaine au vert |
| 3. Persistance & API REST | **Individuel (par membre)** | Migration Flyway, adaptateurs JPA, endpoints Spring MVC `/api/v1` | ArchUnit et tests MockMvc validés |
| 4. Composant Front Web | **Individuel (par membre)** | Vue dédiée intégrée dans le Dashboard modulaire et branchée sur `api.js` | Scénario de la feature jouable isolément |
| 5. Intégration & Recette | **Collectif (4 membres)** | Revue croisée de PR, tests Testcontainers conjoints et recette globale | Recette validée à 4, merge et release taguée |
:::

# Protocole d’usage de l’intelligence artificielle {#protocole-ia}

L’IA est un **outil d’assistance technique encadré, jamais l’autrice de la conception métier ou de la décision**. L'architecture hexagonale et la logique de l'enquête sont conçues exclusivement par les étudiantes, maîtresses de chaque composant en soutenance.

$$\text{Humain (spécification \& invariants)} \longrightarrow \text{IA (assistance code \& tests)} \longrightarrow \text{Oracles de tests + CI/CD}$$

**Règles et traçabilité.** Interdiction formelle de commiter du code non maîtrisé, de transmettre des secrets ou d'intégrer un LLM au moteur logique. Chaque PR consigne obligatoirement l'usage de l'IA (outils, objectifs, propositions retenues ou rejetées) pour contrôler le respect des plafonds d'équipe fixés ci-dessous.

# Annexe — Part de l’IA par compétence {#annexe-part-ia}

Les parts IA R1 ci-dessous sont les moyennes arithmétiques non pondérées des estimations fournies pour les quatre features. Les plafonds sont les limites fixées par l’équipe et restent indiqués séparément.

![Diagramme en araignée des dix compétences : part IA mesurée (R1) et plafonds fixés par l’équipe](diagrams/part-ia.svg)

::: {.ia-table}
| Compétence | Niveau | Part IA moyenne (R1) | Plafond fixé par l’équipe | Justification et objectifs |
|---|---|---:|---:|---|
| Idéation | Haut | **19,5 %** | **30 %** | Idées proposées avec l’IA ; choix et arbitrages gardés par l’équipe. |
| Conception | Haut | **41,3 %** | **30 %** | Assistance à la conception, avec décisions finales portées par l’équipe. |
| Spécification | Haut | **37,5 %** | **30 %** | Aide à structurer les exigences ; règles métier revues par l’équipe. |
| Algorithmique | Haut | **33,8 %** | **25 %** | Propositions et cas limites vérifiés par les responsables de feature. |
| Validation | Haut | **43,8 %** | **25 %** | Assistance à la préparation des vérifications ; recette finale par l’équipe. |
| Code | Bas | **86,3 %** | **90 %** | Code généré ou modifié avec l’IA, puis relu par les responsables. |
| Tests | Bas | **77,5 %** | **80 %** | Aide à la rédaction et à la correction des tests ; résultats vérifiés par l’équipe. |
| CI/CD | Bas | **23,8 %** | **60 %** | Assistance variable selon les features ; pipeline contrôlé par l’équipe. |
| Rédaction | Bas | **48,3 %** | **60 %** | Brouillons et reformulations assistés ; contenu final relu par l’équipe. |
| Débogage | Bas | **62,5 %** | **60 %** | Aide au diagnostic et aux corrections ; résultats reproduits et vérifiés. |
:::
