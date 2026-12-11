# F8 — Mécanique de confrontation

**Rapport de feature — PlotTwist**  
**Responsable :** Zaineb BenMahmoud  
**Version cible :** v0.2.0  
**Dépendances principales :** F3 — traces matérielles horodatées ; F4 — déclarations et vérité terrain  
**État décrit :** implémentation présente sur la branche `feature/F8-Mecanique-confrontation` au 11 décembre 2026

> Ce document décrit l’implémentation réelle, et non une conception idéale. Les
> estimations de contribution IA sont déclaratives : elles doivent être relues
> et assumées par la responsable avant remise. La spécification de départ est
> dans [`features/F8-confrontation.md`](features/F8-confrontation.md); en cas
> d’écart, ce rapport décrit le code.

## 1. Objectif et valeur métier

F8 permet au joueur de confronter un suspect avec une trace matérielle. La
trace est comparée automatiquement aux déclarations du suspect; selon le
résultat, le suspect perd ou regagne du sang-froid, change de version de son
récit, avoue partiellement, avoue complètement, ou ferme la piste.

Le moteur ne connaît ni l’intrigue ni les motivations narratives : il travaille
avec des profils, des versions de repli et des secrets fournis en données. La
version principale d’un suspect est formée de ses déclarations F4; ses versions
de repli sont des données de fixture. Les traces proviennent d’une fixture
propre à F8 et réutilisent le modèle `Trace` de F3 sans le modifier.

**Distinction importante :** F8 révèle des secrets *secondaires* (un vol caché,
par exemple). Elle ne désigne pas le meurtrier et ne modifie pas la vérité
terrain de F4 : l’accusation du meurtre de Victor Delatour reste une étape
séparée.

## 2. Périmètre fonctionnel existant

- Trois suspects confrontables pour la graine `#AF42` : Éloïse Varenne
  (`s1`), Gabriel Moreau (`s2`) et Thomas Rivière (`s5`).
- Quinze traces de fixture, chacune attribuée à un suspect : six pour Éloïse,
  quatre pour Gabriel, cinq pour Thomas.
- Classement de chaque preuve : compatible, contradictoire, hors sujet,
  doublon ou confrontation terminée.
- Sang-froid en `BigDecimal`, avec multiplicateurs par type de trace
  (`ACCESS_BADGE`, `BROKEN_GLASS`, `PHYSICAL_TRACE`) et demi-points
  lorsque deux preuves consécutives ont le même type.
- Versions de repli ordonnées, sélection du premier repli compatible avec
  toutes les preuves posées, état « versions épuisées ».
- Automate à cinq états : `ASSURE`, `SUR_LA_DEFENSIVE`, `AVEU_PARTIEL`,
  `AVEU_COMPLET`, `FERME`.
- Révélation progressive du secret (titre, puis description) et désignation du
  participant suivant (« maillon »).
- Journal des coups par suspect et réinitialisation de la confrontation.
- Conversion des horaires F4 (`LocalTime`) en instants datés au 24 novembre
  2026, fuseau `Europe/Paris`.
- Interface dans l’onglet de vérification : étape « Confronter » du parcours
  d’enquête.

F8 n’ajoute aucune table, ne modifie pas la fixture F3 ni son code, et ne
décide pas du verdict du meurtre.

## 3. Modèle métier et règles vérifiées

### Objets du domaine

| Type | Rôle |
|---|---|
| `Confrontation` | État d’un suspect : profil, version principale, secret, état, version active/dernière version, sang-froid, preuves posées, compteur de hors-sujet, score joueur, date et fuseau de référence |
| `ConfrontationProfile` | Données d’un suspect : replis, sang-froid initial, seuil d’aveu partiel, multiplicateurs, effet du hors-sujet, seuil de fermeture, `innocentOfMurder` |
| `ConfrontationVersion` | Liste ordonnée de déclarations F4 (`Declaration`) d’un même suspect |
| `ConfrontationSecret` | Type (`VOL`, `CHANTAGE`, `MEURTRE`), titre, description, participants ordonnés, `innocenteDuMeurtre`, `provisional` |
| `ConfrontationTrace` | `Trace` F3 attribuée à un suspect |
| `ConfrontationEvidence` | Preuve déjà posée et son classement |
| `ConfrontationResult` | Nouvelle confrontation, classement, événements, variation de sang-froid et de score, révélations nouvelles |

Les constructeurs imposent des invariants : un secret a un titre, une
description et des participants non vides et uniques; le suspect du profil
participe au secret; profil et secret s’accordent sur l’innocence du meurtre;
les versions appartiennent au suspect; une trace n’est posée qu’une fois;
sang-froid et compteur ne sont pas négatifs; chaque type de trace a un
multiplicateur positif; le seuil partiel ne dépasse pas le sang-froid initial.

### Règle de contradiction

`ConfrontationTimeConverter` convertit chaque créneau F4 en instants avec la
date de référence et `Europe/Paris`. Si la fin est antérieure ou égale au début,
elle est placée le lendemain. L’intervalle est `[début, fin[`. Une trace
contredit une déclaration si son instant tombe dans ce créneau, si son lieu est
renseigné et si ce lieu diffère du lieu déclaré.

Un classement se fait ainsi (`ConfrontationEngine.assess`) :

1. trace attribuée à un autre suspect : **hors sujet** ;
2. trace sans lieu : **hors sujet** ;
3. aucun créneau couvrant l’instant dans la version active (ou, si elle n’existe
   plus, dans toutes les versions) : **hors sujet** ;
4. au moins un lieu déclaré différent : **contradiction** ; sinon **compatible**.

### Profils de la fixture

| Profil | Replis | Sang-froid | Seuil partiel | Multiplicateurs (badge / vitre / trace) | Hors sujet | Fermeture |
|---|---:|---:|---:|---|---|---:|
| Éloïse Varenne | 2 | 12 | 4 | 2 / 3 / 2 | −1 (stress) | 3 |
| Gabriel Moreau | 1 | 8 | 3 | 2 / 2 / 1 | +1 (assurance) | 4 |
| Thomas Rivière | 1 | 6 | 2 | 1 / 1 / 1 | +1 (assurance) | 2 |

Ces valeurs sont des exemples déterministes de test, pas un équilibrage
définitif du jeu.

### Innocence du meurtre : comportement exact du code

L’innocence n’est bloquante que pour un secret de type `MEURTRE`
(`innocentOfMurder = secret.type() == MEURTRE && secret.innocenteDuMeurtre()`).
Dans ce cas, une contradiction provoque l’événement `INDIGNATION`, retire un
point au joueur et empêche tout aveu. Pour un secret `VOL` ou `CHANTAGE`, un
suspect innocent du meurtre peut avouer normalement : c’est le cas des trois
profils de la fixture, dont les secrets sont tous de type `VOL`. La spécification
a été corrigée pour dire la même chose.

### Limites métier à connaître

- Les secrets sont **provisoires** (`provisional = true`) : leur narration doit
  encore être validée avec Nourane.
- La fixture n’est que **partiellement alignée sur F5** : le duo Gabriel →
  Éloïse est le même, mais le titre diffère (« Le vol caché » côté F8, « La
  bijouterie disparue » côté F5). Le secret de Thomas (« Les partitions
  disparues ») ne correspond pas encore au complot F5 « Le vol du badge »
  (Léonard → Thomas). L’alignement complet se fera à l’intégration.
- Le modèle F4 impose `début < fin`; le passage à minuit est géré par le
  convertisseur F8 mais n’est exercé que par les tests, pas par la fixture F4.
- Aucun profil pour Mina Sorel (coupable) : son aveu du meurtre est reporté.

## 4. Algorithme et automate

### Traitement d’une preuve

`ConfrontationEngine.applyEvidence` est une fonction pure : elle retourne une
nouvelle `Confrontation` sans modifier l’ancienne.

1. Si l’état est terminal (`AVEU_COMPLET` ou `FERME`), retour sans changement
   (`TERMINAL`). Si la trace a déjà été posée, retour sans changement
   (`DUPLICATE`).
2. Classement de la preuve (§3).
3. Variation de sang-froid : +1 si compatible; −multiplicateur du type si
   contradiction; effet du profil si hors sujet. Si le type est identique à
   celui de la dernière preuve posée, la variation est divisée par deux. Le
   résultat est borné entre 0 et le sang-froid initial.
4. Sur contradiction : passage de `ASSURE` à `SUR_LA_DEFENSIVE` et recherche du
   premier repli compatible avec toutes les preuves non hors sujet. Si aucun
   repli ne convient, les versions sont épuisées (`VERSION_EXHAUSTED`) et la
   preuve est forte.
5. Un hors-sujet en `ASSURE` avec un effet négatif fait aussi passer à
   `SUR_LA_DEFENSIVE`.
6. Application des règles de priorité (voir tableau).

### États et transitions

![Automate F8 à cinq états](diagrams/f8-automate.svg)

| Priorité | Condition | Résultat |
|---:|---|---|
| 1 | Hors sujet et compteur de hors-sujet ≥ seuil de fermeture | `FERME` (`CLOSED`), prioritaire sur tout le reste |
| 2 | Secret non bloqué par l’innocence, contradiction, état précédent `AVEU_PARTIEL`, preuve forte | `AVEU_COMPLET` : description complète révélée |
| 3 | Secret non bloqué, contradiction, état `SUR_LA_DEFENSIVE`, sang-froid ≤ seuil partiel | `AVEU_PARTIEL` : titre révélé, maillon suivant désigné |
| 4 | Contradiction, plus de version active, `SUR_LA_DEFENSIVE`, sang-froid > seuil partiel | Reste dans l’état, événement `NO_MORE_TO_SAY` |

Deux conséquences du code, à connaître : une première contradiction peut mener
directement à `AVEU_PARTIEL` si le sang-froid passe sous le seuil dès ce coup
(l’état est mis à jour avant le test), et l’aveu complet exige que la
confrontation soit *déjà* en `AVEU_PARTIEL` avant la preuve.

Une preuve est **forte** quand elle élimine la dernière version compatible, ou,
si les versions sont déjà épuisées, quand elle tombe dans au moins un créneau
et contredit toutes les déclarations de toutes les versions à cet instant.

### Déroulement vérifié sur Éloïse

Les six traces de la fixture, jouées dans l’ordre, produisent : badge sur scène
à 21:12 (12 → 10, repli 1), badge à 21:16 compatible (10,5), trace en loge 3 à
21:24 (8,5, repli 2), badge à 21:26 (6,5, versions épuisées), éclat de verre à
21:27 (3,5, `AVEU_PARTIEL`), trace physique à 21:28 (1,5, `AVEU_COMPLET`).

### Complexité et déterminisme

Soit `V` le nombre de versions, `P` le nombre de preuves posées et `D` le nombre
maximal de déclarations par version. Le filtrage des replis coûte **O(V × P × D)**
au pire par preuve; les mises à jour d’état coûtent **O(P)**. Le sang-froid
utilise `BigDecimal` : les demi-points sont exacts, sans arrondi dépendant de
l’environnement. Il n’y a aucun aléa : le même ordre de preuves donne les mêmes
réactions, états et scores.

## 5. Architecture et diagramme de classes

L’organisation respecte le flux hexagonal :

1. `F8Controller` reçoit les requêtes HTTP et délègue au port entrant
   `F8UseCases`; `F8ExceptionHandler` convertit les erreurs en `ProblemDetail`.
2. `F8Service` implémente `F8UseCases`. Il lit les déclarations via le port
   `F4DeclarationRepository` (F4), les profils et traces via `F8FixtureSource`,
   les secrets via `SecretSource`, puis appelle le moteur.
3. `ConfrontationEngine`, `ConfrontationTimeConverter` et les modèles
   `Confrontation*` sont dans le domaine, sans dépendance à Spring.
4. `InMemoryF8FixtureAdapter` réalise `F8FixtureSource` et `SecretSource`.
5. `F8Configuration` assemble `F8Service` avec la graine `#AF42`, la date du
   24 novembre 2026 et le fuseau `Europe/Paris`.

![Diagramme de classes F8 : domaine, ports, service, adaptateurs, contrôleur](diagrams/f8-classes.svg)

`F8Service` n’est pas annoté `@Service` : il est créé par `F8Configuration`, ce
qui le laisse hors des violations ArchUnit relevées sur les services F1, F3 et F4
(voir §9). Le port `SecretSource` permettra plus tard de brancher les secrets
générés par F5 sans modifier le moteur.

## 6. Persistance : aucune

F8 **n’a pas de persistance**. Il n’y a ni entité JPA, ni dépôt Spring Data, ni
migration Flyway. Les profils, les quinze traces et les trois secrets sont des
constantes de `InMemoryF8FixtureAdapter`. L’état des confrontations (sang-froid,
version active, preuves posées, journal) est conservé en mémoire dans
`F8Service`, protégé par `synchronized`, et perdu au redémarrage. `POST /reset`
reconstruit toutes les confrontations à partir des déclarations F4 et de la
fixture.

Les identifiants de traces sont déterministes (`UUID.nameUUIDFromBytes` sur un
nom de fixture) pour que les tests et le front désignent toujours les mêmes
preuves. Les déclarations F4 restent, elles, lues dans la base F4 existante;
F8 ne les modifie pas.

Le schéma relationnel est donc remplacé par le diagramme de l’automate :

![Automate F8 à cinq états](diagrams/f8-automate.svg)

Conséquences à connaître : l’état n’est pas partagé entre plusieurs instances du
serveur, et il est global à l’application (un seul joueur à la fois). Une
persistance par joueur et par graine serait une évolution séparée.

## 7. API REST

Préfixe : `/api/v1/f8`. La graine est fixée à `#AF42` par la configuration.

| Méthode | Route | Réponse |
|---|---|---|
| `GET` | `/suspects` | Trois suspects avec état, sang-froid, version active et dernière, preuves utilisées, secret révélé, journal |
| `GET` | `/traces` | Quinze traces avec suspect visé, type, instant, source, fait lié et lieu |
| `POST` | `/confrontations` | Applique une preuve à un suspect |
| `POST` | `/reset` | Réinitialise tous les suspects; retourne `{"reset": true, "suspectCount": 3}` |

Corps de `POST /confrontations` : `{"suspectId": "s1", "traceId": "<uuid>"}`.
Les deux champs sont obligatoires. Un suspect ou une trace inconnus retournent
`404`; un corps invalide retourne `400` (`ProblemDetail`).

Exemple simplifié de réponse :

```json
{
  "suspectId": "s1",
  "state": "SUR_LA_DEFENSIVE",
  "composure": 10,
  "reply": "Vous avez raison, je n'étais pas à cet endroit. Voici ce qui s'est passé.",
  "activeVersionId": "eloise-repli-1",
  "lastVersionId": "principal",
  "versionsExhausted": false,
  "assessment": "CONTRADICTION",
  "events": ["VERSION_CHANGED"],
  "revealedSecret": null,
  "nextParticipantId": null,
  "playerScoreChange": 0
}
```

Les répliques sont choisies par `F8Service` selon les événements, avec un ordre
de priorité fixe (doublon, terminé, fermé, aveu complet, aveu partiel,
indignation, plus rien à dire, changement de version, puis classement simple).

## 8. Interface et parcours

L’interface est dans `front/verdict-view.js`, `front/f8-confrontation.css` et
`front/api.js`. Le parcours en quatre étapes affiché dans le front est
**Observer → Comparer → Confronter → Accuser** : F8 correspond à l’étape 3, avant
l’accusation du meurtre.

Chaque suspect est présenté avec un avatar à initiales, son état, une rangée de points de
sang-froid (points pleins, demi ou vides), sa version active (déclarations contredites signalées), la liste des
preuves utilisables, le journal des coups et le secret révélé. Les erreurs de
chargement ou de confrontation sont affichées avec un bouton pour réessayer, et
« Recommencer » appelle `POST /reset`. Les messages d’état utilisent
`role="status"` et `role="alert"`; une validation avec lecteur d’écran reste à
faire.

## 9. Tests et limites de validation

`mvn test` a été exécuté le 11 décembre 2026 avec JDK 21 et Maven 3.9.15 sur la
branche de feature. Résultat global : **85 tests, 5 échecs, 10 erreurs**.

**Tests F8 : 32 tests, tous verts.**

| Classe | Tests | Cas couverts |
|---|---:|---|
| `ConfrontationEngineTest` | 23 | Classement des preuves, bornes de créneau, sang-froid et demi-points, replis, versions épuisées, preuve forte, aveux partiel et complet, fermeture, innocence, doublons, état terminal, déterminisme |
| `ConfrontationTimeConverterTest` | 2 | Conversion F4 → instants, passage de minuit |
| `F8ControllerIntegrationTest` | 7 | Trois suspects et état initial, quinze traces, progression et détails d’aveu, preuve d’un suspect sans effet sur un autre, parcours de Gabriel, parcours de Thomas et plancher du sang-froid à 0, réinitialisation et `404` |

Le nombre de tests de `F8ControllerIntegrationTest` avait d’abord été lu comme 8.
Il y en a bien **7** : la huitième occurrence du motif `@Test` est
`@TestConfiguration`, la configuration interne du test. Aucun test n’est
désactivé ni ignoré.

**Échecs hors périmètre F8** (constatés sur cette branche, hors périmètre F8;
je n’ai pas relancé la suite sur `develop`) : 15 tests sur les 53 non F8.

| Classe | Résultat |
|---|---|
| `F3ApiIntegrationTest` | 3 erreurs |
| `F4ControllerIntegrationTest` | 4 échecs |
| `PlaceControllerTest` | 6 erreurs |
| `PlaceFlywayIntegrationTest` | 1 erreur |
| `ArchitectureHexagonaleTest` | 1 échec : règle « l’application ne dépend pas de Spring », violée par `F1Service`, `F3Service` et `F4Service` (`@Service`) |

Les erreurs de contexte Spring des tests d’intégration proviennent de la
migration `V6__align_f1_fixture_suspects` qui échoue sous H2. Aucune classe F8
n’apparaît dans ces échecs.

Limites : pas de mesure de couverture F8 dans cette exécution; pas de test de
parcours front automatisé (le front a été vérifié à la main dans le navigateur);
`F8ControllerIntegrationTest` utilise sa propre configuration de test.

## 10. Travail réalisé et points de vigilance

Le travail comprend la spécification, le modèle de domaine, le moteur et le
convertisseur de temps, le service, l’API, la fixture en mémoire, l’interface et
les tests.

**Modification des fichiers front F4.** La feature a nécessité de modifier des
fichiers du front F4 pour intégrer F8 dans le parcours d’enquête
(Observer → Comparer → Confronter → Accuser) : `front/verdict-view.js`,
`front/app.js`, `front/index.html`, `front/api.js`, `front/data.js`, ainsi que
les feuilles `front/f4-board.css` et `front/f8-confrontation.css`. Ces fichiers
sont partagés : toute fusion doit les relire avec l’équipe F4, car c’est la zone
où les conflits sont probables.

**Fixture provisoire, partiellement alignée sur F5.** Le duo Gabriel → Éloïse
est le même que celui de F5, mais le titre diffère (« Le vol caché » contre
« La bijouterie disparue »). Le secret de Thomas ne correspond pas encore au
complot F5 « Le vol du badge » (Léonard → Thomas). L’alignement complet est à
faire à l’intégration, via `SecretSource`.

**Profil de Mina reporté.** Mina Sorel, coupable du meurtre, n’a pas de profil de
confrontation : son aveu dépend de la narration à valider avec Nourane. Dans le
front, les pistes de Léonard et de Mina renvoient aux preuves et déclarations F4,
sans aveu F8 inventé.

**Bugs trouvés en test dans le navigateur et corrigés** : un sang-froid qui
dépassait le maximum (désormais borné entre 0 et le sang-froid initial) et une
preuve présentée au mauvais suspect (désormais classée hors sujet).

Pour une évolution, il faudra décider de la narration définitive des secrets, de
leur raccordement à F5 et de l’équilibrage des profils.

## 11. Estimation de la part de l’IA

Le dossier de lancement définit les plafonds suivants. Les pourcentages sont des
estimations déclaratives de la responsable, pas des mesures automatiques.

| Compétence | Estimation F8 | Plafond équipe | Commentaire |
|---|---:|---:|---|
| Idéation | 45 % | 30 % | Le concept des versions de repli et des profils vient d’échanges avec Claude. J’ai choisi et demandé les profils par suspect, les confrontations plus longues et les questions. |
| Conception | 45 % | 30 % | L’architecture hexagonale réutilise celle de F4; les choix de conception du moteur ont été proposés par l’IA puis tranchés par moi. |
| Spécification | 70 % | 30 % | La spécification a été rédigée par Copilot à partir de ces échanges; j’ai tranché les choix (Thomas, Mina, avatars). |
| Algorithmique | 50 % | 25 % | L’automate et le choix des replis sont issus des échanges avec l’IA; les règles ont été validées par les parcours joués. |
| Validation | 35 % | 25 % | J’ai testé dans le navigateur et trouvé des bugs (sang-froid au-dessus du maximum, preuve contre le mauvais suspect). |
| Code | 90 % | 90 % | Code largement généré par l’IA; relecture et corrections à ma charge. |
| Tests | 85 % | 80 % | Tests écrits avec l’IA; j’ai exécuté la suite et interprété les résultats. |
| CI/CD | 20 % | 60 % | Pas de travail CI/CD spécifique à F8. |
| Rédaction | 80 % | 60 % | Ce rapport et les diagrammes sont préparés avec l’IA; ils doivent être relus et réécrits avec mes mots. |
| Débogage | 70 % | 60 % | L’IA a aidé à analyser les échecs; les bugs ont été repérés par mes essais dans le navigateur. |

![Araignée IA F8 — contribution estimée et plafonds communs](diagrams/part-ia-f8.svg)

La moyenne arithmétique non pondérée est de **59 %** : niveau haut (idéation,
conception, spécification, algorithmique, validation) **49 %** pour un plafond
moyen de 28 %; niveau bas (code, tests, CI/CD, rédaction, débogage) **69 %** pour
un plafond moyen de 70 %.

**Dépassements de plafond.** Huit compétences sur dix dépassent le plafond :
idéation (+15 points), conception (+15), spécification (+40), algorithmique
(+25), validation (+10), tests (+5), rédaction (+20) et débogage (+10). Le code
atteint exactement son plafond de 90 %; seul le CI/CD est nettement en dessous.
Le dépassement est le plus fort sur les compétences de haut niveau, celles que
le dossier de lancement voulait réserver à l’humain.

**Engagement non tenu.** Dans la fiche F4, je m’étais engagée à rédiger moi-même
la spécification et l’algorithme de F8 avant de recourir à l’IA. Ce n’a pas été
fait : la spécification a été rédigée par Copilot et l’algorithme conçu avec
Claude. Deux raisons : le délai, et le fait que la mécanique (versions de repli,
sang-froid, automate) s’est découverte en cours de route, au fil des essais dans
le navigateur, plutôt que d’être connue à l’avance. Mon apport a surtout été de
choisir, de tester et de corriger, ce qui est réel mais n’est pas l’engagement
pris.

**Pour F12.** Je rédigerai moi-même la spécification et l’algorithme d’alignement
avant tout recours à l’IA, en écrivant d’abord les règles et les cas limites à la
main; je n’utiliserai l’IA ensuite que pour la revue et les tests. Je consignerai
l’usage réel des outils dans la PR, et je réécrirai ce rapport avec mes propres
mots avant remise. Ne pas transmettre de secret à un outil IA, et ne pas
intégrer de LLM au moteur métier.

## Références du dépôt

- [Dossier de lancement et plafonds IA](dossier-lancement.md)
- [Spécification F8](features/F8-confrontation.md)
- [Diagramme de classes F8](diagrams/f8-classes.svg)
- [Automate F8](diagrams/f8-automate.svg)
- [Araignée IA F8](diagrams/part-ia-f8.svg)
- [Moteur de confrontation](../src/main/java/fr/miage/plottwist/investigation/domain/algo/ConfrontationEngine.java)
- [Convertisseur de temps](../src/main/java/fr/miage/plottwist/investigation/domain/algo/ConfrontationTimeConverter.java)
- [Modèle `Confrontation`](../src/main/java/fr/miage/plottwist/investigation/domain/model/Confrontation.java)
- [Service F8](../src/main/java/fr/miage/plottwist/investigation/application/service/F8Service.java)
- [Contrôleur REST F8](../src/main/java/fr/miage/plottwist/investigation/adapter/in/web/F8Controller.java)
- [Fixture en mémoire](../src/main/java/fr/miage/plottwist/investigation/adapter/out/memory/InMemoryF8FixtureAdapter.java)
