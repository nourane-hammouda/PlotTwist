# Frontend PlotTwist

Interface HTML, CSS et JavaScript natifs du **Bureau de l'enquêteur**. La vue
« Lieux & chronologie » charge la topologie F2 depuis `GET /api/v1/places/topology`
et affiche les pièces, les portes, leurs distances et la connexité. F6 y ajoute
la vérification des déplacements entre déclarations consécutives : choisissez
un suspect et un trajet pour voir le plus court chemin sur le plan, ainsi que le
temps de marche estimé à 1,4 m/s face au temps disponible. Chaque pièce ouvre
une visite illustrée; les accès directs permettent de passer d’une salle à
l’autre. Les illustrations originales sont dans `assets/rooms/`. Si l’API est
indisponible, la topologie fictive reste visitable avec un indicateur clair;
F6 affiche alors un aperçu calculé depuis les déclarations et lieux fictifs,
avec un indicateur qui distingue clairement ces résultats de ceux du backend.
Dans F6, la joueuse doit d’abord répondre si le déplacement est possible ;
le verdict et son explication ne s’affichent qu’après sa réponse.

## Démonstration avec l'API

Prérequis : Java 21, Maven, Docker et Python 3.

1. Démarrer PostgreSQL depuis la racine du dépôt :

  ```bash
  docker run --name plottwist-db -e POSTGRES_DB=plottwist -e POSTGRES_USER=plottwist -e POSTGRES_PASSWORD=plottwist -p 5432:5432 -d postgres:17
  ```

2. Démarrer le backend dans un autre terminal. Flyway crée le schéma et les
  données de démonstration au premier lancement :

  ```bash
  mvn spring-boot:run
  ```

3. Démarrer le front depuis la racine du dépôt :

  ```bash
  python3 -m http.server 8000
  ```

4. Ouvrir cette adresse, puis sélectionner « Chronologie » :
  `http://localhost:8000/front/?api=http%3A%2F%2Flocalhost%3A8080%2Fapi%2Fv1`

Pour lancer les tests Java : `mvn test`. L'API est également documentée dans
Swagger à `http://localhost:8080/swagger-ui.html`.

## Organisation

- `api.js` : état de session, client HTTP et URL d'API configurable via `?api=`.
- `data.js` : données fictives utilisées uniquement comme solution de secours.
- `timeline-view.js` : plan interactif, visites de pièce et passages voisins.
- `assets/rooms/` : illustrations SVG locales de la scène, des coulisses, de la
  loge et de la régie.
- `app.js` : navigation, chargement de la topologie et gestion des interactions.
- `style.css` : design system partagé et styles responsive.
Prototype navigable du **Bureau de l'enquêteur**, réalisé en HTML, CSS et
JavaScript natifs. La démo utilise l'affaire fictive « La dernière
représentation » et permet de parcourir le réseau des suspects, la carte et la
chronologie, le carnet d'indices et le formulaire d'accusation. L'onglet
Vue d'ensemble met en avant les conflits F4 et l'onglet Interrogatoire propose
un tableau d'enquête interactif : relier deux fiches, désigner un mensonge et
recevoir le verdict booléen du backend F4. L'onglet des suspects est connecté
à la feature F1 du backend et affiche les profils ainsi que les récits
subjectifs. L'identité visuelle adopte une ambiance de théâtre noir et un guide
de progression visible pour orienter les nouvelles personnes dans l'enquête.
Sous le tableau F4, la section F8 confronte les trois suspects de la fixture
`#AF42` aux traces disponibles. Les profils et l'état des confrontations restent
en mémoire et le bouton de la section réinitialise leur progression. Le guide
intégré indique comment choisir une trace puis une case sur la ligne d'un suspect;
l'heure et le lieu sont évalués automatiquement par le moteur de confrontation.

## Lancer l'application

Le tableau F4 et l'onglet des suspects utilisent l'API Spring Boot. Depuis la
racine du dépôt, lancer :

```bash
mvn spring-boot:run
```

Puis ouvrir `http://localhost:8080/`. Le backend sert le front et fournit les
endpoints F1 et F4.

## Organisation

- `style.css` : design system partagé, responsive et sombre.
- `f4-board.css` : styles isolés du tableau F4, avec des classes préfixées
  `f4-`.
- `f8-confrontation.css` : styles isolés de la confrontation F8, préfixés
  `f8-`.
- `api.js` : état de session persistant dans le navigateur et client HTTP
  centralisé sous `/api/v1` pour les routes F1 et F4.
  centralisé sous `/api/v1`.
- `data.js` : fixtures de démonstration des vues encore autonomes.
- `data.js` : fixture locale utilisée par les vues encore en mode prototype.
- `suspects-view.js`, `timeline-view.js`, `clues-view.js`,
  `verdict-view.js` : vues métier modulaires.
- `app.js` et `index.html` : navigation, assemblage du dashboard et interactions.

F4 utilise la fixture fixe `#AF42`. Le tableau lit les déclarations avec
`GET /api/v1/f4/declarations` et valide les accusations avec
`POST /api/v1/f4/accusations`. `GET /api/v1/f4/conflicts` reste disponible côté
backend, mais le front ne le charge pas afin de ne pas révéler les réponses.
F8 utilise `GET /api/v1/f8/suspects`, `GET /api/v1/f8/traces`,
`POST /api/v1/f8/confrontations` et `POST /api/v1/f8/reset`; ses fixtures et
ses états sont en mémoire et ne nécessitent aucune migration.
Dans l'étape Verdict, chaque suspect a plusieurs questions. Les réponses posées
restent dans l'historique; pour Éloïse, Gabriel et Thomas, le bouton associé
présente directement la trace correspondante à F8. Les pistes de Mina et
Léonard renvoient aux indices ou déclarations F4 existants, sans inventer
d'aveu F8 pour eux.

La vue des indices utilise l'API F3 : `GET` et `POST
/api/v1/f3/traces?seed=...`. Le seed est un paramètre de requête (par défaut
`#AF42`) ; le corps JSON de création contient le type, l'horodatage ISO 8601,
la source, le fait lié et éventuellement le lieu. Si l'API n'est pas disponible,
la vue affiche une erreur et permet de réessayer au lieu de remplacer les
réponses par des données fictives. Les autres vues utilisent encore les fixtures
de `data.js`. `api.startSession()` illustre toujours le futur raccordement à
`POST /api/v1/sessions`.
L'onglet des suspects consomme `GET /api/v1/f1/profiles`,
`GET /api/v1/f1/events` et `GET /api/v1/f1/graph` avec le seed de session
(initialisé à `#AF42`). Il affiche également les complots secondaires F5
récupérés via `GET /api/v1/f5/plots?seed=...`; une erreur F5 est présentée
séparément sans masquer les profils et récits F1.
