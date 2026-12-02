package com.joutio.player.application.projection;

import com.joutio.player.application.service.RelationService;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.model.PlayerBlock;
import com.joutio.player.domain.model.PlayerFollow;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read model des relations entre joueurs : une ligne par suivi actif ({@code player_follow}) et par blocage actif
 * ({@code player_block}), clé naturelle, écriture idempotente. Chaque écriture émet les ressources qu'elle change.
 */
@Component
@ProcessingGroup("relation-projection")
public class RelationProjection {

    private final RelationRepositoryPort relations;
    private final RelationService service;

    public RelationProjection(RelationRepositoryPort relations, RelationService service) {
        this.relations = relations;
        this.service = service;
    }

    @EventHandler
    @Transactional
    public void on(PlayerFollowEvent.PlayerFollowedEvent event) {
        relations.saveFollow(new PlayerFollow(event.followerId(), event.followedId(), event.followedAt()));
        followChanged(event);
    }

    @EventHandler
    @Transactional
    public void on(PlayerFollowEvent.PlayerUnfollowedEvent event) {
        relations.deleteFollow(event.followerId(), event.followedId());
        followChanged(event);
    }

    @EventHandler
    @Transactional
    public void on(PlayerBlockEvent.PlayerBlockedEvent event) {
        relations.saveBlock(new PlayerBlock(event.blockerId(), event.blockedId(), event.blockedAt()));
        service.blockChanged(event.blockerId(), event.blockedId());
    }

    @EventHandler
    @Transactional
    public void on(PlayerBlockEvent.PlayerUnblockedEvent event) {
        relations.deleteBlock(event.blockerId(), event.blockedId());
        service.blockChanged(event.blockerId(), event.blockedId());
    }

    private void followChanged(PlayerFollowEvent event) {
        service.followCountsChanged(List.of(event.followerId(), event.followedId()));
        service.relationChanged(event.followerId(), event.followedId());
    }
}
