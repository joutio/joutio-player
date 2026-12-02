package com.joutio.player.domain.event;

import java.time.Instant;

/**
 * Événements de présence publiés sur le bus partagé (non event-sourcés). Seul le passage hors ligne confirmé en est un :
 * il clôt par forfait un duel en cours (game) et libère les salles du joueur (matchmaking). Le reste de la présence est
 * une ressource ({@link com.joutio.player.domain.query.PresenceQuery.GetPresenceQuery}).
 */
public interface PresenceEvent {

    String userId();

    /** Un joueur vient de passer hors ligne (déconnexion confirmée après le délai de grâce). */
    record PlayerWentOfflineEvent(
            String userId,
            Instant lastSeenAt
    ) implements PresenceEvent {
    }
}
