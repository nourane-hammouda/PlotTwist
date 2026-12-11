package fr.miage.plottwist.investigation.application.port.out;

import fr.miage.plottwist.investigation.domain.model.Claim;
import java.util.List;

public interface ClaimSource {

    List<Claim> findBySeed(String seed);
}    





