package com.joutio.player.application.port.out;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerLocker;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.Optional;

/** Read model du casier ({@code player_locker}). */
@SecondaryPort
public interface PlayerLockerRepositoryPort {

    void save(PlayerLocker locker);

    Optional<PlayerLocker> find(PlayerIdentifier playerId);

    void delete(PlayerIdentifier playerId);
}
