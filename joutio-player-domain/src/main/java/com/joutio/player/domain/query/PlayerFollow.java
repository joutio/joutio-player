package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.cqrs.QueryModel;

import java.time.Instant;

/**
 * Le suivi d'un joueur par un autre ({@code GetPlayerFollowQuery}), gardé après « ne plus suivre ».
 *
 * @param followed  suivi en cours ; faux après « ne plus suivre »
 * @param changedAt date du dernier suivi ou du dernier abandon
 * @param version   séquence du dernier fait appliqué
 */
@QueryModel
public record PlayerFollow(
        PlayerIdentifier followerId,
        PlayerIdentifier followedId,
        boolean followed,
        Instant changedAt,
        long version
) {

    /** Le suivi après {@code event}, de séquence {@code sequence}. */
    public static PlayerFollow of(PlayerFollowEvent event, long sequence) {
        return switch (event) {
            case PlayerFollowEvent.PlayerFollowedEvent followed ->
                    new PlayerFollow(event.followerId(), event.followedId(), true, followed.followedAt(), sequence);
            case PlayerFollowEvent.PlayerUnfollowedEvent unfollowed ->
                    new PlayerFollow(event.followerId(), event.followedId(), false, unfollowed.unfollowedAt(),
                            sequence);
        };
    }
}
