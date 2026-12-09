package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;

/** Un joueur en suit un autre, ou ne le suit plus. */
public sealed interface PlayerFollowEvent extends DomainEvent {

    PlayerIdentifier followerId();

    PlayerIdentifier followedId();

    record PlayerFollowedEvent(PlayerIdentifier followerId, PlayerIdentifier followedId, Instant followedAt)
            implements PlayerFollowEvent {
    }

    record PlayerUnfollowedEvent(PlayerIdentifier followerId, PlayerIdentifier followedId, Instant unfollowedAt)
            implements PlayerFollowEvent {
    }
}
