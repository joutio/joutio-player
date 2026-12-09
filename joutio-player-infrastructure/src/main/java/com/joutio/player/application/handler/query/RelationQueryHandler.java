package com.joutio.player.application.handler.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerPopularity;
import com.joutio.player.domain.query.PlayerTopicFollow;
import com.joutio.player.domain.query.RelationQuery;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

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

    @QueryHandler
    public List<PlayerBlock> handle(RelationQuery.GetBlockedPlayersQuery query) {
        return relations.blockedBy(query.blockerId());
    }

    /** Le blocage est symétrique : les joueurs bloqués par lui et ceux qui le bloquent, sans doublon. */
    @QueryHandler
    public List<PlayerIdentifier> handle(RelationQuery.GetBlockRelationsQuery query) {
        Stream<PlayerIdentifier> blocked = relations.blockedBy(query.playerId()).stream().map(PlayerBlock::blockedId);
        Stream<PlayerIdentifier> blockers = relations.blocking(query.playerId()).stream().map(PlayerBlock::blockerId);
        return Stream.concat(blocked, blockers).distinct().toList();
    }
}
