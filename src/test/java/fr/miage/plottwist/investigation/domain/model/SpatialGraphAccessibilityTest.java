package fr.miage.plottwist.investigation.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("SpatialGraph — portes verrouillées et passages critiques (F2)")
class SpatialGraphAccessibilityTest {

    private static final PlaceId SCENE = PlaceId.of("r1");
    private static final PlaceId COULISSES = PlaceId.of("r2");
    private static final PlaceId LOGE = PlaceId.of("r3");
    private static final PlaceId REGIE = PlaceId.of("r4");
    private static final PlaceId FOYER = PlaceId.of("r5");

    private SpatialGraph theatre;

    /** Plan du Théâtre des Astres après la migration V10. */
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

    @Test
    @DisplayName("Un DoorwayRef ignore l'ordre de ses extrémités")
    void doorwayRefNonOriente() {
        assertThat(DoorwayRef.of("r2", "r1")).isEqualTo(DoorwayRef.of("r1", "r2"));
        assertThat(DoorwayRef.of("r2", "r1").first()).isEqualTo(SCENE);
        assertThat(DoorwayRef.of("r1", "r2").touches(COULISSES)).isTrue();
        assertThat(DoorwayRef.of("r1", "r2").touches(LOGE)).isFalse();
    }

    @Test
    @DisplayName("Un passage ne peut pas relier une pièce à elle-même")
    void doorwayRefBoucleInterdite() {
        assertThatThrownBy(() -> DoorwayRef.of("r1", "R1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Sans porte fermée, toutes les pièces sont atteignables")
    void sansPorteFermee_toutEstAtteignable() {
        AccessibilityReport report = theatre.analyzeAccessibility(REGIE, Set.of());

        assertThat(report.reachable()).containsExactlyInAnyOrder(SCENE, COULISSES, LOGE, REGIE, FOYER);
        assertThat(report.unreachable()).isEmpty();
        assertThat(report.everyPlaceReachable()).isTrue();
    }

    @Test
    @DisplayName("Fermer coulisses–scène coupe le théâtre en deux : {scène, foyer} et le reste")
    void fermerCoulissesScene_couperLeTheatre() {
        AccessibilityReport report = theatre.analyzeAccessibility(SCENE, Set.of(DoorwayRef.of("r2", "r1")));

        assertThat(report.reachable()).containsExactlyInAnyOrder(SCENE, FOYER);
        assertThat(report.unreachable()).containsExactlyInAnyOrder(COULISSES, LOGE, REGIE);
        assertThat(report.canReach(FOYER)).isTrue();
        assertThat(report.canReach(LOGE)).isFalse();
    }

    @Test
    @DisplayName("Fermer un passage d'un cycle ne coupe rien")
    void fermerUnPassageDeCycle_neCoupeRien() {
        AccessibilityReport report = theatre.analyzeAccessibility(LOGE, Set.of(DoorwayRef.of("r2", "r4")));

        assertThat(report.everyPlaceReachable()).isTrue();
    }

    @Test
    @DisplayName("Fermer les deux portes de la scène l'isole complètement")
    void fermerLesDeuxPortes_isoleLaScene() {
        AccessibilityReport report = theatre.analyzeAccessibility(
                SCENE, Set.of(DoorwayRef.of("r1", "r2"), DoorwayRef.of("r1", "r5")));

        assertThat(report.reachable()).containsExactly(SCENE);
        assertThat(report.unreachable()).hasSize(4);
    }

    @Test
    @DisplayName("Les passages critiques du plan complet sont scène–coulisses et scène–foyer")
    void passagesCritiquesDuPlanComplet() {
        assertThat(theatre.getCriticalDoorways())
                .containsExactlyInAnyOrder(DoorwayRef.of("r1", "r2"), DoorwayRef.of("r1", "r5"));
    }

    @Test
    @DisplayName("Fermer un passage du cycle rend critiques les passages restants de ce cycle")
    void fermerUnPassage_rendDautresPassagesCritiques() {
        AccessibilityReport report = theatre.analyzeAccessibility(SCENE, Set.of(DoorwayRef.of("r3", "r4")));

        assertThat(report.criticalDoorways()).containsExactlyInAnyOrder(
                DoorwayRef.of("r1", "r2"), DoorwayRef.of("r1", "r5"),
                DoorwayRef.of("r2", "r3"), DoorwayRef.of("r2", "r4"));
        assertThat(report.criticalDoorways()).doesNotContain(DoorwayRef.of("r3", "r4"));
    }

    @Test
    @DisplayName("L'analyse ne modifie pas le plan")
    void analyseSansEffetDeBord() {
        theatre.analyzeAccessibility(SCENE, Set.of(DoorwayRef.of("r1", "r2"), DoorwayRef.of("r1", "r5")));

        assertThat(theatre.isConnected()).isTrue();
        assertThat(theatre.getAllDoorways()).hasSize(5);
        assertThat(theatre.containsDoorway(DoorwayRef.of("r1", "r2"))).isTrue();
    }

    @Test
    @DisplayName("Fermer un passage qui n'existe pas est refusé")
    void passageInexistant_refuse() {
        assertThatThrownBy(() -> theatre.analyzeAccessibility(SCENE, Set.of(DoorwayRef.of("r1", "r4"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Aucun passage direct");
        assertThat(theatre.containsDoorway(DoorwayRef.of("r1", "r4"))).isFalse();
        assertThat(theatre.containsDoorway(DoorwayRef.of("r1", "cave"))).isFalse();
    }

    @Test
    @DisplayName("Partir d'une pièce inconnue est refusé")
    void pieceInconnue_refusee() {
        assertThatThrownBy(() -> theatre.analyzeAccessibility(PlaceId.of("cave"), Set.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cave");
    }
}
