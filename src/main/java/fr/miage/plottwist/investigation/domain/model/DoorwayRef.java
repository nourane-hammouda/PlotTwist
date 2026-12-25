package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;

/**
 * Désigne un passage du plan par ses deux pièces, sans orientation.
 *
 * <p>Les extrémités sont rangées par ordre alphabétique : {@code DoorwayRef.of("r2", "r1")}
 * et {@code DoorwayRef.of("r1", "r2")} désignent le même passage et sont égaux.</p>
 *
 * @param first  extrémité dont l'identifiant vient en premier
 * @param second autre extrémité
 */
public record DoorwayRef(PlaceId first, PlaceId second) {

    public DoorwayRef {
        Objects.requireNonNull(first, "Une extrémité du passage est obligatoire.");
        Objects.requireNonNull(second, "Une extrémité du passage est obligatoire.");
        if (first.equals(second)) {
            throw new IllegalArgumentException("Un passage relie deux pièces distinctes : " + first);
        }
        if (first.value().compareTo(second.value()) > 0) {
            PlaceId swap = first;
            first = second;
            second = swap;
        }
    }

    public static DoorwayRef of(String a, String b) {
        return new DoorwayRef(PlaceId.of(a), PlaceId.of(b));
    }

    /** Indique si ce passage touche la pièce donnée. */
    public boolean touches(PlaceId id) {
        return first.equals(id) || second.equals(id);
    }

    @Override
    public String toString() {
        return first + "–" + second;
    }
}
