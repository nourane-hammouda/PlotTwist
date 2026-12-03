package fr.miage.plottwist.investigation.domain.model;

import fr.miage.plottwist.investigation.domain.exception.InvalidConfrontationException;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public record ConfrontationProfile(
        String suspectId,
        List<ConfrontationVersion> fallbackVersions,
        BigDecimal initialComposure,
        BigDecimal partialConfessionThreshold,
        Map<TraceType, BigDecimal> traceTypeMultipliers,
        BigDecimal offTopicEffect,
        int offTopicClosureThreshold,
        boolean innocentOfMurder
) {
    public ConfrontationProfile {
        Objects.requireNonNull(suspectId, "suspectId is required");
        Objects.requireNonNull(fallbackVersions, "fallbackVersions are required");
        Objects.requireNonNull(initialComposure, "initialComposure is required");
        Objects.requireNonNull(partialConfessionThreshold, "partialConfessionThreshold is required");
        Objects.requireNonNull(traceTypeMultipliers, "traceTypeMultipliers are required");
        Objects.requireNonNull(offTopicEffect, "offTopicEffect is required");

        if (suspectId.isBlank()) {
            throw new InvalidConfrontationException("suspectId must not be blank");
        }
        fallbackVersions = List.copyOf(fallbackVersions);
        if (fallbackVersions.stream().anyMatch(version -> !version.suspectId().equals(suspectId))) {
            throw new InvalidConfrontationException("fallback versions must belong to the profile suspect");
        }
        Set<String> versionIds = fallbackVersions.stream()
                .map(ConfrontationVersion::id)
                .collect(java.util.stream.Collectors.toSet());
        if (versionIds.size() != fallbackVersions.size()) {
            throw new InvalidConfrontationException("fallback version ids must be unique");
        }

        EnumMap<TraceType, BigDecimal> multipliers = new EnumMap<>(TraceType.class);
        multipliers.putAll(traceTypeMultipliers);
        if (!multipliers.keySet().containsAll(EnumSet.allOf(TraceType.class))) {
            throw new InvalidConfrontationException("a multiplier is required for every trace type");
        }
        if (multipliers.values().stream().anyMatch(value -> value == null || value.signum() <= 0)) {
            throw new InvalidConfrontationException("trace type multipliers must be positive");
        }
        traceTypeMultipliers = Map.copyOf(multipliers);

        if (initialComposure.signum() < 0
                || partialConfessionThreshold.signum() < 0
                || partialConfessionThreshold.compareTo(initialComposure) > 0) {
            throw new InvalidConfrontationException("composure thresholds must be between zero and initial composure");
        }
        if (offTopicEffect.signum() == 0) {
            throw new InvalidConfrontationException("offTopicEffect must cause stress or assurance");
        }
        if (offTopicClosureThreshold < 1) {
            throw new InvalidConfrontationException("offTopicClosureThreshold must be positive");
        }
    }
}
