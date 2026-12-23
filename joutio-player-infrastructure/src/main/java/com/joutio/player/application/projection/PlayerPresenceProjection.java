package com.joutio.player.application.projection;

import com.joutio.player.application.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.query.PlayerPresence;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read model de la présence ({@code player_presence}) : chaque passage de statut l'écrit.
 */
@Component
@ProcessingGroup("player-presence-projection")
public class PlayerPresenceProjection {

    private final PlayerPresenceRepositoryPort presences;

    public PlayerPresenceProjection(PlayerPresenceRepositoryPort presences) {
        this.presences = presences;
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
        presences.save(current.apply(event, sequence), gameId);
    }
}
