package com.joutio.player.domain.port.out;

import com.joutio.player.domain.model.FollowDirection;
import com.joutio.player.domain.model.FollowPage;
import com.joutio.player.domain.model.PlayerBlock;
import com.joutio.player.domain.model.PlayerFollow;

import java.util.List;
import java.util.Optional;

/** Port sortant - read model des suivis et des blocages entre joueurs. */
public interface RelationRepositoryPort {

    /** Écrit le suivi tel qu'il est, en cours ou non. */
    void saveFollow(PlayerFollow follow);

    Optional<PlayerFollow> findFollow(String followerId, String followedId);

    /** Suivis en cours seulement. */
    FollowPage follows(String userId, FollowDirection direction, int page, int size);

    /** Écrit le blocage tel qu'il est, en cours ou non. */
    void saveBlock(PlayerBlock block);

    Optional<PlayerBlock> findBlock(String blockerId, String blockedId);

    /** Blocages en cours de {@code blockerId}, du plus récent au plus ancien. */
    List<PlayerBlock> blockedBy(String blockerId);

    /** Joueurs en relation de blocage en cours avec {@code userId}, dans un sens ou dans l'autre, sans doublon. */
    List<String> blockRelations(String userId);
}
