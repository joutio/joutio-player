package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerTopicFollowEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import org.jmolecules.architecture.cqrs.QueryModel;

import java.time.Instant;

/**
 * Le suivi d'un sujet par un joueur ({@code GetPlayerTopicFollowQuery}), gardé après « ne plus suivre ».
 *
 * @param version séquence du dernier fait appliqué
 */
@QueryModel
public record PlayerTopicFollow(
        PlayerIdentifier playerId,
        TopicIdentifier topicId,
        boolean followed,
        Instant changedAt,
        long version
) {

    /** Le suivi après {@code event}, de séquence {@code sequence}. */
    public static PlayerTopicFollow of(PlayerTopicFollowEvent event, long sequence) {
        return switch (event) {
            case PlayerTopicFollowEvent.TopicFollowedEvent followed ->
                    new PlayerTopicFollow(event.playerId(), event.topicId(), true, followed.followedAt(), sequence);
            case PlayerTopicFollowEvent.TopicUnfollowedEvent unfollowed ->
                    new PlayerTopicFollow(event.playerId(), event.topicId(), false, unfollowed.unfollowedAt(),
                            sequence);
        };
    }
}
