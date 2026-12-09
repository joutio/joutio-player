package com.joutio.player.domain.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * La popularité d'un joueur ({@code GetPlayerPopularityQuery}) : ses abonnés et ses abonnements, comptés par la
 * projection des suivis. Aucun agrégat : la version est celle de la ligne.
 *
 * @param followers joueurs qui le suivent
 * @param following joueurs qu'il suit
 * @param version   version de la ligne, incrémentée à chaque changement
 */
@QueryModel
public record PlayerPopularity(PlayerIdentifier playerId, int followers, int following, long version) {

    public static PlayerPopularity none(PlayerIdentifier playerId) {
        return new PlayerPopularity(playerId, 0, 0, -1);
    }

    public PlayerPopularity withFollowers(int delta) {
        return new PlayerPopularity(playerId, Math.max(0, followers + delta), following, version);
    }

    public PlayerPopularity withFollowing(int delta) {
        return new PlayerPopularity(playerId, followers, Math.max(0, following + delta), version);
    }
}
