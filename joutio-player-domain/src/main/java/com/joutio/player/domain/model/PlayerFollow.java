package com.joutio.player.domain.model;

import com.joutio.player.domain.event.PlayerFollowEvent;
import java.time.Instant;

/**
 * Le suivi d'un joueur par un autre ({@code PlayerFollowAggregate}), clé {@code suiveur:suivi}.
 *
 * @param followed  suivi en cours ; faux après « ne plus suivre »
 * @param changedAt date du dernier suivi ou du dernier abandon
 * @param version   séquence du dernier événement appliqué
 */
public record PlayerFollow(String followId, String followerId, String followedId, boolean followed, Instant changedAt,
                           long version) {

    /** La clé de la ressource {@code player-follow}. */
    public static String key(String followerId, String followedId) {
        return followerId + ":" + followedId;
    }

    /** Le suivi après {@code event}, de séquence {@code version}. */
    public static PlayerFollow of(PlayerFollowEvent event, long version) {
        String key = key(event.followerId(), event.followedId());
        return switch (event) {
            case PlayerFollowEvent.PlayerFollowedEvent followed ->
                    new PlayerFollow(key, event.followerId(), event.followedId(), true, followed.followedAt(), version);
            case PlayerFollowEvent.PlayerUnfollowedEvent unfollowed ->
                    new PlayerFollow(key, event.followerId(), event.followedId(), false, unfollowed.unfollowedAt(),
                            version);
        };
    }
}
