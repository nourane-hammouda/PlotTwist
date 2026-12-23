package fr.miage.plottwist.investigation.application.service;

import fr.miage.plottwist.investigation.application.port.in.LockedDoorUseCases;
import fr.miage.plottwist.investigation.application.port.out.LockedDoorPuzzleSource;
import fr.miage.plottwist.investigation.application.port.out.SpatialGraphPersistencePort;
import fr.miage.plottwist.investigation.domain.algo.LockedDoorSolver;
import fr.miage.plottwist.investigation.domain.exception.ResourceNotFoundException;
import fr.miage.plottwist.investigation.domain.model.AccessibilityReport;
import fr.miage.plottwist.investigation.domain.model.DoorwayRef;
import fr.miage.plottwist.investigation.domain.model.LockedDoorPuzzle;
import fr.miage.plottwist.investigation.domain.model.Place;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.SpatialGraph;
import fr.miage.plottwist.investigation.domain.model.SuspectPosition;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service applicatif de l'énigme « La porte verrouillée » (F2).
 * Charge le plan, délègue le calcul au domaine et met en forme les réponses.
 */
public class LockedDoorService implements LockedDoorUseCases {

    private final SpatialGraphPersistencePort graphPersistencePort;
    private final LockedDoorPuzzleSource puzzleSource;
    private final LockedDoorSolver solver;

    public LockedDoorService(SpatialGraphPersistencePort graphPersistencePort,
                             LockedDoorPuzzleSource puzzleSource,
                             LockedDoorSolver solver) {
        this.graphPersistencePort = Objects.requireNonNull(graphPersistencePort);
        this.puzzleSource = Objects.requireNonNull(puzzleSource);
        this.solver = Objects.requireNonNull(solver);
    }

    @Override
    public List<DoorwayView> criticalDoorways() {
        return toViews(graphPersistencePort.loadGraph().getCriticalDoorways());
    }

    @Override
    public AccessibilityView analyzeAccessibility(String fromPlaceId, List<DoorwayView> closedDoorways) {
        if (fromPlaceId == null || fromPlaceId.isBlank()) {
            throw new IllegalArgumentException("La pièce de départ est obligatoire.");
        }
        Set<DoorwayRef> closed = (closedDoorways == null ? List.<DoorwayView>of() : closedDoorways).stream()
                .map(view -> DoorwayRef.of(view.fromId(), view.toId()))
                .collect(Collectors.toSet());
        AccessibilityReport report = graphPersistencePort.loadGraph()
                .analyzeAccessibility(PlaceId.of(fromPlaceId), closed);
        return new AccessibilityView(
                report.from().value(),
                toViews(report.closedDoorways()),
                sortedIds(report.reachable()),
                sortedIds(report.unreachable()),
                toViews(report.criticalDoorways()),
                report.everyPlaceReachable());
    }

    @Override
    public List<PuzzleView> listPuzzles() {
        Map<PlaceId, String> names = placeNames(graphPersistencePort.loadGraph());
        return puzzleSource.findAll().stream()
                .map(puzzle -> new PuzzleView(
                        puzzle.id(),
                        puzzle.title(),
                        puzzle.story(),
                        puzzle.timeWindow(),
                        puzzle.crimePlaceId().value(),
                        names.getOrDefault(puzzle.crimePlaceId(), puzzle.crimePlaceId().value()),
                        toViews(puzzle.lockedDoorways()),
                        puzzle.suspects().stream()
                                .map(suspect -> new SuspectView(
                                        suspect.suspectId(),
                                        suspect.suspectName(),
                                        suspect.placeId().value(),
                                        names.getOrDefault(suspect.placeId(), suspect.placeId().value())))
                                .toList()))
                .toList();
    }

    @Override
    public VerdictView answerPuzzle(String puzzleId, Set<String> suspectIds) {
        LockedDoorPuzzle puzzle = puzzleSource.findById(puzzleId)
                .orElseThrow(() -> new ResourceNotFoundException("Énigme introuvable : " + puzzleId));
        SpatialGraph plan = graphPersistencePort.loadGraph();
        LockedDoorSolver.Verdict verdict =
                solver.check(plan, puzzle, suspectIds == null ? Set.of() : Set.copyOf(suspectIds));
        LockedDoorSolver.Solution solution = verdict.solution();
        return new VerdictView(
                puzzle.id(),
                verdict.correct(),
                List.copyOf(solution.suspectsWhoCouldReach()),
                solution.keyRequired(),
                sortedIds(solution.accessibility().reachable()),
                explain(puzzle, solution, placeNames(plan)));
    }

    // -------------------------------------------------------------------------
    // Mise en forme
    // -------------------------------------------------------------------------

    private static String explain(LockedDoorPuzzle puzzle, LockedDoorSolver.Solution solution,
                                  Map<PlaceId, String> names) {
        String crime = names.getOrDefault(puzzle.crimePlaceId(), puzzle.crimePlaceId().value());
        String doors = puzzle.lockedDoorways().stream()
                .sorted(Comparator.comparing(DoorwayRef::toString))
                .map(door -> names.getOrDefault(door.first(), door.first().value())
                        + " – " + names.getOrDefault(door.second(), door.second().value()))
                .collect(Collectors.joining(" et "));
        String otherRooms = solution.accessibility().reachable().stream()
                .filter(id -> !id.equals(puzzle.crimePlaceId()))
                .map(id -> names.getOrDefault(id, id.value()))
                .sorted()
                .collect(Collectors.joining(", "));
        String crimeInSentence = crime.isEmpty() ? crime : Character.toLowerCase(crime.charAt(0)) + crime.substring(1);
        String access = otherRooms.isEmpty()
                ? crimeInSentence + " n'est plus accessible depuis aucune autre pièce."
                : crimeInSentence + " ne reste accessible que depuis : " + otherRooms + ".";
        String prefix = (puzzle.lockedDoorways().size() == 1
                ? "Avec le passage " + doors + " fermé à clé, "
                : "Avec les passages " + doors + " fermés à clé, ") + access + " ";

        if (solution.keyRequired()) {
            return prefix + "Aucun suspect ne s'y trouvait : le coupable avait forcément la clé.";
        }
        List<String> who = puzzle.suspects().stream()
                .filter(suspect -> solution.suspectsWhoCouldReach().contains(suspect.suspectId()))
                .map(SuspectPosition::suspectName)
                .toList();
        return prefix + (who.size() == 1
                ? "Seul·e " + who.getFirst() + " pouvait y entrer sans clé."
                : String.join(", ", who) + " pouvaient y entrer sans clé.");
    }

    private static Map<PlaceId, String> placeNames(SpatialGraph plan) {
        return plan.getAllPlaces().stream().collect(Collectors.toMap(Place::id, Place::name));
    }

    private static List<String> sortedIds(Collection<PlaceId> ids) {
        return ids.stream().map(PlaceId::value).sorted().toList();
    }

    private static List<DoorwayView> toViews(Collection<DoorwayRef> doorways) {
        return doorways.stream()
                .sorted(Comparator.comparing(DoorwayRef::toString))
                .map(door -> new DoorwayView(door.first().value(), door.second().value()))
                .toList();
    }
}
