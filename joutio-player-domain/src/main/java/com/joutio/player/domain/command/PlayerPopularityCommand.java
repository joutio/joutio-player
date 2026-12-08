package com.joutio.player.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.time.Instant;

/**
 * Ce qui fait la popularité d'un joueur ({@code PlayerPopularityAggregate}) : ses abonnés et ses abonnements. Chaque
 * commande nomme sa source : la rejouer ne compte rien deux fois.
 */
public sealed interface PlayerPopularityCommand {

    String popularityId();

    static String popularityId(String userId) {
        return "popularity:" + userId;
    }

    /** {@code followerId} suit le joueur ({@code counted}), ou ne le suit plus. */
    record CountPlayerFollowerCommand(@TargetAggregateIdentifier String popularityId, String userId, String followerId,
                                      boolean counted, Instant at) implements PlayerPopularityCommand {

        public static CountPlayerFollowerCommand of(String userId, String followerId, boolean counted, Instant at) {
            return new CountPlayerFollowerCommand(PlayerPopularityCommand.popularityId(userId), userId, followerId,
                    counted, at);
        }
    }

    /** Le joueur suit {@code followedId} ({@code counted}), ou ne le suit plus. */
    record CountFollowedPlayerCommand(@TargetAggregateIdentifier String popularityId,
                                      String userId,
                                      String followedId,
                                      boolean counted,
                                      Instant at) implements PlayerPopularityCommand {

        public static CountFollowedPlayerCommand of(String userId, String followedId, boolean counted, Instant at) {
            return new CountFollowedPlayerCommand(PlayerPopularityCommand.popularityId(userId), userId, followedId,
                    counted, at);
        }
    }
}
