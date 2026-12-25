package fr.miage.plottwist.investigation.application.port.out;

import fr.miage.plottwist.investigation.domain.model.LockedDoorPuzzle;

import java.util.List;
import java.util.Optional;

/**
 * Port sortant : source des énigmes « La porte verrouillée ».
 */
public interface LockedDoorPuzzleSource {

    List<LockedDoorPuzzle> findAll();

    Optional<LockedDoorPuzzle> findById(String id);
}
