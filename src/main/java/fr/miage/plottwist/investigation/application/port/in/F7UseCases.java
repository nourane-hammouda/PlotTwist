package fr.miage.plottwist.investigation.application.port.in;

import fr.miage.plottwist.investigation.domain.model.Interference;
import java.util.List;

public interface F7UseCases {

    List<Interference> findInterferences(String seed);
}  








