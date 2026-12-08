package com.joutio.player.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.model.PlayerBlock;
import com.joutio.player.domain.model.PlayerFollow;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.RelationQuery.GetPlayerBlockQuery;
import com.joutio.player.domain.query.RelationQuery.GetPlayerFollowQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/**
 * Read model des suivis ({@code player_follow}) et des blocages ({@code player_block}) : une ligne par paire, gardée
 * après « ne plus suivre » ou un déblocage, écrite puis émise à sa requête en {@link EventEnvelope}.
 */
@Component
@ProcessingGroup("relation-projection")
public class RelationProjection {

    private final RelationRepositoryPort relations;
    private final QueryUpdateEmitter emitter;

    public RelationProjection(RelationRepositoryPort relations, QueryUpdateEmitter emitter) {
        this.relations = relations;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerFollowEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        PlayerFollow follow = PlayerFollow.of(event, sequence);
        relations.saveFollow(follow);
        emitter.emit(GetPlayerFollowQuery.class, query -> query.key().equals(follow.followId()),
                EventEnvelope.of(follow.followId(), sequence, at, event));
    }

    @EventHandler
    @Transactional
    public void on(PlayerBlockEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        PlayerBlock block = PlayerBlock.of(event, sequence);
        relations.saveBlock(block);
        emitter.emit(GetPlayerBlockQuery.class, query -> query.key().equals(block.blockId()),
                EventEnvelope.of(block.blockId(), sequence, at, event));
    }
}
