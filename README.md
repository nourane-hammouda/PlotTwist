# PlotTwist

[![Site F1–F8](https://img.shields.io/badge/site-F1--F8-2f81f7?style=flat-square)](https://nourane-hammouda.github.io/PlotTwist/site/)
[![Livraison v0.1.0](https://img.shields.io/badge/livraison-v0.1.0-2da44e?style=flat-square)](https://github.com/nourane-hammouda/PlotTwist/tree/v0.1.0)
[![Tag v0.1.0](https://img.shields.io/badge/tag-v0.1.0-8250df?style=flat-square)](https://github.com/nourane-hammouda/PlotTwist/tree/v0.1.0)
[![Licence à définir](https://img.shields.io/badge/licence-%C3%A0_d%C3%A9finir-lightgrey?style=flat-square)](#licence)

Application d’enquête policière interactive, avec une génération procédurale
complète comme objectif du projet.

Projet de **Master 1 MIAGE Apprentissage**. La livraison **v0.1.0** est identifiée par le tag Git [`v0.1.0`](https://github.com/nourane-hammouda/PlotTwist/tree/v0.1.0), posé sur `main`.

Les fonctionnalités F5 à F8 sont intégrées sur la branche `develop` ; elles ne
sont pas encore publiées sous un tag v0.2.0. Les badges ci-dessus désignent donc
la dernière release taguée, pas l’état de `develop`.

## Dossier de lancement

- [Dossier de lancement — source Markdown](doc/dossier-lancement.md)
- [Dossier de lancement — PDF v1.9](doc/dossier-lancement.pdf)
- [Site de présentation — rendu en ligne](https://nourane-hammouda.github.io/PlotTwist/site/)

Le PDF est généré depuis la source Markdown (version 1.9). Pour le recompiler
après une modification du dossier :

```bash
make -C doc dossier
```

Cette commande nécessite **Pandoc** et **WeasyPrint**.

## Le projet

PlotTwist vise à générer une enquête à partir de personnages, de lieux, de
relations, d’événements et d’indices. Le joueur explore, confronte les récits,
puis formule une accusation. L’état actuel s’appuie encore sur la graine
déterministe `#AF42` et plusieurs fixtures ; il ne constitue pas encore un
générateur complet d’enquêtes.

L’objectif est de produire des enquêtes **cohérentes et résolubles**, et non de simplement afficher des histoires préécrites. Le moteur doit notamment respecter les contraintes de chronologie et de déplacement, éviter les contradictions entre témoignages et indices, et laisser plusieurs pistes plausibles au début de la partie.

### Fonctionnalités livrées en v0.1.0

| Feature | Fonctionnalité |
|---|---|
| **F1 — Récits** | Profils des suspects et récits déclarés; les participants d’un même récit sont reliés dans un multigraphe. |
| **F2 — Lieux** | Plan des lieux modélisé en graphe : pièces, passages, distances directes et connexité. |
| **F3 — Traces** | Traces matérielles horodatées, avec source, fait associé et lieu facultatif. |
| **F4 — Verdict** | Détection d’incohérences entre déclarations et validation de l’accusation par rapport à la vérité terrain. |

La graine de démonstration `#AF42` permet de retrouver les données de l’enquête.

### Fonctionnalités intégrées sur `develop` — v0.2.0 non taguée

| Feature | Fonctionnalité |
|---|---|
| **F5 — Motifs et complots secondaires** | Graphe de co-participation F1 et chemins courts BFS pour des intrigues prédéfinies de vol ou de chantage ; les chemins ne prouvent pas le secret. |
| **F6 — Trajectoires** | Dijkstra sur le plan F2 et comparaison du temps de marche aux déclarations F4. |
| **F7 — Interférences** | Relations d’Allen entre les événements F1 admissibles (alibis/location solitaires) et les traces F3 ; une durée absente vaut 15 minutes. |
| **F8 — Confrontation** | Présentation d’une trace à un suspect, évolution d’un automate et révélation possible d’un complot secondaire F5 ; état conservé en mémoire. |

F7, F8 et F6 ne créent pas de tables propres. F7 consomme les événements F1 et
les traces F3. F8 garde ses profils, versions de repli et traces en fixture,
mais lit les secrets dans les complots F5; Mina n’est pas confrontable dans ce
périmètre et le verdict du meurtre reste séparé.
Les migrations Flyway ont des versions uniques : V7 crée les tables F5, V8
ajoute les champs facultatifs F1, et V9 ajoute les déclarations de démonstration
F6. Flyway peut ainsi les appliquer dans l’ordre sur une base neuve.

## Équipe et comptes développeurs

Chaque membre contribue avec son propre compte développeur afin que les commits et les revues soient attribuables.

| Membre | Compte GitHub |
|---|---|
| Nourane Hammouda | [@nourane-hammouda](https://github.com/nourane-hammouda) |
| Chaïma Mabrouki | [@Chaimambk](https://github.com/Chaimambk) |
| Ornela Mothu | [@ornelamt](https://github.com/ornelamt) |
| Zaineb BenMahmoud | [@zainebbmn](https://github.com/zainebbmn) |

## Architecture

L’architecture suit le flux **front → API REST → back Java → base de données**. Le front communique avec le back uniquement au moyen de l’API REST.

```text
Front web — HTML, CSS et JavaScript
    │ HTTP / JSON
API REST — Spring Boot 3 / Spring MVC / OpenAPI
    │ cas d’utilisation
Back métier — Java 21, architecture hexagonale
    │ adaptateur de persistance
Base de données — PostgreSQL / Flyway
```

| Couche / besoin | Choix |
|---|---|
| Front | HTML, CSS et JavaScript natifs |
| API REST | Spring Boot 3, Spring MVC, OpenAPI / Swagger ; endpoints sous `/api/v1` |
| Back | Java 21, architecture hexagonale ; JGraphT pour les graphes de relations et de lieux |
| Persistance | PostgreSQL, Spring Data JPA, Flyway ; migrations versionnées |
| Tests et qualité | JUnit 5, Mockito, AssertJ, ArchUnit, Spring Boot Test et JaCoCo |
| Livraison | GitHub Actions et GitHub Pages pour le site de présentation ; Docker Compose est prévu pour une version ultérieure |

`GameSession` est le pivot du parcours joueur, sans remplacer les entités métier distinctes comme `Investigation`, les événements, les suspects et les indices.

Les features F1 à F8 disposent de règles métier et d’endpoints ; certaines
réutilisent des fixtures et certaines n’ont pas de persistance propre. Les
endpoints principaux sont :

- F1 : `/api/v1/f1/profiles`, `/api/v1/f1/events`, `/api/v1/f1/graph`
- F2 : `/api/v1/places` et `/api/v1/places/topology`
- F3 : `GET` et `POST /api/v1/f3/traces`
- F4 : `/api/v1/f4/declarations`, `/api/v1/f4/conflicts` et `/api/v1/f4/accusations`
- F5 : `/api/v1/f5/plots`, `/api/v1/f5/generate` et `/api/v1/f5/summary`
- F6 : `GET /api/v1/f6/trajectories`
- F7 : `GET /api/v1/f7/interferences`
- F8 : `/api/v1/f8/suspects`, `/api/v1/f8/traces`, `/api/v1/f8/confrontations` et `/api/v1/f8/reset`

Le projet utilise Maven, Java 21, Spring Boot, PostgreSQL, Flyway et JGraphT.

## Structure du dépôt

La structure distingue le backend, l’interface du jeu, le site de présentation et la documentation.

```text
.
├── .github/
│   └── workflows/                  workflow de publication GitHub Pages
├── doc/                            dossier de lancement et diagrammes
├── front/                          interface du jeu
├── site/                           site de présentation du projet
└── src/
    ├── main/
    │   ├── java/fr/miage/plottwist/ packages du backend
    │   └── resources/db/migration/  migrations Flyway
    └── test/
        ├── java/fr/miage/plottwist/ tests Java
        └── resources/               fixtures et ressources de test
```

```text
fr.miage.plottwist/
├── api/                          points d’entrée techniques
├── config/                       configuration transverse
└── investigation/
    ├── domain/                   modèles et règles métier
    │   ├── model/
    │   ├── algo/
    │   └── exception/
    ├── application/              cas d’utilisation et ports
    │   ├── port/in/
    │   ├── port/out/
    │   └── service/
    ├── adapter/
    │   ├── in/web/               API REST
    │   └── out/persistence/      persistance
    └── config/                   assemblage du module
```

## Scénario principal

Le scénario ci-dessous est la cible fonctionnelle. À ce jour, les parcours F1 à
F8 s’appuient sur les fixtures et règles décrites dans le dossier ; la
génération d’enquête et la reconstitution globale restent à compléter.

1. Le joueur démarre une nouvelle enquête.
2. Le moteur génère une enquête et vérifie sa cohérence.
3. Le joueur explore les lieux, collecte des indices et interroge les suspects.
4. Le joueur formule une accusation ; l’application compare sa proposition à la solution et explique le résultat.

## Versions envisagées

| Version cible | Objectif |
|---|---|
| **v0.0** | Socle technique commun, préalable aux features et hors quota des 12 |
| **v0.1.0 — livrée** | F1 Récits, F2 Lieux, F3 Traces et F4 Verdict |
| **v0.2.0 — intégrée sur `develop`, non taguée** | F5 complots secondaires, F6 trajectoires, F7 interférences et F8 confrontation |
| **v1.0.0 — objectif ultérieur** | Plot Twist temporel, vérification de résolubilité, reconstitution de la vérité et score |

Chaque version planifie quatre features attribuées nominativement et intégrées
au socle partagé. Selon le périmètre, une feature peut réutiliser les données
d’une autre, une fixture ou une persistance existante ; elle ne crée pas
nécessairement ses propres tables. Les objectifs détaillés, les dépendances et
les limites figurent dans le [dossier de lancement](doc/dossier-lancement.md).

## Démarrage et tests

Prérequis : **Java 21**, **Maven** et **Docker**.

Démarrer PostgreSQL depuis la racine du dépôt (à exécuter une seule fois) :

```bash
docker run --name plottwist-db \
  -e POSTGRES_DB=plottwist \
  -e POSTGRES_USER=plottwist \
  -e POSTGRES_PASSWORD=plottwist \
  -p 5432:5432 \
  -d postgres:17
```

Démarrer le backend et l’interface :

```bash
mvn spring-boot:run
```

Ouvrir <http://localhost:8080/>. Flyway crée les tables et insère les données de démonstration au premier démarrage.

L’API F4 utilise la fixture `#AF42` : `GET /api/v1/f4/declarations` retourne les témoignages, `GET /api/v1/f4/conflicts` détecte les incohérences et `POST /api/v1/f4/accusations` compare deux déclarations et le menteur désigné à la vérité terrain. Le verdict retourné est booléen (`correct`).

Pour exécuter les tests :

```bash
mvn test
```

L’API est documentée dans Swagger à <http://localhost:8080/swagger-ui.html>. Le fonctionnement détaillé du front du jeu est décrit dans [front/README.md](front/README.md).

Pour servir le site de présentation depuis la racine du dépôt :

```bash
python3 -m http.server 8000
```

Ouvrir ensuite <http://localhost:8000/site/>.

## Usage de l’intelligence artificielle

L’IA peut assister certaines tâches dans le respect de plafonds par compétence ; les décisions métier restent humaines et chaque usage est tracé et vérifié. Aucun secret ni donnée personnelle ne doit être transmis à un assistant. La politique, les objectifs et le suivi de la part de l’IA sont décrits dans le [dossier de lancement](doc/dossier-lancement.md).

## Licence

La licence du projet reste à définir.
