package fr.miage.plottwist.investigation.adapter.out.memory;

import fr.miage.plottwist.investigation.application.port.out.LockedDoorPuzzleSource;
import fr.miage.plottwist.investigation.domain.model.DoorwayRef;
import fr.miage.plottwist.investigation.domain.model.LockedDoorPuzzle;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.SuspectPosition;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Énigmes « La porte verrouillée » du Théâtre des Astres (graine #AF42).
 *
 * <p>Les énigmes ne contiennent que les faits (portes fermées, positions) : la solution est
 * recalculée sur le plan F2. Pièces : r1 scène, r2 coulisses, r3 loge 3, r4 régie, r5 foyer.</p>
 */
@Component
public class InMemoryLockedDoorPuzzleAdapter implements LockedDoorPuzzleSource {

    private static final PlaceId SCENE = PlaceId.of("r1");
    private static final PlaceId COULISSES = PlaceId.of("r2");
    private static final PlaceId LOGE_3 = PlaceId.of("r3");
    private static final PlaceId REGIE = PlaceId.of("r4");
    private static final PlaceId FOYER = PlaceId.of("r5");

    private final List<LockedDoorPuzzle> puzzles = List.of(
            new LockedDoorPuzzle(
                    "rideau-sabote",
                    "Le rideau saboté",
                    "Entre 21 h 30 et 21 h 45, quelqu'un a coupé la corde du rideau de scène. "
                            + "Gabriel, le régisseur, affirme que la porte entre les coulisses et la scène "
                            + "était fermée à clé pendant tout ce temps. Qui pouvait atteindre la scène sans clé ?",
                    "21 h 30 – 21 h 45",
                    SCENE,
                    Set.of(new DoorwayRef(COULISSES, SCENE)),
                    List.of(
                            new SuspectPosition("s1", "Éloïse Varenne", LOGE_3),
                            new SuspectPosition("s2", "Gabriel Moreau", REGIE),
                            new SuspectPosition("s3", "Léonard Faye", COULISSES),
                            new SuspectPosition("s4", "Mina Sorel", LOGE_3),
                            new SuspectPosition("s5", "Thomas Rivière", FOYER))),
            new LockedDoorPuzzle(
                    "double-serrure",
                    "La double serrure",
                    "À 22 h 05, les deux portes de la scène sont verrouillées pour la pause : celle des "
                            + "coulisses et celle du foyer. À 22 h 08, la lumière s'éteint et un projecteur "
                            + "est déplacé sur scène. Qui pouvait atteindre la scène sans clé ?",
                    "22 h 05 – 22 h 11",
                    SCENE,
                    Set.of(new DoorwayRef(COULISSES, SCENE), new DoorwayRef(FOYER, SCENE)),
                    List.of(
                            new SuspectPosition("s1", "Éloïse Varenne", LOGE_3),
                            new SuspectPosition("s2", "Gabriel Moreau", REGIE),
                            new SuspectPosition("s3", "Léonard Faye", COULISSES),
                            new SuspectPosition("s4", "Mina Sorel", REGIE),
                            new SuspectPosition("s5", "Thomas Rivière", FOYER))));

    @Override
    public List<LockedDoorPuzzle> findAll() {
        return puzzles;
    }

    @Override
    public Optional<LockedDoorPuzzle> findById(String id) {
        return puzzles.stream().filter(puzzle -> puzzle.id().equals(id)).findFirst();
    }
}
