package com.joutio.player.domain.port.out;

import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerPresence;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** Read model de la présence ({@code player_presence}), avec la partie en cours (jamais servie). */
@SecondaryPort
public interface PlayerPresenceRepositoryPort {

    /** Écrit la présence et la partie en cours, {@code null} hors partie. */
    void save(PlayerPresence presence, @Nullable GameIdentifier gameId);

    Optional<PlayerPresence> find(PlayerIdentifier playerId);

    /** Les joueurs dont la partie en cours est {@code gameId}. */
    List<PlayerIdentifier> findPlayersInGame(GameIdentifier gameId);

    void delete(PlayerIdentifier playerId);
}
