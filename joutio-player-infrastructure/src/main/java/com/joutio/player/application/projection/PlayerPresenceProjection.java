package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.query.PlayerPresence;
import com.joutio.player.domain.query.PlayerPresenceQuery.GetPresenceQuery;
import org.jspecify.annotations.Nullable;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/**
 * Read model de la présence ({@code player_presence}) : chaque passage de statut l'écrit et est émis à
 * {@link GetPresenceQuery}.
 */
@Component
@ProcessingGroup("player-presence-projection")
public class PlayerPresenceProjection {

    private final PlayerPresenceRepositoryPort presences;
    private final QueryUpdateEmitter emitter;

    public PlayerPresenceProjection(PlayerPresenceRepositoryPort presences, QueryUpdateEmitter emitter) {
        this.presences = presences;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerPresenceEvent.PlayerWentOnlineEvent event, @SequenceNumber long sequence) {
        change(event, null, sequence);
    }

    @EventHandler
    @Transactional
    public void on(PlayerPresenceEvent.PlayerWentInGameEvent event, @SequenceNumber long sequence) {
        change(event, event.gameId(), sequence);
    }

    @EventHandler
    @Transactional
    public void on(PlayerPresenceEvent.PlayerWentOutOfGameEvent event, @SequenceNumber long sequence) {
        change(event, null, sequence);
    }

    @EventHandler
    @Transactional
    public void on(PlayerPresenceEvent.PlayerWentOfflineEvent event, @SequenceNumber long sequence) {
        change(event, null, sequence);
    }

    private void change(PlayerPresenceEvent event, @Nullable GameIdentifier gameId, long sequence) {
        PlayerPresence current = presences.find(event.playerId())
                .orElseGet(() -> PlayerPresence.offline(event.playerId()));
        PlayerPresence next = current.apply(event, sequence);
        presences.save(next, gameId);
        emitter.emit(GetPresenceQuery.class, query -> query.playerId().equals(event.playerId()), next);
    }
}
