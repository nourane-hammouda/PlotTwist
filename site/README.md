# Site de présentation PlotTwist

Landing page du projet, distincte de l'interface du jeu située dans `front/`.
Elle présente les features F1 à F8, leur état d’intégration, les diagrammes,
l'équipe, les estimations déclarées de contribution IA par compétence pour F1 à F8, la
dossier de lancement v1.9, téléchargeable en Markdown et en PDF. La v0.1.0 (F1 à F4)
et la v0.2.0 (F5 à F8) sont taguées.

Depuis la racine du dépôt, lancez un serveur statique :

```bash
python3 -m http.server 8000
```

Ouvrez ensuite <http://localhost:8000/site/>. Le site et les diagrammes
utilisent des chemins relatifs vers `doc/`, il faut donc servir le dépôt depuis
sa racine. Le PDF est généré depuis le Markdown v1.9 (`make -C doc dossier`).

Les chiffres IA sont des estimations déclarées dans les dossiers individuels.
Les moyennes sont calculées sur les huit features F1 à F8. Les chiffres ne sont pas
mesurés automatiquement.
