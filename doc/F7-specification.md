# Spécification de F7 — Détection des contradictions d'alibis

## 1. But

F7 détecte les incompatibilités temporelles et géographiques entre des déclarations et des traces.
Il aide à confronter les récits des suspects, sans décider à lui seul qui ment.
Les intervalles sont comparés selon les relations d'Allen afin de repérer ceux qui partagent du temps.

## 2. Les 13 relations d'Allen

Les relations décrivent l'intervalle A par rapport à l'intervalle B.

| Relation | Signification |
|---|---|
| `BEFORE` | A se termine avant que B commence, sans instant commun. |
| `MEETS` | A se termine exactement au début de B ; ils se touchent sans partager de temps. |
| `OVERLAPS` | A commence avant B et se termine pendant B. |
| `STARTS` | A et B commencent ensemble, mais A se termine avant B. |
| `DURING` | A commence après B et se termine avant B. |
| `FINISHES` | A commence après B, mais les deux intervalles se terminent ensemble. |
| `EQUALS` | A et B ont le même début et la même fin. |
| `AFTER` | A commence après la fin de B, sans instant commun. |
| `MET_BY` | A commence exactement à la fin de B ; ils se touchent sans partager de temps. |
| `OVERLAPPED_BY` | A commence pendant B et se termine après B. |
| `STARTED_BY` | A et B commencent ensemble, mais A se termine après B. |
| `CONTAINS` | A commence avant B et se termine après B. |
| `FINISHED_BY` | A commence avant B, mais les deux intervalles se terminent ensemble. |

Seules `BEFORE`, `MEETS`, `AFTER` et `MET_BY` ne partagent aucun temps.
Les neuf autres relations impliquent un chevauchement temporel selon `sharesTime()`.

## 3. Quand deux déclarations se contredisent

- **Ubiquité :** un même suspect déclare se trouver dans deux lieux distincts pendant des intervalles qui partagent du temps. Ces déclarations sont incompatibles.
- **Solitude contredite par un autre suspect :** A se déclare seul au lieu P pendant I, tandis qu'un autre suspect B affirme être à P pendant une période qui partage du temps avec I. Les deux récits ne peuvent être vrais simultanément.
- **Solitude contredite par une trace :** A se déclare seul au lieu P pendant I, et une trace F3 située en P partage du temps avec I (avec la tolérance de ±1 minute autour de l'instant de la trace). On suppose alors que la trace prouve une présence ou un événement sur place.

## 4. Comment on obtient « seul »

Un récit F1 de type `LOCATION` ou `ALIBI` dont l'unique participant est son déclarant est interprété comme une déclaration de solitude.
Les récits de type `RELATION` ou `ACTIVITY` ne sont pas concernés : avec un seul participant, ils ne disent pas que la personne est seule quelque part.
F7 peut donc déduire cette information du nombre de participants et du type déjà fournis par F1.
Aucun champ « seul » supplémentaire n'est nécessaire dans le modèle de Nourane.

## 5. Hypothèses et limites

Par défaut, un récit sans durée explicite est représenté par un intervalle de 15 minutes.
Une trace F3 est traitée comme un instant assorti d'une tolérance de ±1 minute.
Le lieu et l'heure de fin des récits devront être fournis ultérieurement par F1.
Une déclaration sans lieu est ignorée par le détecteur.
Chaque paire contradictoire n'est signalée qu'une seule fois.
La détection signale une contradiction possible selon ces hypothèses ; elle ne constitue pas une preuve certaine de mensonge.