package fr.miage.plottwist.investigation.domain.model;

import org.jgrapht.Graph;
import org.jgrapht.alg.connectivity.BiconnectivityInspector;
import org.jgrapht.alg.connectivity.ConnectivityInspector;
import org.jgrapht.alg.shortestpath.DijkstraShortestPath;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.MaskSubgraph;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.jgrapht.GraphPath;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Graphe connexe des pièces du manoir : nœuds = pièces, arêtes = passages pondérés par la distance.
 * Domaine pur — aucune dépendance Spring ou JPA.
 */
public class SpatialGraph {

    private final Graph<Place, DefaultWeightedEdge> graph;

    public SpatialGraph() {
        this.graph = new SimpleWeightedGraph<>(DefaultWeightedEdge.class);
    }

    /**
     * Ajoute une pièce au graphe (sans arête).
     *
     * @param place la pièce à ajouter
     * @throws IllegalArgumentException si la pièce est nulle ou déjà présente
     */
    public void addPlace(Place place) {
        if (place == null) {
            throw new IllegalArgumentException("La pièce ne peut pas être nulle.");
        }
        if (graph.vertexSet().stream().anyMatch(existing -> existing.id().equals(place.id()))) {
            throw new IllegalArgumentException("La pièce existe déjà : " + place.id());
        }
        graph.addVertex(place);
    }

    /**
     * Ajoute un passage entre deux pièces avec une distance en mètres.
     *
     * @param from            pièce de départ
     * @param to              pièce d'arrivée
     * @param distanceMetres  distance en mètres (doit être strictement positive)
     * @throws IllegalArgumentException si l'une des pièces est absente du graphe
        * @throws IllegalStateException    si la distance n'est pas finie ou n'est pas strictement positive
     */
    public void addDoorway(Place from, Place to, double distanceMetres) {
        if (!Double.isFinite(distanceMetres) || distanceMetres <= 0) {
            throw new IllegalStateException(
                    "La distance doit être finie et strictement positive, reçu : " + distanceMetres);
        }
        if (!graph.containsVertex(from)) {
            throw new IllegalArgumentException("Pièce source absente du graphe : " + from.id());
        }
        if (!graph.containsVertex(to)) {
            throw new IllegalArgumentException("Pièce destination absente du graphe : " + to.id());
        }
        DefaultWeightedEdge edge = graph.addEdge(from, to);
        if (edge != null) {
            graph.setEdgeWeight(edge, distanceMetres);
        }
    }

    /**
     * Vérifie que le graphe est connexe (toutes les pièces sont accessibles depuis n'importe quelle autre).
     *
     * @return {@code true} si le graphe est connexe (ou vide), {@code false} sinon
     */
    public boolean isConnected() {
        if (graph.vertexSet().isEmpty()) {
            return true;
        }
        return new ConnectivityInspector<>(graph).isConnected();
    }

    /**
     * Retourne les pièces directement adjacentes à la pièce identifiée par {@code id}.
     *
     * @param id identifiant de la pièce centrale
     * @return ensemble des pièces voisines (vide si aucune)
     * @throws IllegalArgumentException si aucune pièce ne correspond à cet identifiant
     */
    public Set<Place> getAdjacentPlaces(PlaceId id) {
        Place place = findOrThrow(id);
        return graph.edgesOf(place).stream()
                .map(edge -> {
                    Place source = graph.getEdgeSource(edge);
                    Place target = graph.getEdgeTarget(edge);
                    return source.equals(place) ? target : source;
                })
                .collect(Collectors.toSet());
    }

    /**
     * Retourne la distance directe entre deux pièces (poids de l'arête).
     *
     * @param a identifiant de la première pièce
     * @param b identifiant de la deuxième pièce
     * @return distance en mètres
     * @throws IllegalArgumentException si l'une des pièces est introuvable ou s'il n'existe pas de passage direct
     */
    public double getDirectDistance(PlaceId a, PlaceId b) {
        Place placeA = findOrThrow(a);
        Place placeB = findOrThrow(b);
        DefaultWeightedEdge edge = graph.getEdge(placeA, placeB);
        if (edge == null) {
            throw new IllegalArgumentException(
                    "Aucun passage direct entre " + a.value() + " et " + b.value());
        }
        return graph.getEdgeWeight(edge);
    }

    /**
     * Calcule le trajet de distance minimale entre deux pièces.
     *
     * @return le trajet et sa distance, ou une valeur vide si les pièces ne sont pas reliées
     * @throws IllegalArgumentException si l'une des pièces est absente du graphe
     */
    public Optional<SpatialRoute> findShortestRoute(PlaceId from, PlaceId to) {
        Place source = findOrThrow(from);
        Place target = findOrThrow(to);
        GraphPath<Place, DefaultWeightedEdge> path =
                new DijkstraShortestPath<>(graph).getPath(source, target);
        if (path == null) {
            return Optional.empty();
        }
        return Optional.of(new SpatialRoute(path.getVertexList(), path.getWeight()));
    }

    /**
     * Indique si une pièce portant cet identifiant appartient au graphe.
     */
    public boolean containsPlace(PlaceId id) {
        return graph.vertexSet().stream().anyMatch(place -> place.id().equals(id));
    }

    /**
     * Retourne toutes les pièces du graphe.
     */
    public Set<Place> getAllPlaces() {
        return Set.copyOf(graph.vertexSet());
    }

    /**
     * Retourne le nombre de pièces dans le graphe.
     */
    public int placeCount() {
        return graph.vertexSet().size();
    }

    // -------------------------------------------------------------------------
    // Portes verrouillées et passages critiques (F2 · « La porte verrouillée »)
    // -------------------------------------------------------------------------

    /**
     * Retourne tous les passages du plan.
     */
    public Set<DoorwayRef> getAllDoorways() {
        return graph.edgeSet().stream()
                .map(this::toRef)
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Indique si un passage direct relie les deux pièces de {@code doorway}.
     */
    public boolean containsDoorway(DoorwayRef doorway) {
        if (!containsPlace(doorway.first()) || !containsPlace(doorway.second())) {
            return false;
        }
        return graph.getEdge(findOrThrow(doorway.first()), findOrThrow(doorway.second())) != null;
    }

    /**
     * Analyse ce qui reste accessible depuis une pièce quand des passages sont fermés à clé.
     *
     * <p>Le plan est vu à travers un masque qui cache les passages fermés, sans copier le graphe.
     * Les pièces atteignables forment la composante connexe de {@code from} dans ce plan masqué.
     * Les passages critiques sont les ponts de ce même plan : fermer l'un d'eux en plus
     * isolerait au moins une pièce.</p>
     *
     * @param from           pièce de départ
     * @param closedDoorways passages fermés (peut être vide)
     * @return le rapport d'accessibilité
     * @throws IllegalArgumentException si la pièce de départ ou l'un des passages n'existe pas dans le plan
     */
    public AccessibilityReport analyzeAccessibility(PlaceId from, Set<DoorwayRef> closedDoorways) {
        Place start = findOrThrow(from);
        Set<DefaultWeightedEdge> closedEdges = closedDoorways.stream()
                .map(this::edgeOrThrow)
                .collect(Collectors.toSet());

        Graph<Place, DefaultWeightedEdge> openPlan =
                new MaskSubgraph<>(graph, place -> false, closedEdges::contains);

        Set<PlaceId> reachable = new ConnectivityInspector<>(openPlan).connectedSetOf(start).stream()
                .map(Place::id)
                .collect(Collectors.toSet());
        Set<PlaceId> unreachable = graph.vertexSet().stream()
                .map(Place::id)
                .filter(id -> !reachable.contains(id))
                .collect(Collectors.toSet());
        Set<DoorwayRef> critical = new BiconnectivityInspector<>(openPlan).getBridges().stream()
                .map(this::toRef)
                .collect(Collectors.toSet());

        return new AccessibilityReport(from, closedDoorways, reachable, unreachable, critical);
    }

    /**
     * Retourne les passages critiques du plan complet : ceux dont la fermeture, à elle seule,
     * couperait le plan en deux (ponts du graphe).
     */
    public Set<DoorwayRef> getCriticalDoorways() {
        return new BiconnectivityInspector<>(graph).getBridges().stream()
                .map(this::toRef)
                .collect(Collectors.toUnmodifiableSet());
    }

    // -------------------------------------------------------------------------
    // Méthodes internes
    // -------------------------------------------------------------------------

    private DoorwayRef toRef(DefaultWeightedEdge edge) {
        return new DoorwayRef(graph.getEdgeSource(edge).id(), graph.getEdgeTarget(edge).id());
    }

    private DefaultWeightedEdge edgeOrThrow(DoorwayRef doorway) {
        DefaultWeightedEdge edge = graph.getEdge(findOrThrow(doorway.first()), findOrThrow(doorway.second()));
        if (edge == null) {
            throw new IllegalArgumentException("Aucun passage direct entre "
                    + doorway.first().value() + " et " + doorway.second().value());
        }
        return edge;
    }

    private Place findOrThrow(PlaceId id) {
        return graph.vertexSet().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Pièce introuvable dans le graphe : " + id.value()));
    }
}
