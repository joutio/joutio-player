package com.joutio.player.domain.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;

/**
 * Événements de lecture de la popularité (ressource {@code player-popularity}), émis par la projection des suivis en
 * {@code EventEnvelope}, à la version de la ligne.
 */
public sealed interface PlayerPopularityEvent {

    PlayerIdentifier playerId();

    /** Les compteurs après le changement. */
    record PlayerPopularityUpdatedEvent(PlayerIdentifier playerId, int followers, int following)
            implements PlayerPopularityEvent {

        public static PlayerPopularityUpdatedEvent of(PlayerPopularity popularity) {
            return new PlayerPopularityUpdatedEvent(
                    popularity.playerId(),
                    popularity.followers(),
                    popularity.following());
        }
    }
}
