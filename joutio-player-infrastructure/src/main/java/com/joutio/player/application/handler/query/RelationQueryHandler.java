package com.joutio.player.application.handler.query;

import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import com.joutio.player.application.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.application.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerPopularity;
import com.joutio.player.domain.query.PlayerTopicFollow;
import com.joutio.player.domain.query.RelationQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;

/** Suivis de joueurs et de sujets, blocages et popularité : les records construits par la projection des relations. */
@Component
public class RelationQueryHandler {

    private static final int FOLLOWED_TOPICS_LIMIT = 1_000;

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
    public @Nullable PlayerTopicFollow handle(RelationQuery.GetPlayerTopicFollowQuery query) {
        return relations.findTopicFollow(query.playerId(), query.topicId()).orElse(null);
    }

    @QueryHandler
    public PlayerPopularity handle(RelationQuery.GetPlayerPopularityQuery query) {
        return popularities.find(query.playerId()).orElseGet(() -> PlayerPopularity.none(query.playerId()));
    }

    @QueryHandler
    public SearchResponse<PlayerFollow> handle(RelationQuery.GetFollowsQuery query) {
        return relations.searchFollows(query.request());
    }

    @QueryHandler
    public List<PlayerTopicFollow> handle(RelationQuery.GetFollowedTopicsQuery query) {
        return relations.followedTopics(query.playerId(), FOLLOWED_TOPICS_LIMIT);
    }

    /** Veille : aucune valeur initiale, seuls les changements suivants sont poussés. */
    @QueryHandler
    public @Nullable PlayerTopicFollow handle(RelationQuery.WatchFollowedTopicsQuery query) {
        return null;
    }

    /** Veille : aucune valeur initiale, seuls les changements suivants sont poussés. */
    @QueryHandler
    public @Nullable PlayerFollow handle(RelationQuery.WatchFollowsQuery query) {
        return null;
    }

    /** Veille : aucune valeur initiale, seuls les changements suivants sont poussés. */
    @QueryHandler
    public @Nullable PlayerBlock handle(RelationQuery.WatchBlocksQuery query) {
        return null;
    }

    @QueryHandler
    public SearchResponse<PlayerBlock> handle(RelationQuery.GetBlocksQuery query) {
        return relations.searchBlocks(query.request());
    }
}
