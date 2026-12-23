package fr.miage.plottwist.investigation.domain.algo;

import fr.miage.plottwist.investigation.domain.model.AccessibilityReport;
import fr.miage.plottwist.investigation.domain.model.DoorwayRef;
import fr.miage.plottwist.investigation.domain.model.LockedDoorPuzzle;
import fr.miage.plottwist.investigation.domain.model.SpatialGraph;
import fr.miage.plottwist.investigation.domain.model.SuspectPosition;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Résout l'énigme « La porte verrouillée » sur le plan F2.
 *
 * <p>Le plan est non orienté : un suspect peut atteindre la pièce du crime si et seulement si
 * sa pièce appartient à la composante connexe de la pièce du crime, une fois les passages
 * verrouillés retirés. Une seule analyse d'accessibilité depuis la pièce du crime suffit donc,
 * quel que soit le nombre de suspects.</p>
 *
 * <p>Si aucun suspect ne peut l'atteindre, le méfait n'a pu être commis que par quelqu'un qui
 * avait la clé d'un passage verrouillé.</p>
 */
public final class LockedDoorSolver {

    /**
     * Solution calculée d'une énigme.
     *
     * @param suspectsWhoCouldReach identifiants des suspects qui pouvaient atteindre la pièce du crime,
     *                              dans l'ordre de l'énigme
     * @param accessibility         accessibilité du plan depuis la pièce du crime
     */
    public record Solution(Set<String> suspectsWhoCouldReach, AccessibilityReport accessibility) {
        public Solution {
            suspectsWhoCouldReach = java.util.Collections.unmodifiableSet(new LinkedHashSet<>(suspectsWhoCouldReach));
            Objects.requireNonNull(accessibility);
        }

        /** Aucun suspect ne pouvait entrer : le coupable avait forcément la clé. */
        public boolean keyRequired() {
            return suspectsWhoCouldReach.isEmpty();
        }
    }

    /**
     * Verdict sur la réponse du joueur.
     *
     * @param correct  la réponse correspond exactement à la solution
     * @param solution la solution, renvoyée pour l'explication
     */
    public record Verdict(boolean correct, Solution solution) {}

    /**
     * Calcule la solution d'une énigme.
     *
     * @throws IllegalArgumentException si l'énigme référence une pièce ou un passage absent du plan
     */
    public Solution solve(SpatialGraph plan, LockedDoorPuzzle puzzle) {
        Objects.requireNonNull(plan, "Le plan est obligatoire.");
        Objects.requireNonNull(puzzle, "L'énigme est obligatoire.");
        for (DoorwayRef doorway : puzzle.lockedDoorways()) {
            if (!plan.containsDoorway(doorway)) {
                throw new IllegalArgumentException("L'énigme verrouille un passage absent du plan : " + doorway);
            }
        }
        for (SuspectPosition suspect : puzzle.suspects()) {
            if (!plan.containsPlace(suspect.placeId())) {
                throw new IllegalArgumentException("L'énigme place " + suspect.suspectName()
                        + " dans une pièce absente du plan : " + suspect.placeId());
            }
        }

        AccessibilityReport accessibility =
                plan.analyzeAccessibility(puzzle.crimePlaceId(), puzzle.lockedDoorways());

        Set<String> couldReach = new LinkedHashSet<>();
        for (SuspectPosition suspect : puzzle.suspects()) {
            if (accessibility.canReach(suspect.placeId())) {
                couldReach.add(suspect.suspectId());
            }
        }
        return new Solution(couldReach, accessibility);
    }

    /**
     * Compare la réponse du joueur à la solution. La réponse est juste si elle désigne
     * exactement les suspects qui pouvaient entrer ; un ensemble vide signifie « personne,
     * le coupable avait la clé ».
     *
     * @throws IllegalArgumentException si la réponse cite un suspect absent de l'énigme
     */
    public Verdict check(SpatialGraph plan, LockedDoorPuzzle puzzle, Set<String> answeredSuspectIds) {
        Objects.requireNonNull(answeredSuspectIds, "La réponse est obligatoire.");
        Set<String> known = new LinkedHashSet<>();
        puzzle.suspects().forEach(suspect -> known.add(suspect.suspectId()));
        for (String answered : answeredSuspectIds) {
            if (!known.contains(answered)) {
                throw new IllegalArgumentException("Suspect inconnu dans cette énigme : " + answered);
            }
        }
        Solution solution = solve(plan, puzzle);
        return new Verdict(solution.suspectsWhoCouldReach().equals(answeredSuspectIds), solution);
    }
}
