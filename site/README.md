# Site de présentation PlotTwist

Landing page du dossier de lancement **v0.1.0**, distincte de l'interface du jeu
située dans `front/`. Elle présente les quatre features, l'équipe, les
estimations de contribution IA et le PDF original du dossier.

Depuis la racine du dépôt, lancez un serveur statique :

```bash
python3 -m http.server 8000
```

Ouvrez ensuite <http://localhost:8000/site/>. Le PDF est intégré depuis
`doc/dossier-lancement.pdf`, il faut donc servir le dépôt depuis sa racine.

Les chiffres IA sont des estimations indicatives, réparties par feature et
moyennées sans pondération par le temps passé. Ils sont à valider par l'équipe ;
les plafonds reprennent ceux du dossier source.
