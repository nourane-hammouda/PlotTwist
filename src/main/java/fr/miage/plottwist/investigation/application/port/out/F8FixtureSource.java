package fr.miage.plottwist.investigation.application.port.out;

import fr.miage.plottwist.investigation.domain.model.ConfrontationProfile;
import fr.miage.plottwist.investigation.domain.model.ConfrontationTrace;
import java.util.List;

public interface F8FixtureSource {
    List<ConfrontationProfile> findProfilesBySeed(String seed);

    List<ConfrontationTrace> findTracesBySeed(String seed);

    String findLocationNameBySeedAndId(String seed, String locationId);
}
