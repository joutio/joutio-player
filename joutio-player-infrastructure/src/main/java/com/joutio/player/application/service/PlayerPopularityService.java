package com.joutio.player.application.service;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.domain.query.PlayerPopularity;
import com.joutio.player.domain.query.RelationQuery.GetPlayerPopularityQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.jmolecules.ddd.annotation.Service;
import org.springframework.stereotype.Component;

import java.util.function.UnaryOperator;

/**
 * La popularité des joueurs, comptée depuis les suivis : chaque changement écrit la ligne (sa version avance) et
 * la pousse à {@link GetPlayerPopularityQuery}.
 */
@Service
@Component
public class PlayerPopularityService {

    private final PlayerPopularityRepositoryPort popularities;
    private final QueryUpdateEmitter emitter;

    public PlayerPopularityService(PlayerPopularityRepositoryPort popularities, QueryUpdateEmitter emitter) {
        this.popularities = popularities;
        this.emitter = emitter;
    }

    public void followed(PlayerIdentifier followerId, PlayerIdentifier followedId) {
        change(followedId, popularity -> popularity.withFollowers(1));
        change(followerId, popularity -> popularity.withFollowing(1));
    }

    public void unfollowed(PlayerIdentifier followerId, PlayerIdentifier followedId) {
        followerLost(followedId);
        followingLost(followerId);
    }

    public void followerLost(PlayerIdentifier playerId) {
        change(playerId, popularity -> popularity.withFollowers(-1));
    }

    public void followingLost(PlayerIdentifier playerId) {
        change(playerId, popularity -> popularity.withFollowing(-1));
    }

    public void reset() {
        popularities.deleteAll();
    }

    private void change(PlayerIdentifier playerId, UnaryOperator<PlayerPopularity> change) {
        PlayerPopularity current = popularities.find(playerId).orElseGet(() -> PlayerPopularity.none(playerId));
        PlayerPopularity saved = popularities.save(change.apply(current));
        emitter.emit(GetPlayerPopularityQuery.class, query -> query.playerId().equals(playerId), saved);
    }
}
