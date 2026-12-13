package fr.miage.plottwist.investigation.domain.algo;

import fr.miage.plottwist.investigation.domain.model.AllenRelation;
import fr.miage.plottwist.investigation.domain.model.Claim;
import fr.miage.plottwist.investigation.domain.model.Interference;
import fr.miage.plottwist.investigation.domain.model.InterferenceType;
import fr.miage.plottwist.investigation.domain.model.TraceMark;
import java.util.ArrayList;
import java.util.List;

/**
 * Détecte les contradictions d'alibis. Coût : O(n²) pour les déclarations
 * et O(n·m) pour les traces ; chaque paire n'est examinée qu'une fois.
 */
public final class InterferenceDetector {

    public List<Interference> detect(List<Claim> claims, List<TraceMark> traces) {
        List<Interference> found = new ArrayList<>();

        for (int i = 0; i < claims.size(); i++) {
            Claim a = claims.get(i);
            for (int j = i + 1; j < claims.size(); j++) {
                Claim b = claims.get(j);
                AllenRelation relation = AllenRelation.between(a.interval(), b.interval());
                if (!relation.sharesTime()) {
                    continue;
                }
                if (a.suspectId().equals(b.suspectId())) {
                    if (!a.place().equals(b.place())) {
                        found.add(new Interference(InterferenceType.UBIQUITY, a.label(), b.label(), relation));
                    }
                } else if (a.place().equals(b.place()) && (a.alone() || b.alone())) {
                    found.add(new Interference(
                            InterferenceType.SOLITUDE_CONTRADICTED_BY_SUSPECT, a.label(), b.label(), relation));
                }
            }
        }

        for (Claim claim : claims) {
            if (!claim.alone()) {
                continue;
            }
            for (TraceMark trace : traces) {
                AllenRelation relation = AllenRelation.between(claim.interval(), trace.interval());
                if (claim.place().equals(trace.place()) && relation.sharesTime()) {
                    found.add(new Interference(
                            InterferenceType.SOLITUDE_CONTRADICTED_BY_TRACE, claim.label(), trace.label(), relation));
                }
            }
        }
        return List.copyOf(found);
    }
}
