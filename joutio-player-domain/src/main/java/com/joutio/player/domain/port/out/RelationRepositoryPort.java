package com.joutio.player.domain.port.out;

import com.joutio.player.domain.model.FollowDirection;
import com.joutio.player.domain.model.FollowPage;
import com.joutio.player.domain.model.PlayerBlock;
import com.joutio.player.domain.model.PlayerFollow;

import java.util.List;

/** Port sortant - read model des suivis et des blocages entre joueurs. */
public interface RelationRepositoryPort {

    void saveFollow(PlayerFollow follow);

    void deleteFollow(String followerId, String followedId);

    boolean following(String followerId, String followedId);

    long countFollowing(String userId);

    long countFollowers(String userId);

    FollowPage follows(String userId, FollowDirection direction, int page, int size);

    void saveBlock(PlayerBlock block);

    void deleteBlock(String blockerId, String blockedId);

    boolean blocked(String blockerId, String blockedId);

    List<PlayerBlock> blockedBy(String blockerId);

    /** Joueurs en relation de blocage avec {@code userId}, dans un sens ou dans l'autre, sans doublon. */
    List<String> blockRelations(String userId);
}
