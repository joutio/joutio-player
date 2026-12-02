package com.joutio.player.application.handler.query;

import com.joutio.player.application.service.RelationService;
import com.joutio.player.domain.model.FollowCountsResponse;
import com.joutio.player.domain.model.FollowPage;
import com.joutio.player.domain.model.PlayerBlock;
import com.joutio.player.domain.model.RelationResponse;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.RelationQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/** Suivis et blocages ; les changements des ressources viennent de {@link RelationService}. */
@Component
public class RelationQueryHandler {

    private final RelationService service;
    private final RelationRepositoryPort relations;

    public RelationQueryHandler(RelationService service, RelationRepositoryPort relations) {
        this.service = service;
        this.relations = relations;
    }

    @QueryHandler
    public RelationResponse handle(RelationQuery.GetRelationQuery query) {
        return service.relation(query.viewerId(), query.targetId());
    }

    @QueryHandler
    public FollowCountsResponse handle(RelationQuery.GetFollowCountsQuery query) {
        return service.followCounts(query.userId());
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
