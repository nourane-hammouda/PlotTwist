# F5 — Motifs de mensonges et secrets

**Rapport de feature — PlotTwist**  
**Responsable :** Nourane Hammouda  
**Version cible :** v0.2.0  
**Dépendance principale :** F1 — profils de suspects et récits déclarés  
**État décrit :** implémentation présente dans le dépôt au 7 décembre 2026

> Ce document décrit l’implémentation réelle, et non une conception idéale. Les
> estimations de contribution IA sont indicatives : elles doivent être relues,
> ajustées et assumées par la responsable avant remise.

## 1. Objectif et valeur métier

F5 enrichit les récits de l’enquête avec des complots secondaires de type vol
ou chantage. Ces intrigues aident à comprendre pourquoi un suspect peut mentir
pour protéger un secret, sans que ce mensonge signifie qu’il est coupable du
crime principal.

La feature réutilise les suspects et les récits de F1. Elle construit un graphe
des co-participations, cherche des chemins les plus courts entre certaines
paires de suspects avec un parcours BFS, puis expose et persiste les complots
obtenus.

**Distinction importante :** `LieMotif` décrit le motif d’un complot secondaire.
F5 ne désigne pas le meurtrier, ne valide pas une accusation et ne modifie pas
la vérité terrain de F4.

## 2. Périmètre fonctionnel existant

- Motifs disponibles : `THEFT` (vol) et `BLACKMAIL` (chantage).
- Génération déterministe par seed : les identifiants sont dérivés de la seed,
  du motif et de l’index du complot.
- Chemins ordonnés comprenant initiateur, suspects intermédiaires éventuels et
  cible.
- Recherche et résumé des complots par seed.
- Génération et remplacement persistant des résultats d’une seed.
- Affichage des complots dans l’onglet « Suspects & relations » du dashboard.
- Génération de démonstration au démarrage pour `#AF42`, après le chargement de
  la fixture F1.

F5 n’ajoute ni suspects ni événements F1. Elle ne modifie pas les données
narratives sources.

## 3. Modèle métier et règles vérifiées

### `SecondaryPlot`

Le record métier porte :

| Champ | Rôle |
|---|---|
| `id` | Identifiant UUID du complot |
| `seed` | Graine de l’enquête |
| `motif` | `THEFT` ou `BLACKMAIL` |
| `initiatorId` | Premier suspect du chemin |
| `targetId` | Dernier suspect du chemin |
| `title`, `description` | Présentation narrative |
| `suspectPath` | Chemin ordonné des suspects impliqués |

Le constructeur impose les champs obligatoires, une seed non blanche de 16
caractères maximum, un titre de 160 caractères maximum, une description de
2 000 caractères maximum, au moins deux suspects, aucun identifiant nul ou
répété, et la cohérence entre les extrémités du chemin et l’initiateur/la cible.
La liste est copiée de manière immuable.

### Relation avec F1

`SuspectProfile` et `SubjectiveEvent` restent les modèles F1. Chaque événement
F1 fournit une liste de participants; F5 crée des liens non orientés entre les
participants d’un même événement. Un événement à un seul participant ne crée
aucune arête. Les IDs de participants ne correspondant pas aux profils fournis
sont ignorés par la construction d’adjacence.

### Limite métier à connaître

Les données F1 ne contiennent pas de champ « secret », « vol » ou « chantage ».
L’implémentation choisit donc des paires à partir de l’ordre alphabétique des
noms et leur attribue des titres/descriptions prédéfinis. Elle construit les
arêtes à partir des participants de **tous** les types d’événements F1
(`LOCATION`, `ACTIVITY`, `RELATION`, `ALIBI`), et non uniquement des récits de
type `RELATION`.

En conséquence, BFS fournit un chemin narratif entre les deux extrémités; il ne
prouve pas que le secret ou le motif affiché est attesté par les récits. Cette
limite est conservée explicitement pour ne pas inventer de règle métier ni
altérer le casting de la démo. L’ajout futur de secrets explicitement modélisés
nécessiterait une décision fonctionnelle et un contrat de données.

## 4. Algorithme BFS

### Construction du graphe

`SecondaryPlotGenerator.buildAdjacency` initialise un sommet par profil, puis
connecte chaque paire de participants d’un même événement. Les voisins sont
stockés dans des ensembles : plusieurs récits entre les mêmes suspects ne
créent donc pas de doublons dans le graphe utilisé par BFS. Le graphe est
simple et non orienté.

### Recherche d’un chemin

`shortestPath` utilise :

1. une file FIFO `ArrayDeque` ;
2. un ensemble `visited` marqué dès l’insertion du sommet dans la file ;
3. une map de prédécesseurs pour reconstruire le chemin ;
4. un tri des voisins par UUID avant leur exploration.

La file FIFO garantit un chemin de longueur minimale en nombre d’arêtes dans un
graphe non pondéré. Marquer un sommet comme visité au moment de sa découverte
évite de l’enfiler plusieurs fois et termine correctement même en présence de
cycles. Le tri stabilise le résultat lorsque plusieurs chemins les plus courts
existent.

Une paire absente ou non connectée retourne un chemin vide et ne produit pas de
complot. Une source égale à la cible retourne un chemin d’un sommet, rejeté par
le modèle `SecondaryPlot`, qui exige au moins deux suspects.

### Complexité

Pour un parcours, BFS est en **O(V + E)** en temps et **O(V)** en mémoire
auxiliaire, hors tri des voisinages. Comme les voisins sont triés, le temps
effectif ajoute un coût de l’ordre de
`Σ d(v) log d(v)` pour les sommets explorés. Pour la construction de
l’adjacence, un événement de `k` participants examine `k(k−1)/2` paires;
F1 limite `k` à 4, donc ce coût est borné par événement dans le modèle actuel.

F5 ne délègue pas ce BFS à JGraphT. F1 emploie JGraphT pour son propre graphe de
récits, mais le BFS F5 utilise une structure simple adaptée à la recherche de
chemins; remplacer l’algorithme n’apporterait pas de valeur démontrée.

## 5. Architecture et diagramme de classes

L’organisation respecte le flux hexagonal :

1. `F5Controller` reçoit les requêtes HTTP et délègue au port entrant
   `F5UseCases`.
2. `F5Service` orchestre la lecture des données F1, la génération métier et la
   persistance F5.
3. `SecondaryPlotGenerator` et `SecondaryPlot` appartiennent au domaine et ne
   dépendent pas de Spring ou de JPA.
4. `SecondaryPlotRepository` est le port sortant; `SpringSecondaryPlotRepository`
   le réalise avec Spring Data JPA.
5. `F5Fixture` assemble les composants et demande la génération de démonstration.

![Diagramme de classes F5 : domaine, application, API et persistance](diagrams/f5-classes.svg)

Le graphe de F5 est construit directement par `SecondaryPlotGenerator`; la
classe `SubjectiveEventGraph` de F1 n’est pas appelée par cet algorithme.

## 6. Persistance et schéma relationnel

La migration historique `V7__create_f5_secondary_plots.sql` ajoute deux tables.
La migration n’est pas modifiée par ce rapport.

![Schéma relationnel F5 et références aux profils F1](diagrams/f5-data-model.svg)

| Table | Colonnes et contraintes principales |
|---|---|
| `f5_secondary_plot` | `id` PK, `seed VARCHAR(16)`, `motif`, `initiator_id`, `target_id`, `title`, `description`; les deux suspects sont des FK vers `suspect_profile(id)` |
| `f5_secondary_plot_suspect` | `plot_id`, `position`, `suspect_id`; PK composée `(plot_id, position)`, FK vers le complot et vers `suspect_profile(id)`, suppression en cascade depuis le complot |

L’index `idx_f5_secondary_plot_seed` sert les recherches par seed. La position
est persistée par `@OrderColumn`, ce qui conserve le chemin. Les contraintes
d’unicité des identifiants dans le chemin sont vérifiées par le domaine; le
schéma ne possède pas de contrainte `UNIQUE(plot_id, suspect_id)`.

Les clés étrangères garantissent l’existence des profils, mais le schéma ne
garantit pas à lui seul que chaque profil référencé a la même seed que le
complot. La génération vérifie que tous les profils et événements reçus
appartiennent à la seed demandée; l’adaptateur vérifie également la seed lors
du remplacement des complots.

## 7. API REST

Préfixe : `/api/v1/f5`. Le paramètre `seed` vaut `#AF42` par défaut.

| Méthode | Route | Réponse |
|---|---|---|
| `GET` | `/plots?seed=...` | Liste des complots de la seed |
| `GET` | `/plots/{id}?seed=...` | Un complot; `404` s’il n’existe pas pour cette seed |
| `POST` | `/generate?seed=...` | Génère/remplace les complots; statut `201` |
| `GET` | `/summary?seed=...` | `plotCount`, `theftCount`, `blackmailCount` |

Les UUID de profils présents dans `suspectPath` sont les IDs F1. Les recherches
par identifiant sont scindées par seed, évitant de retourner un complot d’une
autre enquête.

Exemple simplifié de réponse d’un élément de `GET /plots` :

```json
{
  "id": "uuid",
  "seed": "#AF42",
  "motif": "THEFT",
  "initiatorId": "uuid-suspect",
  "targetId": "uuid-suspect",
  "title": "La bijouterie disparue",
  "description": "Un bijou précieux manque et la déclaration protège son véritable détenteur.",
  "suspectPath": ["uuid-suspect", "uuid-suspect"]
}
```

La route `POST /generate` est aussi appelée au démarrage pour la fixture
`#AF42`; le front actuel ne déclenche pas lui-même cette route.

## 8. Interface et parcours

Les complots sont présentés dans `front/suspects-view.js`, au sein de l’onglet
des suspects et relations. Le chemin UUID est converti en noms à partir des
profils F1. Le motif est affiché sous la forme « Vol » ou « Chantage ».

Le chargement F5 est isolé du chargement des profils et récits F1 : une erreur
F5 n’empêche pas d’afficher les informations F1 et offre une possibilité de
réessayer. Il n’existe pas de vue F5 autonome ni de formulaire de création de
secret dans le front actuel.

## 9. Tests et limites de validation

Les tests F5 présents couvrent :

- BFS : chemin le plus court, absence de route, cycles, liens répétés,
  composantes déconnectées, isolés, chemins de même longueur, déterminisme et
  seeds incohérentes ;
- domaine : validation des chemins et des textes ;
- service : régénération basée sur les données F1 courantes et remplacement
  des résultats ;
- contrôleur/persistance : génération, résumé, liste, `404` ProblemDetail,
  suppression des résultats obsolètes et des chemins associés.

Les tests ciblés existants sont `SecondaryPlotGeneratorTest`,
`SecondaryPlotTest`, `F5ServiceTest` et `F5ControllerTest`.

**Validation de livraison à distinguer :** les tests ciblés F5 ont passé lors
de leur dernière exécution documentée. La dernière exécution de
`mvn clean verify` décrite dans le travail de feature n’a pas abouti à une suite
verte : les défaillances rapportées concernaient aussi des tests d’autres
features, ArchUnit et l’exécution de migrations SQL sous H2. Cette suite
partielle ne constitue pas une certification PostgreSQL; aucun test F5
Testcontainers/PostgreSQL dédié n’est présent dans l’implémentation décrite.

## 10. Travail réalisé et points de vigilance

Le travail de F5 se situe au-dessus des briques F1 déjà livrées : définition du
modèle de complot, construction d’adjacence, BFS, orchestration applicative,
stockage par seed, exposition REST, intégration dashboard et tests.

Les améliorations de robustesse visibles dans l’implémentation comprennent la
stabilité du parcours, la validation des seeds et du chemin, la génération à
partir des données F1 courantes, le remplacement transactionnel des résultats
et l’isolation de l’erreur F5 côté interface.

Pour une évolution métier ultérieure, il faudra décider explicitement comment
un récit ou un secret justifie `THEFT` ou `BLACKMAIL`, et si seuls certains
types de récit peuvent former les liens. Jusqu’à cette décision, les textes
pré-écrits ne doivent pas être présentés comme une déduction automatique de
BFS.

## 11. Estimation de la part de l’IA

Le dossier de lancement définit les plafonds suivants. Les pourcentages de
contribution sont des estimations déclaratives, pas des mesures automatiques.

| Compétence | Estimation F5 | Plafond équipe | Commentaire |
|---|---:|---:|---|
| Idéation | 10 % | 30 % | L’objectif F5 et la nécessité de préserver les personnages sont cadrés humainement; l’IA a aidé à formuler des pistes. |
| Conception | 20 % | 30 % | L’architecture existante et le périmètre ont été audités avec assistance, les décisions de conservation restent humaines. |
| Spécification | 20 % | 30 % | Les exigences initiales ont été fournies par la responsable; l’IA a aidé à les structurer et à relever les ambiguïtés. |
| Algorithmique | 25 % | 25 % | Analyse des cas limites BFS et propositions de tests assistées; le parcours existant a été conservé. |
| Validation | 25 % | 25 % | Assistance à la sélection/exécution des tests; la responsabilité d’interprétation et de recette demeure humaine. |
| Code | 70 % | 90 % | Assistance importante à la rédaction/modification ciblée de code existant; relecture requise par la responsable. |
| Tests | 65 % | 80 % | Assistance à l’ajout de cas BFS, modèle, service et API; les résultats doivent être compris et validés. |
| CI/CD | 0 % | 60 % | Aucun travail CI/CD F5 spécifique n’est inclus dans cette estimation. |
| Rédaction | 75 % | 60 % | Ce rapport et les diagrammes sont largement préparés par l’IA; le dépassement est explicite et demande une réécriture/relecture personnelle avant remise. |
| Débogage | 35 % | 60 % | L’IA a contribué à analyser les échecs et incompatibilités; les constats sont liés aux sorties de commandes observées. |

La moyenne arithmétique non pondérée proposée est **35 %** : niveau haut
(idéation, conception, spécification, algorithmique, validation) **21 %**;
niveau bas (code, tests, CI/CD, rédaction, débogage) **49 %**.

Cette estimation est une proposition de traçabilité, non un relevé d’heures ou
de lignes générées. Elle met en évidence un dépassement du plafond de rédaction
de 15 points pour le présent document. Pour une remise conforme au protocole du
dossier de lancement, la responsable doit reprendre le texte avec ses propres
mots, vérifier chaque affirmation et consigner l’usage réel des outils IA dans
la PR ou le suivi demandé par l’équipe. Ne pas transmettre de secret, et ne pas
intégrer un LLM au moteur métier.

## Références du dépôt

- [Dossier de lancement et plafonds IA](dossier-lancement.md)
- [Diagramme de classes F5](diagrams/f5-classes.svg)
- [Schéma relationnel F5](diagrams/f5-data-model.svg)
- [Araignée IA F5](diagrams/part-ia-f5.svg)
- [Générateur BFS](../src/main/java/fr/miage/plottwist/investigation/domain/algo/SecondaryPlotGenerator.java)
- [Modèle `SecondaryPlot`](../src/main/java/fr/miage/plottwist/investigation/domain/model/SecondaryPlot.java)
- [Service F5](../src/main/java/fr/miage/plottwist/investigation/application/service/F5Service.java)
- [Contrôleur REST F5](../src/main/java/fr/miage/plottwist/investigation/adapter/in/web/F5Controller.java)
- [Migration V7](../src/main/resources/db/migration/V7__create_f5_secondary_plots.sql)
