package fr.miage.plottwist.investigation.domain.algo;

import fr.miage.plottwist.investigation.domain.model.DoorwayRef;
import fr.miage.plottwist.investigation.domain.model.LockedDoorPuzzle;
import fr.miage.plottwist.investigation.domain.model.Place;
import fr.miage.plottwist.investigation.domain.model.PlaceId;
import fr.miage.plottwist.investigation.domain.model.SpatialGraph;
import fr.miage.plottwist.investigation.domain.model.SuspectPosition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("LockedDoorSolver — énigme « La porte verrouillée » (F2)")
class LockedDoorSolverTest {

    private final LockedDoorSolver solver = new LockedDoorSolver();
    private SpatialGraph theatre;

    @BeforeEach
    void setUp() {
        Place scene = Place.of("r1", "La scène", 0, "lieu du drame");
        Place coulisses = Place.of("r2", "Les coulisses", 0, "accès réservé");
        Place loge = Place.of("r3", "La loge 3", 1, "loge des artistes");
        Place regie = Place.of("r4", "La régie", 1, "poste technique");
        Place foyer = Place.of("r5", "Le foyer", 0, "accueil du public");
        theatre = new SpatialGraph();
        for (Place place : new Place[] {scene, coulisses, loge, regie, foyer}) {
            theatre.addPlace(place);
        }
        theatre.addDoorway(scene, coulisses, 5.5);
        theatre.addDoorway(coulisses, loge, 4.0);
        theatre.addDoorway(coulisses, regie, 8.5);
        theatre.addDoorway(loge, regie, 6.0);
        theatre.addDoorway(scene, foyer, 7.0);
    }

    private static List<SuspectPosition> suspects() {
        return List.of(
                new SuspectPosition("s1", "Éloïse Varenne", PlaceId.of("r3")),
                new SuspectPosition("s3", "Léonard Faye", PlaceId.of("r2")),
                new SuspectPosition("s5", "Thomas Rivière", PlaceId.of("r5")));
    }

    private static LockedDoorPuzzle puzzle(Set<DoorwayRef> locked) {
        return new LockedDoorPuzzle("test", "Test", "Récit", "21 h 30 – 21 h 45",
                PlaceId.of("r1"), locked, suspects());
    }

    @Test
    @DisplayName("Porte des coulisses fermée : seul le suspect du foyer peut atteindre la scène")
    void porteDesCoulissesFermee_seulLeFoyer() {
        LockedDoorSolver.Solution solution = solver.solve(theatre, puzzle(Set.of(DoorwayRef.of("r1", "r2"))));

        assertThat(solution.suspectsWhoCouldReach()).containsExactly("s5");
        assertThat(solution.keyRequired()).isFalse();
        assertThat(solution.accessibility().reachable())
                .containsExactlyInAnyOrder(PlaceId.of("r1"), PlaceId.of("r5"));
    }

    @Test
    @DisplayName("Les deux portes fermées : personne n'entre, le coupable avait la clé")
    void deuxPortesFermees_cleObligatoire() {
        LockedDoorSolver.Solution solution = solver.solve(theatre,
                puzzle(Set.of(DoorwayRef.of("r1", "r2"), DoorwayRef.of("r1", "r5"))));

        assertThat(solution.suspectsWhoCouldReach()).isEmpty();
        assertThat(solution.keyRequired()).isTrue();
    }

    @Test
    @DisplayName("Une porte d'un cycle fermée : tout le monde peut encore entrer, dans l'ordre de l'énigme")
    void porteDeCycleFermee_toutLeMonde() {
        LockedDoorSolver.Solution solution = solver.solve(theatre, puzzle(Set.of(DoorwayRef.of("r2", "r4"))));

        assertThat(solution.suspectsWhoCouldReach()).containsExactly("s1", "s3", "s5");
    }

    @Test
    @DisplayName("La bonne réponse est acceptée, quel que soit l'ordre")
    void bonneReponseAcceptee() {
        LockedDoorPuzzle puzzle = puzzle(Set.of(DoorwayRef.of("r2", "r4")));

        assertThat(solver.check(theatre, puzzle, Set.of("s5", "s1", "s3")).correct()).isTrue();
    }

    @Test
    @DisplayName("Une réponse incomplète ou en trop est refusée")
    void reponseIncompleteOuEnTrop_refusee() {
        LockedDoorPuzzle puzzle = puzzle(Set.of(DoorwayRef.of("r1", "r2")));

        assertThat(solver.check(theatre, puzzle, Set.of()).correct()).isFalse();
        assertThat(solver.check(theatre, puzzle, Set.of("s5", "s3")).correct()).isFalse();
        assertThat(solver.check(theatre, puzzle, Set.of("s5")).correct()).isTrue();
    }

    @Test
    @DisplayName("Répondre « personne » est juste quand la clé était nécessaire")
    void personneEstJusteQuandLaCleEtaitNecessaire() {
        LockedDoorPuzzle puzzle = puzzle(Set.of(DoorwayRef.of("r1", "r2"), DoorwayRef.of("r1", "r5")));

        LockedDoorSolver.Verdict verdict = solver.check(theatre, puzzle, Set.of());

        assertThat(verdict.correct()).isTrue();
        assertThat(verdict.solution().keyRequired()).isTrue();
    }

    @Test
    @DisplayName("Une réponse citant un suspect inconnu est refusée")
    void suspectInconnu_refuse() {
        LockedDoorPuzzle puzzle = puzzle(Set.of(DoorwayRef.of("r1", "r2")));

        assertThatThrownBy(() -> solver.check(theatre, puzzle, Set.of("s9")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("s9");
    }

    @Test
    @DisplayName("Une énigme qui verrouille un passage absent du plan est refusée")
    void passageAbsentDuPlan_refuse() {
        assertThatThrownBy(() -> solver.solve(theatre, puzzle(Set.of(DoorwayRef.of("r1", "r4")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("absent du plan");
    }

    @Test
    @DisplayName("Une énigme qui place un suspect hors du plan est refusée")
    void suspectHorsDuPlan_refuse() {
        LockedDoorPuzzle puzzle = new LockedDoorPuzzle("test", "Test", "Récit", "21 h",
                PlaceId.of("r1"), Set.of(DoorwayRef.of("r1", "r2")),
                List.of(new SuspectPosition("s1", "Éloïse Varenne", PlaceId.of("cave"))));

        assertThatThrownBy(() -> solver.solve(theatre, puzzle))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cave");
    }

    @Test
    @DisplayName("Une énigme sans porte fermée ou avec un suspect en double est invalide")
    void enigmeInvalide() {
        assertThatThrownBy(() -> puzzle(Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LockedDoorPuzzle("test", "Test", "Récit", "21 h",
                PlaceId.of("r1"), Set.of(DoorwayRef.of("r1", "r2")),
                List.of(new SuspectPosition("s1", "Éloïse", PlaceId.of("r3")),
                        new SuspectPosition("s1", "Éloïse", PlaceId.of("r2")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("deux fois");
    }
}
