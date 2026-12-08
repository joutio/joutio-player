package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.domain.model.FollowDirection;
import com.joutio.player.domain.model.FollowPage;
import com.joutio.player.domain.model.PlayerBlock;
import com.joutio.player.domain.model.PlayerFollow;
import com.joutio.player.domain.port.out.RelationRepositoryPort;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockKey;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowKey;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerBlockJpaRepository;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerFollowJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RelationRepositoryAdapter implements RelationRepositoryPort {

    private final PlayerFollowJpaRepository follows;
    private final PlayerBlockJpaRepository blocks;

    public RelationRepositoryAdapter(PlayerFollowJpaRepository follows, PlayerBlockJpaRepository blocks) {
        this.follows = follows;
        this.blocks = blocks;
    }

    @Override
    public void saveFollow(PlayerFollow follow) {
        PlayerFollowEntity entity = new PlayerFollowEntity();
        entity.setFollowerId(follow.followerId());
        entity.setFollowedId(follow.followedId());
        entity.setFollowed(follow.followed());
        entity.setChangedAt(follow.changedAt());
        entity.setVersion(follow.version());
        follows.save(entity);
    }

    @Override
    public Optional<PlayerFollow> findFollow(String followerId, String followedId) {
        return follows.findById(new PlayerFollowKey(followerId, followedId)).map(entity -> new PlayerFollow(
                PlayerFollow.key(entity.getFollowerId(), entity.getFollowedId()), entity.getFollowerId(),
                entity.getFollowedId(), entity.isFollowed(), entity.getChangedAt(), entity.getVersion()));
    }

    @Override
    public FollowPage follows(String userId, FollowDirection direction, int page, int size) {
        PageRequest request = PageRequest.of(page, size);
        Page<PlayerFollowEntity> result = direction == FollowDirection.FOLLOWING
                ? follows.findByFollowerIdAndFollowedTrueOrderByChangedAtDesc(userId, request)
                : follows.findByFollowedIdAndFollowedTrueOrderByChangedAtDesc(userId, request);
        List<String> userIds = result.getContent().stream()
                .map(entity -> direction == FollowDirection.FOLLOWING ? entity.getFollowedId() : entity.getFollowerId())
                .toList();
        return new FollowPage(userIds, page, size, result.getTotalElements());
    }

    @Override
    public void saveBlock(PlayerBlock block) {
        PlayerBlockEntity entity = new PlayerBlockEntity();
        entity.setBlockerId(block.blockerId());
        entity.setBlockedId(block.blockedId());
        entity.setBlocked(block.blocked());
        entity.setChangedAt(block.changedAt());
        entity.setVersion(block.version());
        blocks.save(entity);
    }

    @Override
    public Optional<PlayerBlock> findBlock(String blockerId, String blockedId) {
        return blocks.findById(new PlayerBlockKey(blockerId, blockedId)).map(RelationRepositoryAdapter::toBlock);
    }

    @Override
    public List<PlayerBlock> blockedBy(String blockerId) {
        return blocks.findByBlockerIdAndBlockedTrueOrderByChangedAtDesc(blockerId).stream()
                .map(RelationRepositoryAdapter::toBlock)
                .toList();
    }

    @Override
    public List<String> blockRelations(String userId) {
        return blocks.findRelations(userId).stream().distinct().toList();
    }

    private static PlayerBlock toBlock(PlayerBlockEntity entity) {
        return new PlayerBlock(PlayerBlock.key(entity.getBlockerId(), entity.getBlockedId()), entity.getBlockerId(),
                entity.getBlockedId(), entity.isBlocked(), entity.getChangedAt(), entity.getVersion());
    }
}
