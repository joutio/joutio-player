package com.joutio.player.domain.event;

import java.time.Instant;

/** Un joueur en suit un autre, ou ne le suit plus. */
public sealed interface PlayerFollowEvent {

    String followerId();

    String followedId();

    record PlayerFollowedEvent(String followerId, String followedId, Instant followedAt) implements PlayerFollowEvent {
    }

    record PlayerUnfollowedEvent(String followerId, String followedId, Instant unfollowedAt)
            implements PlayerFollowEvent {
    }
}
