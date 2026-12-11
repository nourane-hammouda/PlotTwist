# Site de présentation PlotTwist

Landing page du projet, distincte de l'interface du jeu située dans `front/`.
Elle présente les features F1 à F8, leur état d’intégration, les diagrammes,
l'équipe, les estimations déclarées de contribution IA par compétence pour F1 à F8, la
source Markdown actuelle du dossier et son ancien PDF d’archive. La v0.1.0 est
taguée ; F5 à F8 sont intégrées sur `develop`, mais la v0.2.0 n’a pas encore de
tag.

Depuis la racine du dépôt, lancez un serveur statique :

```bash
python3 -m http.server 8000
```

Ouvrez ensuite <http://localhost:8000/site/>. Le site et les diagrammes
utilisent des chemins relatifs vers `doc/`, il faut donc servir le dépôt depuis
sa racine. Le PDF archivé n’est pas synchronisé avec le Markdown v1.9.

Les chiffres IA sont des estimations déclarées dans les dossiers individuels.
F7 n’ayant pas d’estimation par compétence, ses cellules affichent « N/D » et
sont exclues des moyennes, calculées sur F1–F6 et F8. Les chiffres ne sont pas
mesurés automatiquement.
