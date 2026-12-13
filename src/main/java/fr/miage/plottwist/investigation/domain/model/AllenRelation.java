package fr.miage.plottwist.investigation.domain.model;

/** Les 13 relations de l'algèbre d'intervalles d'Allen (a par rapport à b). */
public enum AllenRelation {
    BEFORE, MEETS, OVERLAPS, STARTS, DURING, FINISHES, EQUALS,
    AFTER, MET_BY, OVERLAPPED_BY, STARTED_BY, CONTAINS, FINISHED_BY;

    public static AllenRelation between(TimeInterval a, TimeInterval b) {
        int startCmp = a.start().compareTo(b.start());
        int endCmp = a.end().compareTo(b.end());
        int aEndVsBStart = a.end().compareTo(b.start());
        int aStartVsBEnd = a.start().compareTo(b.end());

        if (aEndVsBStart < 0) return BEFORE;
        if (aEndVsBStart == 0) return MEETS;
        if (aStartVsBEnd > 0) return AFTER;
        if (aStartVsBEnd == 0) return MET_BY;

        // À partir d'ici, les deux intervalles ont du temps en commun.
        if (startCmp == 0 && endCmp == 0) return EQUALS;
        if (startCmp == 0) return endCmp < 0 ? STARTS : STARTED_BY;
        if (endCmp == 0) return startCmp > 0 ? FINISHES : FINISHED_BY;
        if (startCmp < 0) return endCmp < 0 ? OVERLAPS : CONTAINS;
        return endCmp > 0 ? OVERLAPPED_BY : DURING;
    }

    public AllenRelation inverse() {
        return switch (this) {
            case BEFORE -> AFTER;
            case AFTER -> BEFORE;
            case MEETS -> MET_BY;
            case MET_BY -> MEETS;
            case OVERLAPS -> OVERLAPPED_BY;
            case OVERLAPPED_BY -> OVERLAPS;
            case STARTS -> STARTED_BY;
            case STARTED_BY -> STARTS;
            case DURING -> CONTAINS;
            case CONTAINS -> DURING;
            case FINISHES -> FINISHED_BY;
            case FINISHED_BY -> FINISHES;
            case EQUALS -> EQUALS;
        };
    }

    /** Vrai si les deux intervalles partagent au moins un instant (pas de simple contact). */
    public boolean sharesTime() {
        return switch (this) {
            case BEFORE, MEETS, AFTER, MET_BY -> false;
            default -> true;
        };
    }
}
