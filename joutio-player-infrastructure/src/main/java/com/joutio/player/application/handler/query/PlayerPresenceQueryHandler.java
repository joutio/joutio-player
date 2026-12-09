package com.joutio.player.application.handler.query;

import com.joutio.player.domain.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.query.PlayerPresence;
import com.joutio.player.domain.query.PlayerPresenceQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/** La présence : le record construit par la projection, qui émet ensuite chaque passage de statut. */
@Component
public class PlayerPresenceQueryHandler {

    private final PlayerPresenceRepositoryPort presences;

    public PlayerPresenceQueryHandler(PlayerPresenceRepositoryPort presences) {
        this.presences = presences;
    }

    /** Un joueur jamais connecté est hors ligne, à la version -1. */
    @QueryHandler
    public PlayerPresence handle(PlayerPresenceQuery.GetPresenceQuery query) {
        return presences.find(query.playerId()).orElseGet(() -> PlayerPresence.offline(query.playerId()));
    }
}
