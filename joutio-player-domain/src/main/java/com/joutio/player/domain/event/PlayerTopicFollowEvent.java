package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;

/** Un joueur suit un sujet, ou ne le suit plus. Theme en tient la popularité du sujet. */
public sealed interface PlayerTopicFollowEvent extends DomainEvent {

    PlayerIdentifier playerId();

    TopicIdentifier topicId();

    record TopicFollowedEvent(PlayerIdentifier playerId, TopicIdentifier topicId, Instant followedAt)
            implements PlayerTopicFollowEvent {
    }

    record TopicUnfollowedEvent(PlayerIdentifier playerId, TopicIdentifier topicId, Instant unfollowedAt)
            implements PlayerTopicFollowEvent {
    }
}
