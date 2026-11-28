# Frontend PlotTwist

Prototype navigable du **Bureau de l'enquêteur**, réalisé en HTML, CSS et
JavaScript natifs pour visualiser les quatre premières features avant que le
backend soit disponible. La démo utilise l'affaire fictive « La dernière
représentation » et permet de parcourir le réseau des suspects, la carte et la
chronologie, le carnet d'indices et le formulaire d'accusation.

## Lancer la démo

Ouvrir `index.html` dans un navigateur récent. Comme les fichiers JavaScript
utilisent des modules ES, certains navigateurs exigent un serveur HTTP local.
Depuis la racine du dépôt, par exemple :

```bash
python3 -m http.server 8000
```

Puis ouvrir `http://localhost:8000/front/`.

## Organisation

- `style.css` : design system partagé, responsive et sombre.
- `api.js` : état de session persistant dans le navigateur et client HTTP
  centralisé sous `/api/v1`.
- `data.js` : fixtures de démonstration des vues encore autonomes.
- `suspects-view.js`, `timeline-view.js`, `clues-view.js`,
  `verdict-view.js` : vues métier modulaires.
- `app.js` et `index.html` : navigation, assemblage du dashboard et interactions.

La vue des indices utilise l'API F3 : `GET` et `POST
/api/v1/f3/traces?seed=...`. Le seed est un paramètre de requête (par défaut
`#AF42`) ; le corps JSON de création contient le type, l'horodatage ISO 8601,
la source, le fait lié et éventuellement le lieu. Si l'API n'est pas disponible,
la vue affiche une erreur et permet de réessayer au lieu de remplacer les
réponses par des données fictives. Les autres vues utilisent encore les fixtures
de `data.js`. `api.startSession()` illustre toujours le futur raccordement à
`POST /api/v1/sessions`.
