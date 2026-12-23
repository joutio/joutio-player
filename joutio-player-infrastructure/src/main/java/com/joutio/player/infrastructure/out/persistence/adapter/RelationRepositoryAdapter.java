package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.microservice.core.domain.model.search.FilterOperator;
import com.joutio.microservice.core.domain.model.search.SortDirection;
import com.joutio.microservice.core.infrastructure.adapter.AnnotationSearchableEntity;
import com.joutio.microservice.core.infrastructure.adapter.JpaSearchAdapter;
import com.joutio.microservice.core.infrastructure.in.api.request.FilterRequest;
import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;
import com.joutio.microservice.core.infrastructure.in.api.request.SortRequest;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import com.joutio.player.application.port.out.RelationRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerTopicFollow;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockKey;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowKey;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerTopicFollowJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerTopicFollowKey;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerBlockJpaRepository;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerFollowJpaRepository;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerTopicFollowJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@SecondaryAdapter
public class RelationRepositoryAdapter implements RelationRepositoryPort {

    private static final FilterRequest ONLY_CURRENT_FOLLOWS =
            new FilterRequest("followed", FilterOperator.EQUALS, true, null, null);
    private static final FilterRequest ONLY_CURRENT_BLOCKS =
            new FilterRequest("blocked", FilterOperator.EQUALS, true, null, null);
    private static final SortRequest MOST_RECENT_FIRST = new SortRequest("changedAt", SortDirection.DESC);

    private final PlayerFollowJpaRepository follows;
    private final PlayerBlockJpaRepository blocks;
    private final PlayerTopicFollowJpaRepository topicFollows;
    private final JpaSearchAdapter<PlayerFollowJpaEntity> followCatalog;
    private final JpaSearchAdapter<PlayerBlockJpaEntity> blockCatalog;

    public RelationRepositoryAdapter(PlayerFollowJpaRepository follows,
                                     PlayerBlockJpaRepository blocks,
                                     PlayerTopicFollowJpaRepository topicFollows) {
        this.follows = follows;
        this.blocks = blocks;
        this.topicFollows = topicFollows;
        this.followCatalog = new JpaSearchAdapter<>(follows, new AnnotationSearchableEntity(PlayerFollowJpaEntity.class),
                List.of(MOST_RECENT_FIRST));
        this.blockCatalog = new JpaSearchAdapter<>(blocks, new AnnotationSearchableEntity(PlayerBlockJpaEntity.class),
                List.of(MOST_RECENT_FIRST));
    }

    @Override
    @Transactional
    public void saveFollow(PlayerFollow follow) {
        PlayerFollowJpaEntity entity = new PlayerFollowJpaEntity();
        entity.setFollowerId(follow.followerId().value());
        entity.setFollowedId(follow.followedId().value());
        entity.setFollowed(follow.followed());
        entity.setChangedAt(follow.changedAt());
        entity.setVersion(follow.version());
        follows.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerFollow> findFollow(PlayerIdentifier followerId, PlayerIdentifier followedId) {
        PlayerFollowKey key = new PlayerFollowKey(followerId.value(), followedId.value());
        return follows.findById(key).map(RelationRepositoryAdapter::toFollow);
    }

    @Override
    @Transactional(readOnly = true)
    public SearchResponse<PlayerFollow> searchFollows(SearchRequest request) {
        return followCatalog.findAll(onlyCurrent(request, ONLY_CURRENT_FOLLOWS)).map(RelationRepositoryAdapter::toFollow);
    }

    @Override
    @Transactional(readOnly = true)
    public SearchResponse<PlayerBlock> searchBlocks(SearchRequest request) {
        return blockCatalog.findAll(onlyCurrent(request, ONLY_CURRENT_BLOCKS)).map(RelationRepositoryAdapter::toBlock);
    }

    /** La recherche demandée, restreinte aux relations en cours (les lignes terminées restent pour leur version). */
    private static SearchRequest onlyCurrent(SearchRequest request, FilterRequest current) {
        List<FilterRequest> filters = new ArrayList<>();
        if (request.filters() != null) {
            filters.addAll(request.filters());
        }
        filters.add(current);
        return new SearchRequest(request.query(), filters, request.sorts(), request.page());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerFollow> findFollowsInvolving(PlayerIdentifier playerId) {
        return follows.findByFollowerIdOrFollowedId(playerId.value(), playerId.value()).stream()
                .map(RelationRepositoryAdapter::toFollow)
                .toList();
    }

    @Override
    @Transactional
    public void saveTopicFollow(PlayerTopicFollow follow) {
        PlayerTopicFollowJpaEntity entity = new PlayerTopicFollowJpaEntity();
        entity.setPlayerId(follow.playerId().value());
        entity.setTopicId(follow.topicId().value());
        entity.setFollowed(follow.followed());
        entity.setChangedAt(follow.changedAt());
        entity.setVersion(follow.version());
        topicFollows.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerTopicFollow> findTopicFollow(PlayerIdentifier playerId, TopicIdentifier topicId) {
        PlayerTopicFollowKey key = new PlayerTopicFollowKey(playerId.value(), topicId.value());
        return topicFollows.findById(key).map(RelationRepositoryAdapter::toTopicFollow);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerTopicFollow> followedTopics(PlayerIdentifier playerId, int limit) {
        return topicFollows.findByPlayerIdAndFollowedTrueOrderByChangedAtDesc(playerId.value(), Limit.of(limit))
                .stream()
                .map(RelationRepositoryAdapter::toTopicFollow)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerTopicFollow> findTopicFollowsOf(PlayerIdentifier playerId) {
        return topicFollows.findByPlayerId(playerId.value()).stream()
                .map(RelationRepositoryAdapter::toTopicFollow)
                .toList();
    }

    @Override
    @Transactional
    public void saveBlock(PlayerBlock block) {
        PlayerBlockJpaEntity entity = new PlayerBlockJpaEntity();
        entity.setBlockerId(block.blockerId().value());
        entity.setBlockedId(block.blockedId().value());
        entity.setBlocked(block.blocked());
        entity.setChangedAt(block.changedAt());
        entity.setVersion(block.version());
        blocks.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerBlock> findBlock(PlayerIdentifier blockerId, PlayerIdentifier blockedId) {
        PlayerBlockKey key = new PlayerBlockKey(blockerId.value(), blockedId.value());
        return blocks.findById(key).map(RelationRepositoryAdapter::toBlock);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerBlock> findBlocksInvolving(PlayerIdentifier playerId) {
        return blocks.findByBlockerIdOrBlockedId(playerId.value(), playerId.value()).stream()
                .map(RelationRepositoryAdapter::toBlock)
                .toList();
    }

    @Override
    @Transactional
    public void deleteAll() {
        follows.deleteAllInBatch();
        blocks.deleteAllInBatch();
        topicFollows.deleteAllInBatch();
    }

    @Override
    @Transactional
    public void deleteInvolving(PlayerIdentifier playerId) {
        follows.deleteByFollowerIdOrFollowedId(playerId.value(), playerId.value());
        blocks.deleteByBlockerIdOrBlockedId(playerId.value(), playerId.value());
        topicFollows.deleteByPlayerId(playerId.value());
    }

    private static PlayerFollow toFollow(PlayerFollowJpaEntity entity) {
        return new PlayerFollow(
                new PlayerIdentifier(entity.getFollowerId()),
                new PlayerIdentifier(entity.getFollowedId()),
                entity.isFollowed(),
                entity.getChangedAt(),
                entity.getVersion());
    }

    private static PlayerBlock toBlock(PlayerBlockJpaEntity entity) {
        return new PlayerBlock(
                new PlayerIdentifier(entity.getBlockerId()),
                new PlayerIdentifier(entity.getBlockedId()),
                entity.isBlocked(),
                entity.getChangedAt(),
                entity.getVersion());
    }

    private static PlayerTopicFollow toTopicFollow(PlayerTopicFollowJpaEntity entity) {
        return new PlayerTopicFollow(
                new PlayerIdentifier(entity.getPlayerId()),
                new TopicIdentifier(entity.getTopicId()),
                entity.isFollowed(),
                entity.getChangedAt(),
                entity.getVersion());
    }
}
