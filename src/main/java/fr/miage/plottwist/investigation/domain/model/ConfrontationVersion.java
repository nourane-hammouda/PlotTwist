package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidConfrontationException;

import java.util.List;
import java.util.Objects;

public record ConfrontationVersion(String id, List<Declaration> declarations) {
    public ConfrontationVersion {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(declarations, "declarations are required");
        if (id.isBlank()) {
            throw new InvalidConfrontationException("version id must not be blank");
        }
        declarations = List.copyOf(declarations);
        if (declarations.isEmpty()) {
            throw new InvalidConfrontationException("a version requires at least one declaration");
        }

        String suspectId = declarations.getFirst().suspectId();
        if (declarations.stream().anyMatch(declaration -> !declaration.suspectId().equals(suspectId))) {
            throw new InvalidConfrontationException("all declarations in a version must belong to one suspect");
        }
    }

    public String suspectId() {
        return declarations.getFirst().suspectId();
    }
}
