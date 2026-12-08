package com.joutio.player.domain.model;

import com.joutio.player.domain.event.PlayerPopularityEvent;

/**
 * La popularité d'un joueur ({@code PlayerPopularityAggregate}) : ses abonnés et ses abonnements, affichés sur son
 * profil.
 *
 * @param followers joueurs qui le suivent
 * @param following joueurs qu'il suit
 * @param version   séquence du dernier événement appliqué
 */
public record PlayerPopularity(String userId, int followers, int following, long version) {

    /** La popularité après {@code event}, de séquence {@code version}. */
    public static PlayerPopularity of(PlayerPopularityEvent event, long version) {
        return switch (event) {
            case PlayerPopularityEvent.PlayerPopularityChangedEvent changed ->
                    new PlayerPopularity(changed.userId(), changed.followers(), changed.following(), version);
        };
    }
}
