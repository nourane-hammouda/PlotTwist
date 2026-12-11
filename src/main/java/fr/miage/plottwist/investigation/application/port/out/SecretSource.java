package fr.miage.plottwist.investigation.application.port.out;

import fr.miage.plottwist.investigation.domain.model.ConfrontationSecret;

import java.util.List;

public interface SecretSource {
    List<ConfrontationSecret> findBySeedAndSuspectId(String seed, String suspectId);
}
