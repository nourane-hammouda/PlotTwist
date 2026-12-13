package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;

/** Contradiction possible entre deux éléments, avec la relation d'Allen qui les lie. */
public record Interference(InterferenceType type, String first, String second, AllenRelation relation) {

    public Interference {
        Objects.requireNonNull(type, "type is required");
        Objects.requireNonNull(first, "first is required");
        Objects.requireNonNull(second, "second is required");
        Objects.requireNonNull(relation, "relation is required");
    }
}
