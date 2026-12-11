package fr.miage.plottwist.investigation.application.port.in;

import fr.miage.plottwist.investigation.domain.model.ConfrontationEvent;
import fr.miage.plottwist.investigation.domain.model.ConfrontationSecretType;
import fr.miage.plottwist.investigation.domain.model.ConfrontationState;
import fr.miage.plottwist.investigation.domain.model.EvidenceAssessment;
import fr.miage.plottwist.investigation.domain.model.TraceType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface F8UseCases {
    List<SuspectView> findSuspects();

    List<TraceView> findTraces();

    ConfrontationResponse confront(String suspectId, UUID traceId);

    ResetView reset();

    record SuspectView(
            String id,
            String name,
            ConfrontationState state,
            BigDecimal composure,
            BigDecimal initialComposure,
            String activeVersionId,
            String lastVersionId,
            List<DeclarationView> activeVersion,
            List<DeclarationView> lastVersion,
            boolean versionsExhausted,
            List<String> usedTraceIds,
            SecretView revealedSecret,
            String nextParticipantId,
            String nextParticipantName,
            List<JournalEntryView> journal) {}

    record DeclarationView(
            String placeId,
            String placeName,
            String startTime,
            String endTime,
            boolean contradicted) {}

    record TraceView(
            UUID id,
            String subjectSuspectId,
            TraceType type,
            Instant timestamp,
            String source,
            String linkedFact,
            String locationId,
            String locationName) {}

    record SecretView(
            ConfrontationSecretType type,
            String title,
            String description,
            boolean provisional,
            List<String> participants,
            boolean innocentOfMurder) {}

    record ConfrontationResponse(
            String suspectId,
            ConfrontationState state,
            BigDecimal composure,
            String reply,
            String activeVersionId,
            String lastVersionId,
            List<DeclarationView> activeVersion,
            List<DeclarationView> lastVersion,
            boolean versionsExhausted,
            EvidenceAssessment assessment,
            List<ConfrontationEvent> events,
            SecretView revealedSecret,
            String nextParticipantId,
            String nextParticipantName,
            int playerScoreChange) {}

    record JournalEntryView(
            long sequence,
            String traceId,
            String traceSource,
            TraceType traceType,
            Instant traceTimestamp,
            String suspectId,
            String suspectName,
            EvidenceAssessment assessment,
            String reply,
            ConfrontationState state,
            BigDecimal composureBefore,
            BigDecimal composureAfter,
            BigDecimal composureChange) {}

    record ResetView(boolean reset, int suspectCount) {}
}
