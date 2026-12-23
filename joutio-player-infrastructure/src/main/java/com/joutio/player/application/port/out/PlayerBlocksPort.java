package com.joutio.player.application.port.out;

import com.joutio.microservice.core.application.port.AggregatePort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/**
 * Les blocages entre joueurs, lus dans la mini-projection côté commande {@code cmd_block} (groupe
 * {@code player-command-rights}). Aucune règle ici, l'agrégat juge.
 */
@SecondaryPort
@AggregatePort
public interface PlayerBlocksPort {

    /** Vrai si {@code blockerId} bloque {@code blockedId}. */
    boolean blocks(PlayerIdentifier blockerId, PlayerIdentifier blockedId);
}
