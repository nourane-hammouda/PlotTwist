package fr.miage.plottwist.investigation.application.port.in;

import fr.miage.plottwist.investigation.domain.model.SubjectiveEvent;
import fr.miage.plottwist.investigation.domain.model.SuspectProfile;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface F1UseCases {
    List<SuspectProfile> findProfiles(String seed);

    SuspectProfile findProfile(String seed, UUID id);

    SuspectProfile createProfile(String seed, String name, String role, String biography);

    default SubjectiveEvent createEvent(
            String seed,
            String title,
            String description,
            Instant occurredAt,
            SubjectiveEvent.SubjectType subjectType,
            UUID declaredBy,
            List<UUID> participants) {
        return createEvent(
                seed, title, description, occurredAt, subjectType, declaredBy, participants, null, null);
    }

    SubjectiveEvent createEvent(
            String seed,
            String title,
            String description,
            Instant occurredAt,
            SubjectiveEvent.SubjectType subjectType,
            UUID declaredBy,
            List<UUID> participants,
            String placeId,
            Instant endsAt);

    List<SubjectiveEvent> findEvents(String seed);

    F1GraphSummary graphSummary(String seed);

    record F1GraphSummary(int suspectCount, int eventCount, int relationCount) {}
}
