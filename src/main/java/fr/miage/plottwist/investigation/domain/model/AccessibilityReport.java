package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;
import java.util.Set;

/**
 * Résultat d'une analyse d'accessibilité du plan quand certains passages sont fermés.
 *
 * @param from              pièce de départ de l'analyse
 * @param closedDoorways    passages considérés comme fermés à clé
 * @param reachable         pièces atteignables depuis {@code from} sans franchir un passage fermé
 *                          (contient toujours {@code from})
 * @param unreachable       pièces du plan qui ne sont plus atteignables
 * @param criticalDoorways  passages encore ouverts dont la fermeture couperait le plan restant
 *                          (ponts du graphe privé des passages fermés)
 */
public record AccessibilityReport(
        PlaceId from,
        Set<DoorwayRef> closedDoorways,
        Set<PlaceId> reachable,
        Set<PlaceId> unreachable,
        Set<DoorwayRef> criticalDoorways) {

    public AccessibilityReport {
        Objects.requireNonNull(from, "La pièce de départ est obligatoire.");
        closedDoorways = Set.copyOf(closedDoorways);
        reachable = Set.copyOf(reachable);
        unreachable = Set.copyOf(unreachable);
        criticalDoorways = Set.copyOf(criticalDoorways);
        if (!reachable.contains(from)) {
            throw new IllegalArgumentException("La pièce de départ est toujours atteignable depuis elle-même.");
        }
    }

    /** Indique si toutes les pièces du plan restent atteignables depuis {@code from}. */
    public boolean everyPlaceReachable() {
        return unreachable.isEmpty();
    }

    /** Indique si la pièce donnée reste atteignable depuis {@code from}. */
    public boolean canReach(PlaceId id) {
        return reachable.contains(id);
    }
}
