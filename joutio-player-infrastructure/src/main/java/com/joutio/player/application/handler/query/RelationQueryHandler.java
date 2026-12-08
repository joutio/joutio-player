package com.joutio.player.application.handler.query;

import com.joutio.player.domain.model.FollowPage;
import com.joutio.player.domain.model.PlayerBlock;
import com.joutio.player.domain.model.PlayerFollow;
import com.joutio.player.domain.model.PlayerPopularity;
import com.joutio.player.domain.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.RelationQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;

/** Suivis, blocages et popularité : les records tels qu'ils sont stockés, leurs événements émis par les projections. */
@Component
public class RelationQueryHandler {

    private final RelationRepositoryPort relations;
    private final PlayerPopularityRepositoryPort popularities;

    public RelationQueryHandler(RelationRepositoryPort relations, PlayerPopularityRepositoryPort popularities) {
        this.relations = relations;
        this.popularities = popularities;
    }

    @QueryHandler
    public @Nullable PlayerFollow handle(RelationQuery.GetPlayerFollowQuery query) {
        return relations.findFollow(query.followerId(), query.followedId()).orElse(null);
    }

    @QueryHandler
    public @Nullable PlayerBlock handle(RelationQuery.GetPlayerBlockQuery query) {
        return relations.findBlock(query.blockerId(), query.blockedId()).orElse(null);
    }

    @QueryHandler
    public @Nullable PlayerPopularity handle(RelationQuery.GetPlayerPopularityQuery query) {
        return popularities.find(query.userId()).orElse(null);
    }

    @QueryHandler
    public FollowPage handle(RelationQuery.GetFollowsQuery query) {
        return relations.follows(query.userId(), query.direction(), query.page(), query.size());
    }

    @QueryHandler
    public List<PlayerBlock> handle(RelationQuery.GetBlockedPlayersQuery query) {
        return relations.blockedBy(query.userId());
    }

    @QueryHandler
    public List<String> handle(RelationQuery.GetBlockRelationsQuery query) {
        return relations.blockRelations(query.userId());
    }
}
