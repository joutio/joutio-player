package com.joutio.player.application.port.out;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerPopularity;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.Optional;

/** Read model de la popularité des joueurs ({@code player_popularity}), versionné par ligne. */
@SecondaryPort
public interface PlayerPopularityRepositoryPort {

    /** Écrit la popularité et la renvoie à sa nouvelle version. */
    PlayerPopularity save(PlayerPopularity popularity);

    Optional<PlayerPopularity> find(PlayerIdentifier playerId);

    void delete(PlayerIdentifier playerId);

    /** Efface toutes les popularités (remise à zéro de la projection des suivis). */
    void deleteAll();
}
