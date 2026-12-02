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
        entity.setFollowedAt(follow.followedAt());
        follows.save(entity);
    }

    @Override
    public void deleteFollow(String followerId, String followedId) {
        follows.deleteById(new PlayerFollowKey(followerId, followedId));
    }

    @Override
    public boolean following(String followerId, String followedId) {
        return follows.existsById(new PlayerFollowKey(followerId, followedId));
    }

    @Override
    public long countFollowing(String userId) {
        return follows.countByFollowerId(userId);
    }

    @Override
    public long countFollowers(String userId) {
        return follows.countByFollowedId(userId);
    }

    @Override
    public FollowPage follows(String userId, FollowDirection direction, int page, int size) {
        PageRequest request = PageRequest.of(page, size);
        Page<PlayerFollowEntity> result = direction == FollowDirection.FOLLOWING
                ? follows.findByFollowerIdOrderByFollowedAtDesc(userId, request)
                : follows.findByFollowedIdOrderByFollowedAtDesc(userId, request);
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
        entity.setBlockedAt(block.blockedAt());
        blocks.save(entity);
    }

    @Override
    public void deleteBlock(String blockerId, String blockedId) {
        blocks.deleteById(new PlayerBlockKey(blockerId, blockedId));
    }

    @Override
    public boolean blocked(String blockerId, String blockedId) {
        return blocks.existsById(new PlayerBlockKey(blockerId, blockedId));
    }

    @Override
    public List<PlayerBlock> blockedBy(String blockerId) {
        return blocks.findByBlockerIdOrderByBlockedAtDesc(blockerId).stream()
                .map(entity -> new PlayerBlock(entity.getBlockerId(), entity.getBlockedId(), entity.getBlockedAt()))
                .toList();
    }

    @Override
    public List<String> blockRelations(String userId) {
        return blocks.findRelations(userId).stream().distinct().toList();
    }
}
