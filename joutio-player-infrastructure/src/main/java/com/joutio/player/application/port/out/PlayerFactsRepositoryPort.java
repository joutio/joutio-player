package com.joutio.player.application.port.out;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.hexagonal.SecondaryPort;


/** L'écriture des tables {@code cmd_*} de player, seulement par {@code PlayerFactsProjector}. */
@SecondaryPort
public interface PlayerFactsRepositoryPort {

    void saveBlock(PlayerIdentifier blockerId, PlayerIdentifier blockedId);

    void deleteBlock(PlayerIdentifier blockerId, PlayerIdentifier blockedId);

    /** Efface les blocages du joueur et ceux qui le visent. */
    void forget(PlayerIdentifier playerId);
}
