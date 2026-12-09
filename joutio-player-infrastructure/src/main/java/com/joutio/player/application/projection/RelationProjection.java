package com.joutio.player.application.projection;

import com.joutio.player.application.service.PlayerPopularityService;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.event.PlayerTopicFollowEvent;
import com.joutio.player.domain.identifier.PlayerBlockIdentifier;
import com.joutio.player.domain.identifier.PlayerFollowIdentifier;
import com.joutio.player.domain.identifier.PlayerTopicFollowIdentifier;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerTopicFollow;
import com.joutio.player.domain.query.RelationQuery.GetPlayerBlockQuery;
import com.joutio.player.domain.query.RelationQuery.GetPlayerFollowQuery;
import com.joutio.player.domain.query.RelationQuery.GetPlayerTopicFollowQuery;
import org.axonframework.eventhandling.ResetHandler;
import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model des suivis de joueurs et de sujets et des blocages : une ligne par paire, gardée après la fin, écrite
 * puis émise à sa requête en {@link EventEnvelope}. Les suivis de joueurs comptent aussi la popularité
 * ({@link PlayerPopularityService}) : une remise à zéro efface les deux avant de rejouer.
 */
@Component
@ProcessingGroup("relation-projection")
public class RelationProjection {

    private final RelationRepositoryPort relations;
    private final PlayerPopularityService popularity;
    private final QueryUpdateEmitter emitter;

    public RelationProjection(RelationRepositoryPort relations,
                              PlayerPopularityService popularity,
                              QueryUpdateEmitter emitter) {
        this.relations = relations;
        this.popularity = popularity;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerFollowEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        PlayerFollow follow = PlayerFollow.of(event, sequence);
        relations.saveFollow(follow);
        if (follow.followed()) {
            popularity.followed(event.followerId(), event.followedId(), at);
        } else {
            popularity.unfollowed(event.followerId(), event.followedId(), at);
        }
        String followId = PlayerFollowIdentifier.between(event.followerId(), event.followedId()).value();
        EventEnvelope envelope = EventEnvelope.of(followId, sequence, at, event);
        emitter.emit(GetPlayerFollowQuery.class,
                query -> query.followerId().equals(event.followerId()) && query.followedId().equals(event.followedId()),
                envelope);
    }

    @EventHandler
    @Transactional
    public void on(PlayerBlockEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        relations.saveBlock(PlayerBlock.of(event, sequence));
        String blockId = PlayerBlockIdentifier.between(event.blockerId(), event.blockedId()).value();
        EventEnvelope envelope = EventEnvelope.of(blockId, sequence, at, event);
        emitter.emit(GetPlayerBlockQuery.class,
                query -> query.blockerId().equals(event.blockerId()) && query.blockedId().equals(event.blockedId()),
                envelope);
    }

    @EventHandler
    @Transactional
    public void on(PlayerTopicFollowEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        relations.saveTopicFollow(PlayerTopicFollow.of(event, sequence));
        String topicFollowId = PlayerTopicFollowIdentifier.between(event.playerId(), event.topicId()).value();
        EventEnvelope envelope = EventEnvelope.of(topicFollowId, sequence, at, event);
        emitter.emit(GetPlayerTopicFollowQuery.class,
                query -> query.playerId().equals(event.playerId()) && query.topicId().equals(event.topicId()),
                envelope);
    }

    @ResetHandler
    @Transactional
    public void reset() {
        relations.deleteAll();
        popularity.reset();
    }
}
