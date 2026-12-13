package fr.miage.plottwist.investigation.domain.algo;

import fr.miage.plottwist.investigation.domain.model.Confrontation;
import fr.miage.plottwist.investigation.domain.model.Declaration;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;

public final class ConfrontationTimeConverter {
    /** Date de référence utilisée par défaut quand aucune n'est fournie. */
    public static final LocalDate REFERENCE_DATE = Confrontation.DEFAULT_REFERENCE_DATE;
    /** Fuseau utilisé par défaut quand aucun n'est fourni. */
    public static final ZoneId TIME_ZONE = Confrontation.DEFAULT_TIME_ZONE;

    private ConfrontationTimeConverter() {
    }

    public static Instant startInstant(Declaration declaration) {
        return startInstant(declaration, REFERENCE_DATE, TIME_ZONE);
    }

    public static Instant startInstant(Declaration declaration, LocalDate referenceDate, ZoneId timeZone) {
        Objects.requireNonNull(declaration, "declaration is required");
        return startInstant(declaration.startTime(), referenceDate, timeZone);
    }

    public static Instant endInstant(Declaration declaration) {
        return endInstant(declaration, REFERENCE_DATE, TIME_ZONE);
    }

    public static Instant endInstant(Declaration declaration, LocalDate referenceDate, ZoneId timeZone) {
        Objects.requireNonNull(declaration, "declaration is required");
        return endInstant(declaration.startTime(), declaration.endTime(), referenceDate, timeZone);
    }

    public static Instant startInstant(LocalTime startTime) {
        return startInstant(startTime, REFERENCE_DATE, TIME_ZONE);
    }

    public static Instant startInstant(LocalTime startTime, LocalDate referenceDate, ZoneId timeZone) {
        Objects.requireNonNull(startTime, "startTime is required");
        return at(referenceDate, startTime, timeZone);
    }

    public static Instant endInstant(LocalTime startTime, LocalTime endTime) {
        return endInstant(startTime, endTime, REFERENCE_DATE, TIME_ZONE);
    }

    public static Instant endInstant(
            LocalTime startTime,
            LocalTime endTime,
            LocalDate referenceDate,
            ZoneId timeZone) {
        Objects.requireNonNull(startTime, "startTime is required");
        Objects.requireNonNull(endTime, "endTime is required");
        Objects.requireNonNull(referenceDate, "referenceDate is required");
        LocalDate endDate = endTime.isAfter(startTime) ? referenceDate : referenceDate.plusDays(1);
        return at(endDate, endTime, timeZone);
    }

    public static boolean contains(Declaration declaration, Instant instant) {
        return contains(declaration, instant, REFERENCE_DATE, TIME_ZONE);
    }

    public static boolean contains(
            Declaration declaration,
            Instant instant,
            LocalDate referenceDate,
            ZoneId timeZone) {
        Objects.requireNonNull(declaration, "declaration is required");
        Objects.requireNonNull(instant, "instant is required");
        Instant start = startInstant(declaration, referenceDate, timeZone);
        Instant end = endInstant(declaration, referenceDate, timeZone);
        return !instant.isBefore(start) && instant.isBefore(end);
    }

    private static Instant at(LocalDate date, LocalTime time, ZoneId timeZone) {
        Objects.requireNonNull(date, "referenceDate is required");
        Objects.requireNonNull(timeZone, "timeZone is required");
        return date.atTime(time).atZone(timeZone).toInstant();
    }
}
