# Frontend PlotTwist

Interface HTML, CSS et JavaScript natifs du **Bureau de l'enquêteur**. La vue
« Lieux & chronologie » charge la topologie F2 depuis `GET /api/v1/places/topology`
et affiche les pièces, les portes, leurs distances et la connexité. Chaque pièce
ouvre une visite illustrée; les accès directs permettent de passer d’une salle à
l’autre. Les illustrations originales sont dans `assets/rooms/`. Si l’API est
indisponible, la topologie fictive reste visitable avec un indicateur clair.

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
