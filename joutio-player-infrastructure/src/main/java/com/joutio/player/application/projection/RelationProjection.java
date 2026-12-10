package com.joutio.player.application.projection;

import com.joutio.player.application.service.PlayerPopularityService;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.event.PlayerTopicFollowEvent;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerTopicFollow;
import com.joutio.player.domain.query.RelationQuery.GetPlayerBlockQuery;
import com.joutio.player.domain.query.RelationQuery.GetPlayerFollowQuery;
import com.joutio.player.domain.query.RelationQuery.GetPlayerTopicFollowQuery;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/**
 * Read model des suivis de joueurs et de sujets et des blocages : une ligne par paire, gardée après la fin, écrite
 * puis poussée entière à sa requête. Les suivis de joueurs comptent aussi la popularité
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
    public void on(PlayerFollowEvent event, @SequenceNumber long sequence) {
        PlayerFollow follow = PlayerFollow.of(event, sequence);
        relations.saveFollow(follow);
        if (follow.followed()) {
            popularity.followed(event.followerId(), event.followedId());
        } else {
            popularity.unfollowed(event.followerId(), event.followedId());
        }
        emitter.emit(GetPlayerFollowQuery.class,
                query -> query.followerId().equals(event.followerId()) && query.followedId().equals(event.followedId()),
                follow);
    }

    @EventHandler
    @Transactional
    public void on(PlayerBlockEvent event, @SequenceNumber long sequence) {
        PlayerBlock block = PlayerBlock.of(event, sequence);
        relations.saveBlock(block);
        emitter.emit(GetPlayerBlockQuery.class,
                query -> query.blockerId().equals(event.blockerId()) && query.blockedId().equals(event.blockedId()),
                block);
    }

    @EventHandler
    @Transactional
    public void on(PlayerTopicFollowEvent event, @SequenceNumber long sequence) {
        PlayerTopicFollow topicFollow = PlayerTopicFollow.of(event, sequence);
        relations.saveTopicFollow(topicFollow);
        emitter.emit(GetPlayerTopicFollowQuery.class,
                query -> query.playerId().equals(event.playerId()) && query.topicId().equals(event.topicId()),
                topicFollow);
    }

    @ResetHandler
    @Transactional
    public void reset() {
        relations.deleteAll();
        popularity.reset();
    }
}
