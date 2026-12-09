package com.joutio.player.application.service;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.domain.query.PlayerPopularity;
import com.joutio.player.domain.query.PlayerPopularityEvent.PlayerPopularityUpdatedEvent;
import com.joutio.player.domain.query.RelationQuery.GetPlayerPopularityQuery;
import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.jmolecules.ddd.annotation.Service;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.function.UnaryOperator;

/**
 * La popularité des joueurs, comptée depuis les suivis : chaque changement écrit la ligne (sa version avance) et
 * l'émet à {@link GetPlayerPopularityQuery} en {@link EventEnvelope}.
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

    public void followed(PlayerIdentifier followerId, PlayerIdentifier followedId, Instant at) {
        change(followedId, popularity -> popularity.withFollowers(1), at);
        change(followerId, popularity -> popularity.withFollowing(1), at);
    }

    public void unfollowed(PlayerIdentifier followerId, PlayerIdentifier followedId, Instant at) {
        followerLost(followedId, at);
        followingLost(followerId, at);
    }

    public void followerLost(PlayerIdentifier playerId, Instant at) {
        change(playerId, popularity -> popularity.withFollowers(-1), at);
    }

    public void followingLost(PlayerIdentifier playerId, Instant at) {
        change(playerId, popularity -> popularity.withFollowing(-1), at);
    }

    public void reset() {
        popularities.deleteAll();
    }

    private void change(PlayerIdentifier playerId, UnaryOperator<PlayerPopularity> change, Instant at) {
        PlayerPopularity current = popularities.find(playerId).orElseGet(() -> PlayerPopularity.none(playerId));
        PlayerPopularity saved = popularities.save(change.apply(current));
        EventEnvelope envelope = EventEnvelope.of(
                playerId.value(),
                saved.version(),
                at,
                PlayerPopularityUpdatedEvent.of(saved));
        emitter.emit(GetPlayerPopularityQuery.class, query -> query.playerId().equals(playerId), envelope);
    }
}
