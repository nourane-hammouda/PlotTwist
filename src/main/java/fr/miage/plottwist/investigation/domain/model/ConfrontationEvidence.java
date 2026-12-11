package fr.miage.plottwist.investigation.domain.model;

import java.util.Objects;

public record ConfrontationEvidence(Trace trace, EvidenceAssessment assessment) {
    public ConfrontationEvidence {
        Objects.requireNonNull(trace, "trace is required");
        Objects.requireNonNull(assessment, "assessment is required");
        if (assessment == EvidenceAssessment.DUPLICATE || assessment == EvidenceAssessment.TERMINAL) {
            throw new IllegalArgumentException("ignored evidence must not be stored in a confrontation");
        }
    }
}
