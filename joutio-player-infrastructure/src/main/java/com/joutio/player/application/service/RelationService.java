package com.joutio.player.application.service;

import com.joutio.player.domain.model.FollowCountsResponse;
import com.joutio.player.domain.model.RelationResponse;
import com.joutio.player.domain.port.out.LiveVersionPort;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.domain.query.RelationQuery.GetFollowCountsQuery;
import com.joutio.player.domain.query.RelationQuery.GetRelationQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 * Les ressources {@code relation} (clé {@code lecteur:cible}) et {@code follow-counts}. Les méthodes {@code *Changed}
 * s'appellent dans le handler qui vient d'écrire : la version ({@code live_version}) est incrémentée dans la même
 * transaction, puis la valeur entière est relue et émise au commit.
 */
@Service
public class RelationService {

    static final String RELATION = "relation";
    static final String FOLLOW_COUNTS = "follow-counts";

    private final RelationRepositoryPort relations;
    private final LiveVersionPort versions;
    private final QueryUpdateEmitter emitter;

    public RelationService(RelationRepositoryPort relations, LiveVersionPort versions, QueryUpdateEmitter emitter) {
        this.relations = relations;
        this.versions = versions;
        this.emitter = emitter;
    }

    public RelationResponse relation(String viewerId, String targetId) {
        return relation(viewerId, targetId,
                versions.current(RELATION, GetRelationQuery.key(viewerId, targetId)));
    }

    public FollowCountsResponse followCounts(String userId) {
        return followCounts(userId, versions.current(FOLLOW_COUNTS, userId));
    }

    /** La relation de {@code viewerId} vers {@code targetId} a changé : émise à son lecteur. */
    public void relationChanged(String viewerId, String targetId) {
        String key = GetRelationQuery.key(viewerId, targetId);
        long version = versions.increment(RELATION, key);
        emitter.emit(GetRelationQuery.class, query -> query.key().equals(key), relation(viewerId, targetId, version));
    }

    /** Un blocage change la relation dans les deux sens ({@code blocked} d'un côté, {@code blockedBy} de l'autre). */
    public void blockChanged(String blockerId, String blockedId) {
        relationChanged(blockerId, blockedId);
        relationChanged(blockedId, blockerId);
    }

    public void followCountsChanged(Collection<String> userIds) {
        userIds.stream().distinct().forEach(userId -> {
            long version = versions.increment(FOLLOW_COUNTS, userId);
            emitter.emit(GetFollowCountsQuery.class, query -> query.userId().equals(userId),
                    followCounts(userId, version));
        });
    }

    private RelationResponse relation(String viewerId, String targetId, long version) {
        return new RelationResponse(viewerId, targetId, relations.following(viewerId, targetId),
                relations.blocked(viewerId, targetId), relations.blocked(targetId, viewerId), version);
    }

    private FollowCountsResponse followCounts(String userId, long version) {
        return new FollowCountsResponse(userId, relations.countFollowing(userId), relations.countFollowers(userId),
                version);
    }
}
