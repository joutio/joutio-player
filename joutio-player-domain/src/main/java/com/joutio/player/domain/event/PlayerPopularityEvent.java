package com.joutio.player.domain.event;

import java.time.Instant;

/** La popularité d'un joueur change : l'état entier après le changement, et sa source. */
public sealed interface PlayerPopularityEvent {

    String userId();

    /** Ce qui a changé la popularité : un abonné du joueur, ou un joueur qu'il suit. */
    enum Source { FOLLOWER, FOLLOWING }

    /**
     * @param sourceId l'abonné ou le joueur suivi
     * @param counted  il compte désormais, ou plus
     */
    record PlayerPopularityChangedEvent(
            String userId,
            Source source,
            String sourceId,
            boolean counted,
            int followers,
            int following,
            Instant changedAt
    ) implements PlayerPopularityEvent {
    }
}
