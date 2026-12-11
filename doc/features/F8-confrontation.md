Rédigé avec l'assistance de GitHub Copilot, relu et validé par Zaineb BenMahmoud.

# F8 — Mécanique de confrontation

**Version cible :** v0.2
**Branche :** `feature/F8-Mecanique-confrontation`
**Statut :** Spécification
**Date de référence de #AF42 :** 2026-11-24
**Fuseau de l'enquête :** `Europe/Paris`

## 1. Objectif et périmètre

> « Tout le monde ment, mais pas pour la même raison. »

F8 permet au joueur de confronter un suspect avec une trace matérielle. Elle transforme une preuve en réaction, en changement de version et, éventuellement, en aveu. Le moteur ne connaît ni l'intrigue ni les motivations narratives : il fonctionne avec des suspects, des versions et des secrets fournis en données.

La version principale d'un suspect est formée de ses déclarations F4. Ses versions de repli sont des données ordonnées propres à la fixture F8. F8 lit les traces F3 sans modifier leur modèle, leur fixture ni leur code. F4 fournit les déclarations et la vérité terrain existantes. L'affaire principale reste le meurtre de Victor Delatour, dont Mina est coupable. La confrontation d'Éloïse révèle uniquement un secret secondaire lié au vol caché avec Gabriel; elle ne la désigne pas comme meurtrière.

Les secrets de la fixture F8 sont provisoires. Le complot « Le vol caché » reprend le lien F5 Gabriel → Éloïse : un objet précieux a été dérobé et le mensonge sert à cacher leur passage. La formulation définitive et les détails de narration seront validés jeudi avec Nourane.

## 2. Scénario joueur

Le parcours guidé fait observer la frise des alibis F4, relier deux déclarations en conflit, puis confronter le suspect concerné avec une trace F8. Le tableau F8 est une lecture de la version défendue; il ne choisit pas l'heure de la preuve. L'heure et le lieu de la trace sont comparés automatiquement par le moteur. La réaction met à jour le sang-froid, la version active et l'état. Enfin, le joueur formule séparément son accusation pour le meurtre de Victor Delatour.

Une trace peut être utilisée de nouveau contre un autre suspect, mais une seule fois contre un même suspect. Le même ordre de preuves produit les mêmes réactions, transitions, aveux et variations de score.

## 3. Repères temporels et règle de contradiction

Les traces F3 portent un `Instant`. Les déclarations F4 portent des `LocalTime`, sans date ni fuseau. Avant toute comparaison, F8 convertit les bornes F4 en instants :

1. La date de référence de la soirée #AF42 est le **24 novembre 2026**, alignée sur la date des événements de la fixture F1.
2. Chaque heure F4 est interprétée dans le fuseau **`Europe/Paris`**, puis convertie en `Instant`.
3. Si l'heure de fin est antérieure ou égale à l'heure de début, la fin est placée le lendemain. L'intervalle demeure semi-ouvert : **début inclus, fin exclue**.
4. Le timestamp F3 est comparé directement comme `Instant`; il n'est pas réinterprété comme une heure locale.

Cette comparaison sur une date complète permet à F8 de traiter un créneau qui traverse minuit, contrairement à une comparaison de `LocalTime` isolés. Le modèle F4 actuel interdit toutefois une déclaration dont la fin est antérieure ou égale au début; cette limite devra être prise en compte à la frontière entre la source F4 et la conversion F8. La fixture F8 peut exercer la règle de passage au lendemain.

Une trace contredit une déclaration si, et seulement si :

- son instant converti tombe dans le créneau `[début, fin[` de cette déclaration ;
- son lieu est renseigné ;
- son `locationId` diffère du lieu déclaré.

Une trace dont le lieu est identique au lieu déclaré est compatible avec cette déclaration. Une trace sans lieu ou hors de tout créneau déclaré est hors sujet.

## 4. Données de confrontation

### 4.1 Version

Une version est un ensemble ordonné de déclarations d'un suspect :

- **Version principale** : toutes les déclarations F4 du suspect.
- **Versions de repli** : ensembles de déclarations propres à la fixture F8, ordonnés par priorité.

Une version est compatible avec les preuves posées si aucune preuve pertinente déjà posée ne contredit une de ses déclarations. Une preuve hors sujet ne retire pas une version. Après une contradiction de la version active, le suspect passe à la première version de repli encore compatible avec l'ensemble des preuves posées, dans l'ordre de la fixture.

Si aucune version de repli ne reste compatible, les versions sont épuisées. Le suspect ne choisit pas arbitrairement une nouvelle histoire : il peut répondre « Je n'ai plus rien à dire ». Une preuve forte ultérieure reste nécessaire pour provoquer la suite de l'aveu.

Après épuisement, une nouvelle trace reste pertinente si son heure tombe dans un créneau de la version principale ou d'un repli. Elle est alors comparée à l'ensemble des versions de la fixture; une trace qui contredit toutes ces versions peut constituer la preuve forte attendue. Une trace sans créneau correspondant reste hors sujet.

### 4.2 Profil d'un suspect

Les profils sont des données de fixture, non des règles codées en dur. Chaque profil déclare :

| Donnée | Signification |
|---|---|
| Nombre et ordre des versions de repli | Nombre de récits alternatifs et priorité de sélection |
| Sang-froid initial | Valeur au début de la confrontation |
| Seuil d'aveu partiel | À cette valeur ou en dessous, un suspect coupable peut livrer un aveu partiel |
| Multiplicateur par type de trace | Valeur de perte de sang-froid d'une contradiction : `ACCESS_BADGE`, `BROKEN_GLASS`, `PHYSICAL_TRACE` |
| Effet du hors-sujet | Variation du sang-froid : stress (perte) ou assurance (gain) |
| Seuil de fermeture | Nombre de preuves hors sujet distinctes qui ferme la piste |
| Innocent du meurtre | Indique si le suspect n'a pas commis le meurtre; n'interdit pas l'aveu d'un secret secondaire auquel il participe |

Une preuve compatible rend **1 point** de sang-froid. Une contradiction enlève le nombre de points défini par le multiplicateur de son type. Une preuve hors sujet applique l'effet du profil. Quand deux preuves consécutives contre le même suspect ont le même type, la variation de sang-froid de la seconde est divisée par deux; les demi-points sont conservés. Une preuve hors sujet unique augmente le compteur de fermeture d'une unité, indépendamment de l'effet de sang-froid.

### 4.3 Secret

`ConfrontationSecret` désigne le secret utilisé par F8. Il ne s'appelle pas `Secret`, afin d'éviter un doublon avec le futur modèle F5.

| Donnée | Rôle |
|---|---|
| Type | `VOL`, `CHANTAGE` ou `MEURTRE` |
| Titre | Intitulé révélé lors de l'aveu partiel |
| Description | Détail complet révélé lors de l'aveu complet |
| Participants | Liste ordonnée des suspects impliqués |
| `innocenteDuMeurtre` | Indique si le suspect actuellement confronté est innocent du meurtre; un secret secondaire peut néanmoins être avoué s'il en est participant |
| `provisional` | Indique que le secret vient de la fixture de test et que sa narration reste à valider |

Lors d'un aveu partiel sur un secret impliquant plusieurs suspects, le suspect désigne le participant suivant dans la liste. Le dernier participant n'en désigne aucun. L'aveu complet révèle la description intégrale du secret et la responsabilité du suspect concerné.

Le secret provisoire « Le vol caché » ordonne ses participants Gabriel puis Éloïse. Un aveu d'Éloïse confirme ce vol secondaire et son mensonge sur leur passage; il ne change pas la vérité terrain du meurtre.

Le port **`SecretSource`** fournit les secrets associés à un suspect et à une enquête. En v0.2, il lit la fixture F8. Plus tard, il sera raccordé aux secrets générés par F5. Le moteur de confrontation ne dépend pas de la manière dont la source produit ses données.

## 5. Automate à états finis

L'état initial est `ASSURÉ`. Les états terminaux sont `AVEU_COMPLET` et `FERMÉ`. Seul un secret de type `MEURTRE` est bloqué pour un suspect innocent du meurtre : il ne rejoint jamais un état d'aveu, s'indigne et le joueur perd **1 point** pour chaque contradiction présentée contre lui. Un suspect innocent du meurtre peut en revanche avouer un secret `VOL` ou `CHANTAGE` auquel il participe, comme dans la fixture #AF42.

| État courant | Condition | État suivant et réaction |
|---|---|---|
| `ASSURÉ` | Première contradiction ou effet de stress | `SUR_LA_DÉFENSIVE`; appliquer la variation et, en cas de contradiction, sélectionner le premier repli compatible |
| `SUR_LA_DÉFENSIVE` | Sang-froid inférieur ou égal au seuil d'aveu partiel, suspect coupable du secret actif | `AVEU_PARTIEL`; révéler le type et le titre du secret, puis le maillon suivant s'il existe |
| Tout état non terminal | Nombre de preuves hors sujet atteint le seuil du profil | `FERMÉ`; la fermeture prime sur tout autre changement d'état produit par cette preuve |
| `AVEU_PARTIEL` | Une preuve forte supplémentaire contredit toutes les versions et le suspect est coupable du secret actif | `AVEU_COMPLET`; révéler la description complète |
| Tout état non terminal | La dernière version compatible est éliminée alors que le sang-froid reste au-dessus du seuil partiel | Rester dans l'état courant et répondre « Je n'ai plus rien à dire »; attendre une preuve forte |
| Tout état non terminal | Le secret confronté est de type `MEURTRE`, le suspect en est innocent et reçoit une preuve contradictoire | Rester hors des états d'aveu, s'indigner et retirer 1 point au joueur |
| `AVEU_COMPLET` ou `FERMÉ` | Toute preuve ultérieure | Aucun changement; la confrontation est terminée |

Une **preuve forte** est une trace qui contredit une déclaration située dans son créneau et élimine la dernière version encore compatible. Si les versions sont déjà épuisées, une nouvelle trace est forte lorsqu'elle tombe dans au moins un créneau des versions de la fixture et contredit toutes les déclarations de ces versions à cette heure. Elle permet de poursuivre l'aveu; elle ne rend pas à elle seule un suspect innocent du meurtre coupable.

## 6. Exemples de confrontation sur #AF42

### 6.1 Déclarations F4 utilisées

Les six déclarations de la fixture #AF42 documentées par F4 servent de contexte. Les heures ci-dessous sont celles de la soirée du 24 novembre 2026 à Paris. La vérité terrain F4 désigne `d1` et `d3` comme mensongères.

| ID | Suspect | Lieu | Créneau local |
|---|---|---|---|
| d1 | Éloïse Varenne | Loge 3 | 21:00–21:30 |
| d2 | Gabriel Moreau | Loge 3 | 21:15–21:25 |
| d3 | Mina Sorel | Scène | 21:40–22:00 |
| d4 | Mina Sorel | Régie | 21:50–22:10 |
| d5 | Thomas Rivière | Scène | 21:10–21:20 |
| d6 | Léonard Faye | Coulisses | 21:30–21:40 |

Les traces ci-dessous sont **la fixture de test propre à F8**. Elles ne prétendent pas déjà exister dans F3 et ne modifient pas la fixture F3.

Pour Éloïse, les replis ordonnés sont :

1. **Repli 1** : Scène `[21:00,21:20[`, Foyer `[21:20,21:30[`.
2. **Repli 2** : Scène `[21:00,21:20[`, Loge 3 `[21:20,21:30[`.

Son profil de test commence à 12 points, avec seuil partiel à 4 et multiplicateurs `ACCESS_BADGE = 2`, `BROKEN_GLASS = 3`, `PHYSICAL_TRACE = 2`. Son seuil de fermeture est 3 preuves hors sujet.

### 6.2 Déroulement d'Éloïse : six coups

| Coup | Trace F8 (heure locale) | Réaction et version | Sang-froid / état |
|---|---|---|---|
| 1 | `ACCESS_BADGE`, 21:12, Scène (`2026-11-24T20:12:00Z`) | Contredit d1, qui place Éloïse Loge 3. Les deux replis restent compatibles; le premier, Scène, devient actif. | 12 → 10; `ASSURÉ` → `SUR_LA_DÉFENSIVE` |
| 2 | `ACCESS_BADGE`, 21:16, Scène (`2026-11-24T20:16:00Z`) | Compatible avec le repli 1 : « Et alors ? ». Même type que le coup précédent, le gain de 1 est divisé par deux. | 10 → 10,5 |
| 3 | `PHYSICAL_TRACE`, 21:24, Loge 3 (`2026-11-24T20:24:00Z`) | Contredit le Foyer du repli 1. Le repli 2 est le premier encore compatible avec toutes les preuves : il devient actif. | 10,5 → 8,5 |
| 4 | `ACCESS_BADGE`, 21:26, Scène (`2026-11-24T20:26:00Z`) | Contredit la Loge 3 du repli 2. Aucune version ne reste compatible; sang-froid encore haut : « Je n'ai plus rien à dire. » | 8,5 → 6,5; versions épuisées |
| 5 | `BROKEN_GLASS`, 21:27, Scène (`2026-11-24T20:27:00Z`) | Preuve forte qui confirme l'incompatibilité des versions. Éloïse atteint le seuil : aveu partiel, révélation du secret provisoire « Le vol caché » et de son lien avec Gabriel. | 6,5 → 3,5; `AVEU_PARTIEL` |
| 6 | `PHYSICAL_TRACE`, 21:28, Scène (`2026-11-24T20:28:00Z`) | Nouvelle preuve forte après l'aveu partiel. Éloïse confirme que le mensonge cachait leur passage lié au vol de l'objet précieux. | 3,5 → 1,5; `AVEU_COMPLET` |

Cet aveu est une piste secondaire. Il ne remplace pas l'accusation du meurtre : la vérité terrain reste Mina pour la mort de Victor Delatour.

L'exemple utilise la date et le fuseau de référence : 21:12 à Paris correspond à 20:12 UTC le 24 novembre 2026. Les six traces d'Éloïse lui sont explicitement attribuées; chaque identifiant de trace ne peut être rejoué contre elle.

### 6.3 Parcours de Gabriel : quatre preuves ciblées

| Coup | Trace F8 (heure locale) | Réaction et version | Sang-froid / état |
|---|---|---|---|
| 1 | `ACCESS_BADGE`, 21:16, Scène (`2026-11-24T20:16:00Z`) | Contredit sa déclaration d2, qui le place Loge 3. Le repli Scène devient actif. | 8 → 6; `ASSURÉ` → `SUR_LA_DÉFENSIVE` |
| 2 | `PHYSICAL_TRACE`, 21:21, Loge 3 (`2026-11-24T20:21:00Z`) | Contredit le repli Scène; aucune version ne reste compatible. | 6 → 5; versions épuisées |
| 3 | `BROKEN_GLASS`, 21:22, Foyer (`2026-11-24T20:22:00Z`) | Preuve forte; aveu partiel du secret provisoire « Le vol caché », avec Éloïse comme maillon suivant. | 5 → 3; `AVEU_PARTIEL` |
| 4 | `PHYSICAL_TRACE`, 21:23, Foyer (`2026-11-24T20:23:00Z`) | Nouvelle preuve forte après l'aveu partiel. | 3 → 2; `AVEU_COMPLET` |

### 6.4 Parcours de Thomas : cinq preuves ciblées

| Coup | Trace F8 (heure locale) | Réaction et version | Sang-froid / état |
|---|---|---|---|
| 1 | `PHYSICAL_TRACE`, 21:15, Coulisses (`2026-11-24T20:15:00Z`) | Contredit d5, qui le place sur scène. Le repli Coulisses devient actif. | 6 → 5; `ASSURÉ` → `SUR_LA_DÉFENSIVE` |
| 2 | `ACCESS_BADGE`, 21:16, Foyer (`2026-11-24T20:16:00Z`) | Contredit le repli Coulisses; aucune version ne reste compatible. | 5 → 4; versions épuisées |
| 3 | `BROKEN_GLASS`, 21:17, Foyer (`2026-11-24T20:17:00Z`) | Preuve forte, mais le seuil d'aveu n'est pas encore atteint. | 4 → 3; `SUR_LA_DÉFENSIVE` |
| 4 | `PHYSICAL_TRACE`, 21:18, Foyer (`2026-11-24T20:18:00Z`) | Nouvelle preuve forte; aveu partiel du secret provisoire associé à Thomas. | 3 → 2; `AVEU_PARTIEL` |
| 5 | `ACCESS_BADGE`, 21:19, Foyer (`2026-11-24T20:19:00Z`) | Une autre preuve forte après l'aveu partiel. | 2 → 1; `AVEU_COMPLET` |

Ce parcours d'aveu n'est pas la seule fin possible pour Thomas. Son seuil de fermeture est de 2 : si on lui présente deux traces hors sujet distinctes (par exemple deux traces destinées à Éloïse), sa piste passe à `FERMÉ` et toute preuve ultérieure reste sans effet. C'est ce résultat de fermeture qui est retenu dans le tableau des profils (§7). La fin dépend donc de l'ordre et du choix des traces présentées, sans aucun aléa.

La fixture #AF42 fournit donc quinze traces ciblées : six pour Éloïse, quatre pour Gabriel et cinq pour Thomas. Toute trace présentée à un autre suspect est hors sujet avant la comparaison des déclarations; elle ne peut pas épuiser ses versions ni contredire son alibi.

## 7. Profils de test v0.2

Ces valeurs constituent des exemples déterministes de fixture, pas un équilibrage définitif du jeu.

| Profil | Replis | Sang-froid initial | Seuil partiel | Multiplicateurs (badge / vitre / trace physique) | Hors sujet | Seuil fermeture | Innocent du meurtre | Résultat testé |
|---|---:|---:|---:|---|---|---:|---|---|
| Éloïse Varenne | 2 | 12 | 4 | 2 / 3 / 2 | Stress −1 | 3 | Oui | Aveu complet du vol caché partagé avec Gabriel; ne la désigne pas comme meurtrière |
| Gabriel Moreau | 1 | 8 | 3 | 2 / 2 / 1 | Assurance +1 | 4 | Oui | Aveu partiel du vol caché et désignation d'Éloïse comme maillon suivant |
| Thomas Rivière | 1 | 6 | 2 | 1 / 1 / 1 | Assurance +1 | 2 | Oui | Fermeture (`FERMÉ`) après deux preuves hors sujet distinctes; avec ses cinq traces ciblées, il peut aussi aller jusqu'à l'aveu (§6.4) |

## 8. Algorithme et déterminisme

Pour chaque preuve, le moteur :

1. Vérifie que le suspect n'est pas dans un état terminal et que la trace n'a pas déjà été utilisée contre lui.
2. Convertit les déclarations F4 avec la date de référence et `Europe/Paris`, puis classe la trace comme hors sujet, compatible ou contradictoire.
3. Applique le multiplicateur de type pour une contradiction, le gain fixe d'un point pour une preuve compatible ou l'effet hors sujet du profil. Il divise par deux l'effet si le type est identique à celui de la preuve précédente contre ce suspect.
4. Mémorise la trace, actualise le compteur hors sujet et filtre les replis dans l'ordre, en conservant uniquement ceux compatibles avec toutes les preuves posées.
5. Applique les règles d'innocence, de fermeture et d'aveu dans l'ordre de priorité défini par l'automate.

Soit `V` le nombre de versions testées, version principale comprise, `P` le nombre de preuves posées et `D` le nombre maximal de déclarations par version. Le filtrage coûte **O(V × P × D)** au pire. Les transitions et mises à jour d'état coûtent **O(P)** sur une confrontation. L'ordre des versions, des preuves et des transitions est stable; l'arithmétique conserve les demi-points, sans arrondi dépendant de l'environnement.

## 9. Cas limites

- Une trace exactement au début d'un créneau est dans le créneau; elle peut contredire la déclaration si son lieu diffère.
- Une trace exactement à la fin est hors du créneau; si aucun autre créneau ne la couvre, elle est hors sujet.
- Une trace sans `locationId` est toujours hors sujet, même si son heure tombe dans un créneau.
- Une trace dont le lieu correspond à la déclaration active est compatible et rend un point de sang-froid, avant l'éventuelle réduction de moitié.
- Une preuve déjà utilisée contre ce suspect est refusée sans effet; elle reste utilisable contre un autre suspect.
- Une trace F8 concerne le suspect indiqué dans la fixture. La présenter à une autre personne la classe hors sujet; elle ne contredit aucune déclaration de cette personne.
- Une preuve après `FERMÉ` ou `AVEU_COMPLET` n'a aucun effet.
- Deux preuves hors sujet successives incrémentent le seuil de fermeture chacune; le même type divise par deux leur effet de sang-froid, pas le compteur.
- Un suspect innocent du meurtre peut révéler un secret secondaire auquel il participe, mais ne peut pas avouer le meurtre : seul un secret `MEURTRE` est bloqué par l'innocence. Une contradiction sur un secret `MEURTRE` provoque son indignation et pénalise le joueur; sur un secret `VOL` ou `CHANTAGE`, la confrontation suit l'automate normal.
- Une version principale ou un repli qui traverse minuit utilise une fin datée du lendemain. La borne de fin reste exclue.

## 10. Critères d'acceptation

1. **Si** une trace tombe exactement au début d'un créneau et son lieu diffère, **alors** la déclaration est contredite et le premier repli compatible avec toutes les preuves est sélectionné.
2. **Si** une trace tombe exactement à la fin d'un créneau, **alors** ce créneau ne la rend pas contradictoire.
3. **Si** une trace n'a pas de lieu ou ne tombe dans aucun créneau, **alors** elle est hors sujet et applique l'effet ainsi que le compteur du profil.
4. **Si** une preuve est compatible avec la version active, **alors** le suspect gagne 1 point, ou 0,5 si le type est identique à celui de la preuve précédente contre lui.
5. **Si** une contradiction élimine la version active, **alors** le moteur sélectionne le premier repli compatible avec toutes les preuves antérieures et courantes, sans tenir compte de l'ordre d'arrivée pour changer la priorité de fixture.
6. **Si** les versions sont épuisées alors que le sang-froid dépasse le seuil partiel, **alors** le suspect répond qu'il n'a plus rien à dire jusqu'à une preuve forte.
7. **Si** le suspect est innocent du meurtre, que le secret confronté est de type `MEURTRE` et qu'une preuve le contredit, **alors** il n'avoue pas, s'indigne et le score du joueur baisse d'un point.
8. **Si** la même séquence de traces est rejouée avec les mêmes profils, déclarations, replis et secrets, **alors** les états, versions actives, révélations et scores obtenus sont identiques.

## 11. Périmètre de la v0.2

**Inclus :**

- Le moteur générique complet de confrontation et son automate à cinq états.
- Les trois profils de test de la fixture, tous innocents du meurtre :
  - **Éloïse Varenne** : aveu complet du secret secondaire « Le vol caché » ;
  - **Gabriel Moreau** : aveu partiel du même secret, qui désigne Éloïse comme maillon suivant ;
  - **Thomas Rivière** : fermeture de la piste (`FERMÉ`).
- Le profil de la coupable (Mina Sorel, aveu du meurtre) n'est pas inclus : il sera ajouté avec la narration validée avec Nourane.
- Une fixture de traces F8 pour #AF42, indépendante de la fixture et du code F3.
- Une source de secrets provisoires sur fixture, dont « Le vol caché » Gabriel → Éloïse, en attente de validation de la narration jeudi avec Nourane.
- La conversion des heures F4 vers des instants datés en `Europe/Paris`, y compris la règle de passage à minuit.

**Reporté :**

- La narration définitive des secrets et leur raccordement aux données de F5.
- L'équilibrage des paramètres de profils au-delà des valeurs de test.
