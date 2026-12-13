---
title: "PlotTwist"
subtitle: "Dossier de lancement — Rendu R3"
author: "Nourane Hammouda · Chaïma Mabrouki · Ornela Mothu · Zaineb BenMahmoud"
date: 15 décembre 2026
lang: fr
---

**Formation :** Master 1 MIAGE Apprentissage · année universitaire 2026–2027  
**Version du document :** 1.9 · **État du projet :** v0.1.0 taguée (F1 à F4) ; v0.2.0 taguée (F5 à F8)
**Dépôt principal :** <https://github.com/nourane-hammouda/PlotTwist>  
**Page de projet :** <https://nourane-hammouda.github.io/PlotTwist/site/>

# Équipe, comptes développeurs et dépôt

PlotTwist est conçu et développé par quatre étudiantes de M1 MIAGE réunies en une équipe unique, sans laisser de binôme ou d’étudiant isolé.

| Membre | Compte développeur GitHub | Adresse configurée pour les commits |
|---|---|---|
| Nourane Hammouda | [@nourane-hammouda](https://github.com/nourane-hammouda) | `nouranehamouda09@gmail.com` |
| Chaïma Mabrouki | [@Chaimambk](https://github.com/Chaimambk) | `chaima.mbk21@gmail.com` |
| Ornela Mothu | [@ornelamt](https://github.com/ornelamt) | `ornelamothu4@gmail.com` |
| Zaineb BenMahmoud | [@zainebbmn](https://github.com/zainebbmn) | `zeyneb.b.mah04@gmail.com` |

Chaque membre a configuré son client Git avec son identifiant et son adresse officielle afin de garantir la traçabilité des commits et des pull requests. Le dépôt unique héberge l'ensemble du projet : back Java, API REST, front web et ce dossier versionné dans `/doc`.

# Projet et vision : « Chrono-Rashōmon »

PlotTwist est un **jeu d’enquête policière à reconstitution temporelle multi-points de vue** (*Chrono-Rashōmon*). L’enquêteur confronte les versions subjectives de suspects aux lieux et aux traces matérielles pour repérer des incompatibilités et progresser vers une accusation. Le dépôt contient aujourd’hui les features F1 à F8 ; la reconstitution complète de la vérité et le dénouement temporel restent des objectifs ultérieurs.

**Le concept : l’effet Rashōmon sur une chronologie interactive.** Chaque suspect présente sa version des faits. Les features disponibles décrivent les profils et récits (F1), les lieux (F2), les traces (F3), les conflits et accusations initiales (F4), les complots secondaires (F5), les trajets plausibles (F6), les interférences temporelles (F7) et la confrontation par preuves (F8). Ces résultats n’ont pas tous la même source ni le même niveau d’intégration : les limites connues sont précisées dans les fiches ci-dessous.

**Le Plot Twist : une piste narrative prévue, pas une fonction livrée.** Le décalage temporel de 45 minutes et la révélation médico-légale décrits dans l’idée initiale sont une hypothèse de scénario pour une version ultérieure. F1 à F8 ne déplacent pas la chronologie et ne reconstituent pas encore la vérité objective complète. F8 peut révéler un complot secondaire issu de F5, sans identifier le meurtrier.

::: {.comparison-table}
| Dimension | Cluedo | MindCrime | PlotTwist (Chrono-Rashōmon) |
|---|---|---|---|
| **Question centrale** | Énigme statique sous contraintes CSP | Détection de mensonges & duel de bluff | **« Comment réconcilier plusieurs récits contradictoires ? »** |
| **Le temps** | Donnée figée à vérifier | Fenêtres horaires basiques | **Magnétoscope interactif multipiste (récits superposés)** |
| **Les personnages** | Porteurs passifs d'indices | Adversaires / menteurs | **Témoins subjectifs (Effet Rashōmon) aux alibis fragiles** |
| **Ce qui compte** | Preuve formelle, combinaison | Stratégie d’interrogatoire | **Résolution d'interférences temporelles et glissement du twist** |
| **Mode de jeu** | Solo académique | 2 modes (enquêteur / criminel) | **Solo d'analyse temporelle et de reconstitution de la vérité** |
| **Algorithmes clés** | AC-3, logique épistémique | Expectimax, Dijkstra basique | **Algèbre d'intervalles d'Allen, Dijkstra cinématique, sous-graphes, LCS** |
:::

Cette comparaison présente le positionnement visé du projet ; les capacités
effectivement livrées sont celles des fiches F1 à F8 et de la feuille de route
ci-dessus.

La graine déterministe (*Seed* `#AF42`) assure la reproductibilité des données de démonstration ; elle ne signifie pas que l’ensemble des fonctionnalités soit déjà une génération procédurale complète.

![Parcours d’une enquête Chrono-Rashōmon : du magnétoscope multi-récits à la vérité objective](diagrams/parcours-enquete.svg)

# Parcours cible et état disponible

Le parcours ci-dessous décrit l’expérience visée. Les capacités réellement présentes dans la branche `develop` sont F1 à F8 ; le Plot Twist temporel et le rejeu complet de la vérité ne sont pas encore implémentés.

1. **En tant que joueur**, je consulte l’enquête de démonstration `#AF42`, ses profils, récits et lieux.
2. **En tant que joueur**, je navigue sur le magnétoscope temporel, observe les silhouettes sur le plan et repère les incohérences.
3. **En tant que joueur**, je consulte les conflits F4, les trajets F6 et les interférences F7 ; ces signaux sont des aides à l’enquête, pas une preuve automatique de culpabilité.
4. **En tant que joueur**, je confronte certains suspects avec des traces et consulte les complots secondaires dans les limites des fixtures F5 et F8.
5. **En tant que joueur**, je soumets une accusation F4, que le serveur compare à la vérité terrain de la fixture.
6. **En tant qu’équipe**, nous visons ensuite un scénario de Plot Twist et une reconstitution finale, qui restent à concevoir et valider.

# Plan des features

L’équipe s’appuie sur un **socle commun préliminaire (v0.0)** : squelette d'architecture hexagonale, pipeline CI/CD GitHub Actions, conteneurisation PostgreSQL 17 et entité pivot partagée `GameSession`.

Le plan attribue **une feature nominative par membre et par livraison** (soit 4 membres × 3 livraisons = 12 features au total). Chaque feature est intégrée au socle commun et conçue pour être testée ; selon son périmètre, elle traverse les couches nécessaires et réutilise des services, fixtures ou données déjà livrés. Une table et une migration propres à chaque feature ne sont pas systématiques :

::: {.features-table}
| Version cible | Nourane Hammouda *(Récits & Relations)* | Chaïma Mabrouki *(Espace & Cinématique)* | Ornela Mothu *(Preuves & Conflits)* | Zaineb BenMahmoud *(Magnétoscope & Verdict)* |
|---|---|---|---|---|
| **v0.1.0 · taguée** | **F1 · Profils et récits** : Déclarations subjectives et multigraphe de co-participation. | **F2 · Plan des lieux** : Pièces, passages, distances directes et connexité. | **F3 · Traces matérielles** : Indices horodatés, source, fait lié et lieu facultatif. | **F4 · Conflits et verdict** : Incompatibilités de la fixture et comparaison d’une accusation à la vérité terrain. |
| **v0.2.0 · taguée** | **F5 · Motifs et complots secondaires** : Chemins de co-participation calculés par BFS ; textes narratifs encore déterministes et prédéfinis. *[F1]* | **F6 · Trajectoires** : Dijkstra sur le plan F2 et comparaison du temps de marche aux alibis F4. *[F2, F4]* | **F7 · Interférences** : Relations d’Allen sur les récits F1 admissibles et les traces F3 ; une durée absente vaut 15 minutes. *[F1, F3]* | **F8 · Confrontation** : Réaction à une trace et révélation possible d’un complot F5 ; profils et preuves restent en fixture. *[F3, F4, F5]* |
| **v1.0.0 · objectif ultérieur** | **F9 · Plot Twist narratif** : Catalogue de twists et réécriture sous invariant de résolubilité. *[à spécifier]* | **F10 · Recalibration spatio-temporelle** : Glissement de la chronologie et convergence vers le lieu fatal. *[à spécifier]* | **F11 · Preuve pivot** : Indice révélant le décalage temporel. *[à spécifier]* | **F12 · Reconstitution et score** : Rejeu de la vérité objective et score. *[à spécifier]* |
:::

Les fiches techniques détaillées de F1 à F7, avec leurs diagrammes, sont
intégrées à ce dossier ; F8 y figure sous forme de fiche synthétique.

La v0.1.0 (F1 à F4) et la v0.2.0 (F5 à F8) sont identifiées par un tag de
release. La recalibration temporelle, le Plot Twist et le rejeu animé
complet restent dans la feuille de route et ne doivent pas être présentés
comme livrés. Les tests de déterminisme s’appliquent aux composants qui les
vérifient explicitement ; ils ne certifient pas encore la résolubilité globale
d’une enquête générée.

# Fiches techniques détaillées des features v0.1.0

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

Limites : la feature utilise la fixture `#AF42`; `LocalTime` ne représente pas les intervalles traversant minuit; les identifiants F4 sont textuels contrairement aux UUID de F1; les noms de l’enum mêlent anglais et français. Les migrations V3/V4 méritent une revue séparée. F8 réutilise les déclarations F4 pour confronter les traces, tandis que l’accusation du meurtre reste un cas d’utilisation distinct.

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

**Cohérence des migrations et des dépendances.** Les versions Flyway sont uniques : V7 crée les tables F5, V8 ajoute les champs facultatifs F1 et V9 ajoute les deux déclarations de démonstration F6. F6, F7 et F8 ne créent pas de table propre. F7 dérive ses alibis des événements F1 de type `LOCATION` ou `ALIBI`, avec participant unique et lieu renseigné, et compare ces intervalles aux traces F3. F8 conserve ses profils, versions de repli et preuves en fixture, mais récupère ses secrets dans les complots F5; seuls les trois profils F8 déjà définis sont confrontables. Ces frontières sont détaillées dans les fiches suivantes. Les valeurs d’IA et les validations indiquées dans les rapports individuels sont des déclarations propres à chaque feature, pas une mesure consolidée des huit features.

# Fiches techniques des features v0.2.0

Les quatre features suivantes forment la livraison v0.2.0, identifiée par le
tag `v0.2.0`. Les fiches F5, F6 et F7
suivent le même plan en dix rubriques que les fiches F1 à F4 et décrivent le
comportement effectif du code ; F8 est présentée sous forme de fiche synthétique.

::: {.feature-sheet}
## F5 — Motifs de mensonges et complots secondaires

**Version :** v0.2.0 · **Responsable :** Nourane Hammouda · **Moyenne IA déclarée :** 34,5 %.

### 1. Objectif et valeur métier

F5 enrichit l’enquête avec des complots secondaires de type vol ou chantage. Ces intrigues expliquent pourquoi un suspect peut mentir pour protéger un secret sans être coupable du crime principal. La feature réutilise les suspects et les récits de F1, construit un graphe des co-participations et y cherche, par un parcours en largeur, le plus court chemin entre deux suspects. Le chemin obtenu devient la chaîne des personnes impliquées dans le complot.

F5 ne désigne pas le meurtrier, ne valide aucune accusation et ne modifie pas la vérité terrain de F4. Ses complots sont en revanche la source des secrets que F8 fait avouer.

### 2. Périmètre et scénarios

Au démarrage, `F5Fixture` génère les complots de `#AF42` après le chargement de la fixture F1. Le joueur les consulte dans l’onglet « Suspects & relations » : titre, motif (« Vol » ou « Chantage »), description et chemin des suspects, présentés par leur nom. Une nouvelle génération pour une seed remplace intégralement ses anciens complots.

Pour `#AF42`, la génération produit quatre complots :

| Complot | Motif | Chemin BFS |
|---|---|---|
| La bijouterie disparue | `THEFT` | Gabriel Moreau → Éloïse Varenne |
| Le vol du badge | `THEFT` | Léonard Faye → Gabriel Moreau → Éloïse Varenne → Thomas Rivière |
| Le secret familial | `BLACKMAIL` | Gabriel Moreau → Mina Sorel |
| La menace de Mina | `BLACKMAIL` | Léonard Faye → Gabriel Moreau → Éloïse Varenne |

F5 n’ajoute ni suspect ni événement F1 et ne modifie pas les récits sources.

### 3. Modèle métier et invariants

`SecondaryPlot` porte un identifiant UUID, la seed, le motif `LieMotif` (`THEFT` ou `BLACKMAIL`), l’initiateur, la cible, un titre, une description et le chemin ordonné `suspectPath`. Les identifiants sont dérivés de la seed, du motif et de l’index du complot, ce qui rend la génération déterministe.

Le constructeur impose une seed non vide de 16 caractères au plus, un titre de 160 caractères au plus et une description de 2 000 caractères au plus. Le chemin compte au moins deux suspects, sans identifiant nul ni répété. Son premier et son dernier élément doivent être l’initiateur et la cible. La liste est copiée de manière immuable.

| Élément | Rôle |
|---|---|
| `SecondaryPlot` | Complot secondaire et son chemin ordonné de suspects |
| `LieMotif` | Motif du complot : vol ou chantage |
| `SecondaryPlotGenerator` | Construction du graphe de co-participation et BFS |
| `SuspectProfile`, `SubjectiveEvent` | Modèles F1 lus en entrée, jamais modifiés |

Les données F1 ne contiennent pas de champ « secret », « vol » ou « chantage ». Les paires d’extrémités sont choisies selon l’ordre alphabétique des noms et reçoivent des titres et descriptions prédéfinis.

### 4. Algorithme et résultat métier

`buildAdjacency` crée un sommet par profil, puis relie chaque paire de participants d’un même événement F1, quel que soit son type. Les voisins sont stockés dans des ensembles : plusieurs récits entre les mêmes suspects ne dupliquent pas l’arête. Un événement à un seul participant ne crée aucune arête, et les participants inconnus des profils sont ignorés.

`shortestPath` applique un BFS classique : une file FIFO `ArrayDeque`, un ensemble `visited` marqué dès l’insertion dans la file, une table des prédécesseurs pour reconstruire le chemin, et un tri des voisins par UUID avant leur exploration. La file FIFO garantit un chemin minimal en nombre d’arêtes dans ce graphe non pondéré. Le marquage à l’insertion évite les doublons et termine en présence de cycles. Le tri départage les chemins de même longueur. Une paire non connectée renvoie un chemin vide et ne produit aucun complot.

Le parcours coûte `O(V + E)` en temps et `O(V)` en mémoire, plus le tri des voisinages (`Σ d(v) log d(v)` sur les sommets explorés). Un événement de `k` participants examine `k(k−1)/2` paires, et F1 limite `k` à 4. F5 n’utilise pas JGraphT : une structure simple suffit pour ce parcours.

### 5. Architecture et diagramme de classes

`F5Controller` reçoit les requêtes HTTP et délègue au port entrant `F5UseCases`. `F5Service` lit les données F1 via `F1UseCases`, appelle `SecondaryPlotGenerator`, puis remplace les complots de la seed par le port sortant `SecondaryPlotRepository`, réalisé par `SpringSecondaryPlotRepository`. `F5Fixture` déclare le service et lance la génération de démonstration, après la fixture F1 (`@DependsOn("loadF1Fixture")`). Côté F8, `F5ConfrontationSecretAdapter` convertit ces complots en secrets de confrontation.

Flux : `suspects-view.js` → `F5Controller` → `F5Service` → `SecondaryPlotGenerator` → `SecondaryPlotRepository` → adaptateur JPA.

![Diagramme de classes F5 : générateur, service, API et persistance](diagrams/f5-classes.svg)

### 6. Persistance et schéma

La migration V7 crée deux tables. `f5_secondary_plot` contient `id`, `seed VARCHAR(16)`, `motif`, `initiator_id`, `target_id`, `title` et `description` ; l’initiateur et la cible sont des clés étrangères vers `suspect_profile(id)`. `f5_secondary_plot_suspect` stocke le chemin : `plot_id`, `position` et `suspect_id`, avec une clé primaire `(plot_id, position)`, une clé étrangère vers le complot (suppression en cascade) et une autre vers `suspect_profile(id)`. La position est gérée par `@OrderColumn`, et l’index `idx_f5_secondary_plot_seed` sert les recherches par seed.

Le schéma garantit l’existence des profils référencés, mais pas qu’ils appartiennent à la même seed que le complot : le générateur et l’adaptateur le vérifient. L’unicité des suspects dans un chemin est contrôlée par le domaine, sans contrainte `UNIQUE` en base.

![Schéma relationnel F5 et références aux profils F1](diagrams/f5-data-model.svg)

### 7. API REST

Le préfixe commun est `/api/v1/f5` ; le paramètre `seed` vaut `#AF42` par défaut.

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/plots?seed=...` | Complots de la seed |
| `GET` | `/plots/{id}?seed=...` | Un complot ; `404` ProblemDetail s’il n’existe pas pour cette seed |
| `POST` | `/generate?seed=...` | Génère et remplace les complots ; `201` |
| `GET` | `/summary?seed=...` | `plotCount`, `theftCount`, `blackmailCount` |

Exemple d’élément renvoyé par `GET /plots` :

```json
{
  "seed": "#AF42",
  "motif": "THEFT",
  "title": "La bijouterie disparue",
  "description": "Un bijou précieux manque et la déclaration protège son véritable détenteur.",
  "suspectPath": ["uuid-gabriel", "uuid-eloise"]
}
```

Les UUID de `suspectPath` sont ceux des profils F1. La recherche par identifiant est limitée à la seed demandée.

### 8. Interface et parcours

`suspects-view.js` affiche les complots sous les profils et récits F1. Les UUID du chemin sont convertis en noms à partir des profils F1, et le motif est traduit en « Vol » ou « Chantage ». Le chargement F5 est isolé : une erreur F5 s’affiche séparément, avec la possibilité de réessayer, sans masquer les informations F1. Le front ne déclenche pas lui-même `POST /generate` et ne propose pas de formulaire de création de secret.

### 9. Tests, validation et limites

F5 compte 12 tests dédiés :

| Groupe | Cas couverts |
|---|---|
| `SecondaryPlotGeneratorTest` (6) | Plus court chemin et deux motifs, absence de route, cycles, liens répétés, suspects isolés ou déconnectés, départage déterministe, entrées vides, événements d’une autre seed |
| `SecondaryPlotTest` (2) | Suspects répétés refusés, textes vides ou trop longs refusés |
| `F5ServiceTest` (1) | Régénération à partir des données F1 courantes et remplacement des résultats |
| `F5ControllerTest` (3) | Génération et exposition des quatre complots, `404` limité à la seed, suppression des complots obsolètes et de leurs chemins |

La suite complète du projet passe (161 tests). Aucun test PostgreSQL dédié (Testcontainers) n’existe pour F5 : les migrations sont rejouées sous H2.

Limites : le chemin BFS fournit une chaîne narrative entre deux suspects, mais ne prouve pas que le vol ou le chantage affiché est attesté par les récits. Les arêtes proviennent de tous les types de récits F1, pas seulement de `RELATION`. Les titres et descriptions sont prédéfinis. Modéliser explicitement des secrets demandera une décision fonctionnelle et un contrat de données.

### 10. Usage de l’IA et compétences

L’IA a aidé à structurer les exigences, à analyser les cas limites du BFS, à écrire le code et les tests, à déboguer et à rédiger le rapport. Le cadrage, le choix de conserver le casting et les données de démonstration, ainsi que la validation des résultats, restent ceux de la responsable. Aucun travail CI/CD propre à F5 n’a été nécessaire.

![Araignée IA F5 — contribution estimée et plafonds communs](diagrams/part-ia-f5.svg){.feature-radar}

| Compétence | Part IA F5 | Plafond |
|---|---:|---:|
| Idéation | 10 % | 30 % |
| Conception | 20 % | 30 % |
| Spécification | 20 % | 30 % |
| Algorithmique | 25 % | 25 % |
| Validation | 25 % | 25 % |
| Code | 70 % | 90 % |
| Tests | 65 % | 80 % |
| CI/CD | 0 % | 60 % |
| Rédaction | 75 % | 60 % |
| Débogage | 35 % | 60 % |

La moyenne non pondérée est de 34,5 % (21 % pour les compétences de haut niveau, 49 % pour celles de bas niveau). La rédaction dépasse le plafond de 15 points : le rapport initial a été largement préparé avec l’IA et doit être repris par la responsable.
:::

::: {.feature-sheet}
## F6 — Trajectoires et cinématique

**Version :** v0.2.0 · **Responsable :** Chaïma Mabrouki · **Moyenne IA déclarée :** 45 %.

### 1. Objectif et valeur métier

F6 répond à une question simple : **un suspect avait-il le temps d’aller d’un lieu à l’autre ?** Les déclarations F4 indiquent où et quand chaque suspect dit avoir été ; le plan F2 donne les distances entre les pièces. F6 combine les deux. Si le temps de marche dépasse le temps disponible, ou si deux déclarations dans des lieux différents se chevauchent, l’alibi est impossible.

F6 apporte une contradiction que F4 ne peut pas voir : des horaires qui ne se chevauchent pas, mais qui sont incompatibles avec la distance.

### 2. Périmètre et scénarios

Dans l’onglet Chronologie, le joueur choisit un suspect, puis un de ses trajets, compare le temps disponible et la distance, et répond **Possible** ou **Impossible**. Le jeu lui indique ensuite s’il a raison et pourquoi.

La fixture `#AF42` produit trois trajets à vérifier :

| Suspect | Trajet | Distance | Temps disponible | Verdict |
|---|---|---:|---:|---|
| Mina Sorel | `d3` scène → `d4` régie | 14 m | −600 s (chevauchement) | Impossible |
| Thomas Rivière | `d5` scène → `d7` régie | 14 m | 10 s | Possible, de justesse |
| Thomas Rivière | `d7` régie → `d8` scène | 14 m | 1 s | Impossible |

F6 lit les déclarations mais ne les modifie jamais.

### 3. Modèle métier et invariants

| Élément | Rôle |
|---|---|
| `LocationClaim` | Déclaration : suspect, lieu, heure de début et de fin |
| `SpatialGraph` | Plan F2 : pièces reliées par des passages pondérés en mètres |
| `SpatialRoute` | Plus court chemin : pièces traversées et distance totale |
| `TravelAssessment` | Résultat d’un trajet : deux déclarations, chemin, temps disponible, temps de marche minimal et verdict |
| `TrajectoryAnalyzer` | Règles de formation et d’évaluation des trajets |

Une déclaration commence strictement avant sa fin ; identifiants et noms ne sont jamais vides ; les distances sont positives ; la vitesse de marche doit être finie et strictement positive. Si une déclaration cite une pièce absente du plan, l’analyse lève `PlaceNotFoundException` au lieu d’inventer un chemin.

### 4. Algorithme et résultat métier

Pour chaque suspect, `TrajectoryAnalyzer` trie les déclarations par début, fin puis identifiant. Pour chaque déclaration, il cherche parmi les précédentes :

1. celles qui la **chevauchent dans un autre lieu** : chacune forme un trajet à évaluer, même si elles ne sont pas adjacentes dans le tri ;
2. à défaut, une déclaration qui la chevauche dans le **même lieu** : le trajet est retenu sans temps de marche ;
3. à défaut, la déclaration terminée le plus récemment avant son début.

Le plus court chemin est calculé par **Dijkstra** (`DijkstraShortestPath` de JGraphT) sur le graphe F2. Le temps de marche minimal vaut la distance divisée par **1,4 m/s**. Le temps disponible est l’écart entre la fin de la première déclaration et le début de la seconde ; il devient négatif en cas de chevauchement. Un trajet est possible si un chemin existe et, pour deux lieux différents, si le temps disponible couvre le temps de marche. Deux pièces sans chemin rendent le trajet impossible.

Pour `n` déclarations d’un suspect, le tri coûte `O(n log n)` et la recherche des prédécesseurs `O(n²)` au pire. Chaque Dijkstra coûte `O((P + A) log P)` pour `P` pièces et `A` passages.

### 5. Architecture et diagramme de classes

`F6Controller` reçoit la requête et `F6ExceptionHandler` transforme une pièce inconnue en `409 Conflict`. `F6Service`, déclaré par `F6Configuration`, lit les déclarations via `F4UseCases` et le plan via `PlaceQueryPort` (F2), puis délègue à `TrajectoryAnalyzer`, qui ne dépend ni de Spring ni de la base.

Flux : `timeline-view.js` → `F6Controller` → `F6Service` → `F4UseCases` / `PlaceQueryPort` → `TrajectoryAnalyzer` → `SpatialGraph`.

![Architecture F6 : analyse des déclarations sur le graphe spatial](diagrams/f6-architecture.svg)

### 6. Persistance et schéma

F6 ne crée aucune table et n’enregistre aucun résultat : elle relit les données F4 et F2 à chaque appel. La migration V9 ajoute à `f4_declaration` deux déclarations de démonstration pour Thomas (`d7` à 21:20:10–21:21 en régie et `d8` à 21:21:01–21:22 sur scène), sans créer de nouveau conflit pour F4. Cette migration s’appelait auparavant V7, numéro déjà pris par F5. Elle a été renumérotée pour que chaque version Flyway reste unique ; une base qui aurait appliqué l’ancienne V7 doit être recréée ou réparée avec `flyway repair`.

### 7. API REST

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/api/v1/f6/trajectories` | Trajets à vérifier et verdicts |

Chaque élément indique le suspect, les deux déclarations (lieu et horaires), le chemin (`routePlaceIds`), `routeFound`, la distance (`distanceMetres`), le temps disponible (`availableSeconds`), le temps de marche minimal (`minimumTravelSeconds`) et le verdict (`feasible`). Sans chemin, `routeFound` vaut `false` et la distance `null` ; une pièce inconnue produit `409` ProblemDetail.

Exemple pour Mina Sorel :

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

`availableSeconds` vaut −600 : Mina arriverait en régie dix minutes avant d’avoir quitté la scène.

### 8. Interface et parcours

`timeline-view.js` guide le joueur en trois étapes numérotées : suspect, trajet, réponse. Seuls les suspects ayant au moins un trajet sont proposés ; le verdict reste caché jusqu’à la réponse ; le chemin peut être tracé sur le plan F2 ; les réponses sont conservées dans le stockage local du navigateur. Si le serveur ne répond pas, la vue recalcule les trajets à partir des données de démonstration avec les mêmes règles et prévient le joueur. L’animation du trajet est désactivée lorsque le navigateur demande de réduire les animations.

### 9. Tests, validation et limites

F6 compte 13 tests dédiés :

| Groupe | Cas couverts |
|---|---|
| `TrajectoryAnalyzerTest` (9) | Plus court chemin et trajet possible, écart trop court, chevauchement dans deux pièces, chevauchement imbriqué non adjacent, même pièce avec ou sans chevauchement, pièces déconnectées, pièce inconnue |
| `F6ServiceTest` (1) | Combinaison des déclarations F4 et du graphe F2 |
| `F6ControllerTest` (2) | Chemin et verdict, `409` pour une pièce inconnue |
| `F6ControllerIntegrationTest` (1) | Données réelles `#AF42` et vrai plan F2 : trajets limités par la distance et conflits d’intervalles |

La suite complète du projet passe (161 tests), y compris la règle d’architecture ArchUnit. Le parcours a aussi été vérifié à la main dans le navigateur.

Limites : les heures F4 n’ont pas de date, donc un créneau qui traverse minuit n’est pas géré ; la vitesse de marche est fixe pour tous ; l’interface n’a pas de tests automatisés.

### 10. Usage de l’IA et compétences

La responsable a cadré le besoin, défini le périmètre et les scénarios de démonstration, repéré une incohérence dans le verdict, validé les choix métier et testé le parcours dans le navigateur. GitHub Copilot puis Claude Code ont écrit le code back et front sous sa direction et avec sa relecture, écrit et lancé la plupart des tests, aidé à résoudre les problèmes de démarrage et de connexion à PostgreSQL, et mis en forme la fiche. F6 n’a demandé aucun changement du pipeline CI/CD.

![Radar F6 : part IA déclarée par compétence et plafonds communs](diagrams/f6-part-ia.svg){.feature-radar}

| Compétence | Part IA F6 | Plafond |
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

La moyenne est de 45 %. Trois compétences dépassent le plafond : la validation (une partie des vérifications lancée par l’IA), la rédaction (mise en forme de la fiche) et le débogage (diagnostic des problèmes de démarrage et de connexion à PostgreSQL).
:::

::: {.feature-sheet}
## F7 — Détection des interférences temporelles

**Version :** v0.2.0 · **Responsable :** Ornela Mothu · **Moyenne IA déclarée :** 62 %.

### 1. Objectif et valeur métier

F7 détecte les incompatibilités temporelles et géographiques entre les déclarations des suspects, et entre ces déclarations et les traces matérielles. Elle compare des intervalles selon les **13 relations d’Allen** et signale trois formes d’interférence : un suspect dans deux lieux à la fois, une solitude contredite par un autre suspect, et une solitude contredite par une trace située. Une interférence est un signal à examiner, pas une preuve de mensonge ni une conclusion de culpabilité.

### 2. Périmètre et scénarios

Le joueur ouvre le carnet d’indices : la section « Interférences détectées » liste chaque contradiction possible, avec son type, les deux éléments en cause et leur relation temporelle en français (« contient », « chevauche »…).

Pour `#AF42`, la fixture F1 ajoute de façon idempotente deux alibis solitaires en loge 3 :

| Récit F1 | Lieu | Intervalle (Paris) |
|---|---|---|
| Éloïse affirme être seule en loge 3 | `r3` | 21:00–21:30 |
| Gabriel affirme être seul en loge 3 | `r3` | 21:15–21:25 |

F7 signale une interférence `SOLITUDE_CONTRADICTED_BY_SUSPECT` de relation `CONTAINS`. Ces horaires sont ceux des déclarations F4 `d1` et `d2`, ce qui aligne F7 sur le conflit déjà connu de F4. Chaque trace F3 ajoutée en loge 3 pendant ce créneau produit en plus une interférence `SOLITUDE_CONTRADICTED_BY_TRACE` pour chacun des deux alibis.

### 3. Modèle métier et invariants

| Élément | Rôle |
|---|---|
| `TimeInterval` | Intervalle `[début, fin)`, le début strictement avant la fin |
| `AllenRelation` | Les 13 relations d’Allen, leur inverse et `sharesTime()` |
| `Claim` | Déclaration : suspect, lieu, intervalle, solitude et libellé |
| `TraceMark` | Trace F3 située, élargie à un intervalle |
| `Interference` | Type, deux libellés et relation d’Allen qui les lie |
| `InterferenceType` | `UBIQUITY`, `SOLITUDE_CONTRADICTED_BY_SUSPECT`, `SOLITUDE_CONTRADICTED_BY_TRACE` |

Seules `BEFORE`, `MEETS`, `AFTER` et `MET_BY` ne partagent aucun instant : deux intervalles qui se touchent ne se contredisent pas. Les neuf autres relations impliquent un temps commun.

**Comment on obtient « seul ».** Un récit F1 de type `LOCATION` ou `ALIBI` dont l’unique participant est son déclarant est lu comme une déclaration de solitude. Les récits `RELATION` et `ACTIVITY` ne sont pas retenus : avec un seul participant, ils ne disent pas que la personne est seule quelque part. Aucun champ supplémentaire n’est donc nécessaire dans le modèle F1.

### 4. Algorithme et résultat métier

`F7Service` construit les entrées du détecteur :

1. il lit les événements F1 de la seed et garde ceux de type `LOCATION` ou `ALIBI`, à participant unique égal au déclarant et avec un `placeId` ;
2. l’intervalle va de `occurredAt` à `endsAt`, ou dure 15 minutes si aucune fin n’est fournie ;
3. il lit les traces F3, ignore celles sans lieu et transforme chacune en intervalle de deux minutes centré sur son instant (tolérance de ±1 minute).

`InterferenceDetector` compare ensuite chaque paire de déclarations une seule fois. Si leur relation partage du temps, c’est une **ubiquité** pour un même suspect dans deux lieux différents, ou une **solitude contredite par un suspect** pour deux suspects au même lieu dont l’un se dit seul. Chaque déclaration solitaire est enfin comparée à chaque trace du même lieu : un temps commun donne une **solitude contredite par une trace**.

Le coût est `O(n²)` pour `n` déclarations et `O(n·m)` pour `m` traces ; chaque paire n’est signalée qu’une fois.

### 5. Architecture et diagramme de classes

`F7Controller` expose la route et délègue au port entrant `F7UseCases`. `F7Service` lit les récits via `F1UseCases` et les traces via le port `TraceRepository` de F3, puis appelle `InterferenceDetector`. Le domaine (`AllenRelation`, `InterferenceDetector` et les modèles) est en Java pur. F7 n’a plus de source d’alibis propre : l’ancienne fixture `FixtureClaimSource` a été retirée au profit des récits F1.

Flux : `clues-view.js` → `F7Controller` → `F7Service` → `F1UseCases` / `TraceRepository` → `InterferenceDetector`.

![Flux de détection F7 : alibis, traces, relations d’Allen et types d’interférence](diagrams/f7-interferences.svg)

### 6. Persistance et schéma

F7 ne crée aucune table et ne stocke aucun résultat. Elle lit `subjective_event`, dont la migration V8 a ajouté les colonnes facultatives `place_id` et `ends_at`, et `physical_trace` (F3, migration V5) via `occurred_at` et `location_id`. Les identifiants de lieu sont ceux du plan F2 (`r1` à `r4`), ce qui permet de comparer directement récits et traces.

### 7. API REST

| Méthode | Route | Résultat |
|---|---|---|
| `GET` | `/api/v1/f7/interferences?seed=...` | Interférences détectées pour la seed |

La seed vaut `#AF42` par défaut et ne peut dépasser 16 caractères (`400` sinon). Une seed sans récit admissible renvoie une liste vide. Exemple de réponse pour `#AF42` :

```json
[
  {
    "type": "SOLITUDE_CONTRADICTED_BY_SUSPECT",
    "first": "Éloïse affirme être seule en loge 3",
    "second": "Gabriel affirme être seul en loge 3",
    "relation": "CONTAINS"
  }
]
```

### 8. Interface et parcours

`clues-view.js` affiche la section « Interférences détectées » dans le carnet d’indices, sous les traces F3. Chaque carte présente le type traduit (« Ubiquité », « Solitude contredite par un suspect », « Solitude contredite par une trace »), les deux éléments et la relation temporelle en français. Un bandeau rappelle qu’il s’agit de contradictions possibles, pas de preuves. Une erreur de chargement s’affiche dans la section avec `role="alert"` sans bloquer le reste du carnet.

### 9. Tests, validation et limites

F7 compte 18 tests dédiés :

| Groupe | Cas couverts |
|---|---|
| `AllenRelationTest` (2) | Seules quatre relations sans temps commun, intervalle à début strictement antérieur à la fin |
| `InterferenceDetectorTest` (7) | Ubiquité, intervalles qui se touchent, solitude contredite par un suspect ou par une trace, absence de contradiction sans solitude ou dans un autre lieu, paire signalée une seule fois |
| `F7ServiceTest` (5) | Dérivation des alibis F1 admissibles, exclusion des autres récits et des récits sans lieu, durée par défaut de 15 minutes, fin explicite, traces sans lieu ignorées |
| `F7ApiIntegrationTest` (4) | Interférence issue des alibis F1, interférences ajoutées par une trace, seed inconnue, seed trop longue |

La suite complète du projet passe (161 tests). L’application a aussi été vérifiée sur PostgreSQL : `GET /api/v1/f7/interferences` renvoie l’interférence attendue à partir des récits F1 stockés.

Limites : la durée par défaut de 15 minutes et la tolérance de ±1 minute sont des hypothèses ; seuls les récits solitaires avec lieu sont comparés, si bien qu’une présence partagée à plusieurs n’entre pas dans la détection ; une trace est supposée prouver une présence sur place. Une interférence reste une contradiction possible, à confirmer par le joueur.

### 10. Usage de l’IA et compétences

La responsable a fourni l’estimation ci-dessous. La spécification métier (relations d’Allen, définition de la solitude, hypothèses de durée et de tolérance) est décrite aux rubriques 3 et 4, et le raccordement aux récits F1 en applique les règles. Aucun travail CI/CD propre à F7 n’a été nécessaire.

![Araignée IA F7 — contribution estimée et plafonds communs](diagrams/part-ia-f7.svg){.feature-radar}

| Compétence | Plafond | Part IA F7 | Part humaine | Écart (pts) | Situation |
|---|---:|---:|---:|---:|---|
| Idéation | 30 % | 30 % | 70 % | 0 | Au plafond |
| Conception | 30 % | 70 % | 30 % | +40 | Dépasse |
| Spécification | 30 % | 45 % | 55 % | +15 | Dépasse |
| Algorithmique | 25 % | 85 % | 15 % | +60 | Dépasse |
| Validation | 25 % | 60 % | 40 % | +35 | Dépasse |
| Code | 90 % | 95 % | 5 % | +5 | Dépasse |
| Tests | 80 % | 95 % | 5 % | +15 | Dépasse |
| CI/CD | 60 % | 0 % | 100 % | −60 | Sous le plafond |
| Rédaction | 60 % | 60 % | 40 % | 0 | Au plafond |
| Débogage | 60 % | 80 % | 20 % | +20 | Dépasse |
| **Moyenne non pondérée** | **49 %** | **62 %** | **38 %** | **+13** | |

La moyenne non pondérée est de 62 % (58 % pour les compétences de haut niveau, 66 % pour celles de bas niveau). Sept compétences dépassent leur plafond, surtout l’algorithmique (+60 points), la conception (+40) et la validation (+35) : ces dépassements sont déclarés tels quels et doivent être justifiés par la responsable.
:::

::: {.feature-sheet .feature-sheet-last}
## F8 — Mécanique de confrontation

F8 applique une trace à un suspect et met à jour son état de confrontation :
classement de la preuve, sang-froid, choix d’une version de repli, score et
éventuelle révélation progressive d’un secret secondaire. Son moteur est
déterministe et utilise un automate à cinq états. F8 ne désigne pas le meurtrier
et ne modifie pas la vérité terrain de F4.

| Aspect | Comportement actuel |
|---|---|
| Dépendances | Déclarations F4 ; traces F8 en fixture ; complots F5 pour les secrets |
| API | `GET /api/v1/f8/suspects`, `GET /api/v1/f8/traces`, `POST /api/v1/f8/confrontations`, `POST /api/v1/f8/reset` |
| Persistance | Aucune : l’état est gardé en mémoire et réinitialisé au redémarrage |
| Limites | Trois suspects de démonstration ; narration des secrets encore provisoire ; Mina reste hors confrontation afin de séparer cette mécanique du verdict du meurtre |

![Diagramme de classes F8 : moteur de confrontation et adaptateurs](diagrams/f8-classes.svg)

![Automate de confrontation F8 à cinq états](diagrams/f8-automate.svg)

Le [rapport F8](feature-f8.md) documente les règles exactes, l’API, les tests
et les limites de validation constatées.
:::

# Architecture et séparation des responsabilités

L’architecture respecte rigoureusement le flux unidirectionnel **front → API REST → back Java → base de données**. Le front ne communique qu’avec l’API et n’accède jamais directement à la base.

![Séparation des responsabilités et flux architectural de PlotTwist](diagrams/architecture.svg){.architecture-diagram}

::: {.architecture-table}
| Couche / besoin | Choix retenu | Rôle et responsabilités |
|---|---|---|
| Front | Web modulaire partagé (HTML5 / CSS3 / Vanilla JS) | Interface unique : plan 2D interactif, magnétoscope temporel multi-pistes, client strict de l'API |
| API REST | Spring Boot 3, Spring MVC, OpenAPI / Swagger | Endpoints sous `/api/v1`, DTOs validés (`@Valid`), documentation OpenAPI et RFC 9457 |
| Back Java | Java 21, architecture hexagonale, JGraphT | Domaine métier pur : graphes d'événements, algèbre d'intervalles d'Allen, cinématique, LCS |
| Base de données | PostgreSQL 17, Spring Data JPA, Flyway | Persistance relationnelle et schéma versionné ; les versions de migration doivent rester uniques |
| Tests & Qualité | JUnit 5, Mockito, AssertJ, Testcontainers, ArchUnit | Tests unitaires (oracles d'intervalles), tests d’intégration BD/API et respect des frontières |
| Déploiement | Docker Compose, GitHub Actions | Environnement reproductible, intégration continue à chaque push, livraison versionnée |
:::

**Architecture hexagonale et packages.** Le dépôt s’organise sous `src/main/java/fr/miage/plottwist/investigation/`. Le package `domain/` isole les modèles, règles, algorithmes (Allen, Dijkstra, LCS) et graphes (JGraphT) en Java pur ; `application/` orchestre les cas d’utilisation et les ports ; `adapter/` regroupe les contrôleurs REST (`adapter/in/web`) et la persistance JPA (`adapter/out/persistence`).

**Socle Frontend commun : « Le Studio Chrono-Rashōmon ».** Pour garantir une identité graphique et une ergonomie unifiées sans dispersion, l'équipe partage un socle front unique dans `/front` :
1. *Design System unifié* : feuille de style commune (`style.css`), thème sombre polar, typographie et composants atomiques réutilisables (curseur temporel, modales, badges).
2. *Gestionnaire d'état & Client API centralisé (`api.js`)* : module singleton orchestrant les requêtes HTTP et maintenant l'état de session (`GameSession`, `seed`, progression temporelle).
3. *Dashboard modulaire en 4 vues dédiées* : *Pistes des suspects* (`suspects-view.js` — F1/F5), *Chronologie et lieux* (`timeline-view.js` — F2/F6), *Inventaire des preuves et interférences* (`clues-view.js` — F3/F7), et *Vérification, confrontation et accusation* (`verdict-view.js` — F4/F8). La reconstitution complète de la vérité reste une évolution future.

# Organisation de l’équipe et démarche de réalisation

Pour allier rigueur collective et autonomie de développement, l'équipe applique un protocole méthodique en **trois temps** à chaque itération :

![Méthodologie en 3 temps : Cadrage collectif amont, Dév autonome vertical et Intégration conjointe](diagrams/cycle-feature.svg)

1. **Temps 1 — Cadrage collectif amont (Ensemble) :** Avant d’écrire la moindre ligne de code, les quatre membres se réunissent en atelier de co-conception. Elles définissent les scénarios d'interaction, formalisent les contrats d’interface REST (DTOs JSON OpenAPI), verrouillent l’entité pivot partagée `GameSession` et s'accordent sur les oracles de test d'intégration. Chacune sait exactement ce que son module attend et fournit.
2. **Temps 2 — Développement autonome vertical (Individuellement) :** Chaque membre développe sa feature sur sa branche Git dédiée (`feature/<nom>-<fId>`), dans les couches nécessaires : règles métier, API, interface et, lorsqu’une persistance propre est nécessaire, migration Flyway. Certaines features réutilisent les données existantes ou une fixture et ne créent pas de table. Des tests unitaires valident les propriétés de chaque composant.
3. **Temps 3 — Intégration collective, revues et recette (Ensemble) :** L'équipe se réunit pour la phase d'alliance. Chaque Pull Request est soumise avec sa traçabilité d'usage de l'IA et relue obligatoirement par un pair. Les branches sont fusionnées sur la branche de release : la suite de tests d'intégration (Testcontainers) s'assure que les modules fonctionnent en synergie, et une recette fonctionnelle complète est jouée à quatre sur le Dashboard unifié avant le tag de livraison.

::: {.steps-table}
| Étape | Responsabilité | Travail attendu | Critère de fin |
|---|---|---|---|
| 1. Cadrage & Spécification | **Collectif (4 membres)** | Scénario, DTOs OpenAPI, oracles et entité pivot `GameSession` | Contrats validés et branche Git créée |
| 2. Back métier & Algorithmes | **Individuel (par membre)** | Modèle métier, algorithmes et invariants ; réutilisation des ports et données disponibles | Tests de domaine ciblés au vert |
| 3. API REST & données | **Individuel (par membre)** | Endpoints `/api/v1` et persistance uniquement si la feature en a besoin | Contrat API et intégration validés |
| 4. Composant Front Web | **Individuel (par membre)** | Vue métier branchée sur le client API partagé, lorsque la feature a un parcours front | Scénario de la feature vérifié |
| 5. Intégration & Recette | **Collectif (4 membres)** | Revue croisée de PR, tests Testcontainers conjoints et recette globale | Recette validée à 4, merge et release taguée |
:::

# Protocole d’usage de l’intelligence artificielle {#protocole-ia}

L’IA est un **outil d’assistance technique encadré, jamais l’autrice de la conception métier ou de la décision**. L'architecture hexagonale et la logique de l'enquête sont conçues exclusivement par les étudiantes, maîtresses de chaque composant en soutenance.

$$\text{Humain (spécification \& invariants)} \longrightarrow \text{IA (assistance code \& tests)} \longrightarrow \text{Oracles de tests + CI/CD}$$

**Règles et traçabilité.** Interdiction formelle de commiter du code non maîtrisé, de transmettre des secrets ou d'intégrer un LLM au moteur logique. Chaque PR consigne obligatoirement l'usage de l'IA (outils, objectifs, propositions retenues ou rejetées) pour contrôler le respect des plafonds d'équipe fixés ci-dessous.

# Annexe — Estimations IA des features F1 à F8 {#annexe-part-ia}

Les pourcentages par feature sont des estimations déclaratives issues des tableaux
F1 à F7 du dossier et du rapport individuel F8. Chaque moyenne par
compétence porte sur les huit estimations (F1 à F8), sans pondération par le
temps passé.

Les moyennes par feature sont : F1 **55 %**, F2 **44,5 %**, F3 **42,1 %**,
F4 **48 %**, F5 **34,5 %** (arrondie à 35 % dans son rapport), F6 **45 %**,
F7 **62 %** et F8 **59 %**. La moyenne globale est **48,8 %**. Les plafonds restent les limites fixées par l’équipe et sont
présentés séparément.

![Diagramme en araignée des dix compétences : moyenne des estimations F1 à F8 et plafonds fixés par l’équipe](diagrams/part-ia.svg)

::: {.ia-table}
| Compétence | Niveau | F1 | F2 | F3 | F4 | F5 | F6 | F7 | F8 | Moyenne (8 features) | Plafond |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Idéation | Haut | 15 % | 15 % | 28 % | 20 % | 10 % | 10 % | 30 % | 45 % | **21,6 %** | **30 %** |
| Conception | Haut | 65 % | 25 % | 40 % | 35 % | 20 % | 25 % | 70 % | 45 % | **40,6 %** | **30 %** |
| Spécification | Haut | 45 % | 30 % | 35 % | 40 % | 20 % | 30 % | 45 % | 70 % | **39,4 %** | **30 %** |
| Algorithmique | Haut | 65 % | 15 % | 5 % | 50 % | 25 % | 20 % | 85 % | 50 % | **39,4 %** | **25 %** |
| Validation | Haut | 80 % | 25 % | 20 % | 50 % | 25 % | 40 % | 60 % | 35 % | **41,9 %** | **25 %** |
| Code | Bas | 95 % | 85 % | 90 % | 75 % | 70 % | 90 % | 95 % | 90 % | **86,3 %** | **90 %** |
| Tests | Bas | 90 % | 65 % | 95 % | 60 % | 65 % | 80 % | 95 % | 85 % | **79,4 %** | **80 %** |
| CI/CD | Bas | 0 % | 55 % | 0 % | 40 % | 0 % | 0 % | 0 % | 20 % | **14,4 %** | **60 %** |
| Rédaction | Bas | 10 % | 55 % | 78 % | 50 % | 75 % | 70 % | 60 % | 80 % | **59,8 %** | **60 %** |
| Débogage | Bas | 85 % | 75 % | 30 % | 60 % | 35 % | 85 % | 80 % | 70 % | **65,0 %** | **60 %** |
:::
