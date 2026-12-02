package fr.miage.plottwist.investigation.domain.algo;

import fr.miage.plottwist.investigation.domain.model.LieMotif;
import fr.miage.plottwist.investigation.domain.model.SecondaryPlot;
import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.SuspectProfile;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public class SecondaryPlotGenerator {

    public List<SecondaryPlot> generate(
            String seed,
            List<SuspectProfile> profiles,
            List<SubjectiveEvent> events) {
        Objects.requireNonNull(seed, "seed is required");
        Objects.requireNonNull(profiles, "profiles are required");
        Objects.requireNonNull(events, "events are required");
        if (seed.isBlank() || seed.length() > 16) {
            throw new IllegalArgumentException("seed must be non-blank and at most 16 characters");
        }
        if (profiles.stream().anyMatch(profile -> !seed.equals(profile.seed()))) {
            throw new IllegalArgumentException("All suspect profiles must belong to the requested seed");
        }
        if (events.stream().anyMatch(event -> !seed.equals(event.seed()))) {
            throw new IllegalArgumentException("All subjective events must belong to the requested seed");
        }
        if (profiles.size() < 2) {
            return List.of();
        }

        Map<UUID, Set<UUID>> adjacency = buildAdjacency(profiles, events);
        List<SuspectProfile> ordered = new ArrayList<>(profiles);
        ordered.sort(Comparator.comparing(SuspectProfile::name).thenComparing(SuspectProfile::id));
        if (ordered.stream().map(SuspectProfile::id).distinct().count() != ordered.size()) {
            throw new IllegalArgumentException("Suspect profiles must have unique identifiers");
        }

        List<SecondaryPlot> plots = new ArrayList<>();
        List<List<UUID>> theftPairs = ordered.size() >= 4
                ? List.of(
                        List.of(ordered.getFirst().id(), ordered.getLast().id()),
                        List.of(ordered.get(1).id(), ordered.get(ordered.size() - 2).id()))
                : List.of(List.of(ordered.getFirst().id(), ordered.getLast().id()));

        int theftIndex = 0;
        for (List<UUID> pair : theftPairs) {
            UUID initiator = pair.getFirst();
            UUID target = pair.getLast();
            List<UUID> path = shortestPath(initiator, target, adjacency);
            if (path.size() < 2) {
                continue;
            }
            int currentIndex = theftIndex++;
            plots.add(new SecondaryPlot(
                    UUID.nameUUIDFromBytes((seed + ":THEFT:" + currentIndex)
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                    seed,
                    LieMotif.THEFT,
                    initiator,
                    target,
                    currentIndex == 1 ? "Le vol du badge" : "La bijouterie disparue",
                    currentIndex == 1
                            ? "Un badge a été dérobé et le mensonge dissimule le passage des suspects."
                            : "Un bijou précieux manque et la déclaration protège son véritable détenteur.",
                    path));
        }

        List<List<UUID>> blackmailPairs = ordered.size() >= 4
                ? List.of(
                        List.of(ordered.get(0).id(), ordered.get(2).id()),
                        List.of(ordered.get(1).id(), ordered.get(ordered.size() - 1).id()))
                : List.of(List.of(ordered.getFirst().id(), ordered.getLast().id()));

        int blackmailIndex = 0;
        for (List<UUID> pair : blackmailPairs) {
            UUID initiator = pair.getFirst();
            UUID target = pair.getLast();
            List<UUID> path = shortestPath(initiator, target, adjacency);
            if (path.size() < 2) {
                continue;
            }
            int currentIndex = blackmailIndex++;
            plots.add(new SecondaryPlot(
                    UUID.nameUUIDFromBytes((seed + ":BLACKMAIL:" + currentIndex)
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                    seed,
                    LieMotif.BLACKMAIL,
                    initiator,
                    target,
                    currentIndex == 1 ? "La menace de Mina" : "Le secret familial",
                    currentIndex == 1
                            ? "Une menace fait pression sur le témoin pour qu'il garde le silence."
                            : "Un secret personnel est utilisé pour contrôler les déclarations d'un autre suspect.",
                    path));
        }
        return List.copyOf(plots);
    }

    public Map<UUID, Set<UUID>> buildAdjacency(
            List<SuspectProfile> profiles,
            List<SubjectiveEvent> events) {
        Objects.requireNonNull(profiles, "profiles are required");
        Objects.requireNonNull(events, "events are required");
        Map<UUID, Set<UUID>> adjacency = new HashMap<>();
        profiles.forEach(profile -> adjacency.put(profile.id(), new HashSet<>()));

        for (SubjectiveEvent event : events) {
            List<UUID> participants = event.participants();
            for (int i = 0; i < participants.size(); i++) {
                UUID first = participants.get(i);
                if (!adjacency.containsKey(first)) {
                    continue;
                }
                for (int j = i + 1; j < participants.size(); j++) {
                    UUID second = participants.get(j);
                    if (!adjacency.containsKey(second)) {
                        continue;
                    }
                    adjacency.get(first).add(second);
                    adjacency.get(second).add(first);
                }
            }
        }
        return adjacency;
    }

    public List<UUID> shortestPath(
            UUID source,
            UUID target,
            Map<UUID, Set<UUID>> adjacency) {
        Objects.requireNonNull(adjacency, "adjacency is required");
        if (!adjacency.containsKey(source) || !adjacency.containsKey(target)) {
            return List.of();
        }
        if (source.equals(target)) {
            return List.of(source);
        }

        Queue<UUID> queue = new ArrayDeque<>();
        Map<UUID, UUID> predecessor = new HashMap<>();
        Set<UUID> visited = new HashSet<>();
        queue.add(source);
        visited.add(source);

        while (!queue.isEmpty()) {
            UUID current = queue.remove();
            List<UUID> neighbors = new ArrayList<>(adjacency.getOrDefault(current, Set.of()));
            neighbors.sort(Comparator.comparing(UUID::toString));
            for (UUID neighbor : neighbors) {
                if (visited.contains(neighbor)) {
                    continue;
                }
                visited.add(neighbor);
                predecessor.put(neighbor, current);
                if (neighbor.equals(target)) {
                    List<UUID> path = new ArrayList<>();
                    UUID cursor = target;
                    while (cursor != null) {
                        path.addFirst(cursor);
                        cursor = predecessor.get(cursor);
                    }
                    return List.copyOf(path);
                }
                queue.add(neighbor);
            }
        }
        return List.of();
    }
}
