package com.joutio.player.application.handler.query;

import com.joutio.player.application.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerPresence;
import com.joutio.player.domain.query.PlayerPresenceQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    /** Une présence par joueur demandé, dans l'ordre demandé ; hors ligne pour un joueur jamais vu. */
    @QueryHandler
    public List<PlayerPresence> handle(PlayerPresenceQuery.GetPresencesQuery query) {
        Map<PlayerIdentifier, PlayerPresence> known = presences.findAll(query.playerIds()).stream()
                .collect(Collectors.toMap(PlayerPresence::playerId, Function.identity()));
        return query.playerIds().stream()
                .distinct()
                .map(playerId -> known.getOrDefault(playerId, PlayerPresence.offline(playerId)))
                .toList();
    }
}
