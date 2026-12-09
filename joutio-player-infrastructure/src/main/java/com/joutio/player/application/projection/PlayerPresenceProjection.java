package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerPresenceIdentifier;
import com.joutio.player.domain.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.query.PlayerPresence;
import com.joutio.player.domain.query.PlayerPresenceQuery.GetPresenceQuery;
import org.jspecify.annotations.Nullable;
import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Read model de la présence ({@code player_presence}) : seuls les passages de statut l'écrivent et sont émis à
 * {@link GetPresenceQuery} ; les connexions restent internes à l'agrégat (la version peut donc sauter).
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
    public void on(PlayerPresenceEvent.PlayerWentOnlineEvent event, @SequenceNumber long sequence,
                   @Timestamp Instant at) {
        change(event, null, sequence, at);
    }

    @EventHandler
    @Transactional
    public void on(PlayerPresenceEvent.PlayerWentInGameEvent event, @SequenceNumber long sequence,
                   @Timestamp Instant at) {
        change(event, event.gameId(), sequence, at);
    }

    @EventHandler
    @Transactional
    public void on(PlayerPresenceEvent.PlayerWentOutOfGameEvent event, @SequenceNumber long sequence,
                   @Timestamp Instant at) {
        change(event, null, sequence, at);
    }

    @EventHandler
    @Transactional
    public void on(PlayerPresenceEvent.PlayerWentOfflineEvent event, @SequenceNumber long sequence,
                   @Timestamp Instant at) {
        change(event, null, sequence, at);
    }

    private void change(PlayerPresenceEvent event, @Nullable GameIdentifier gameId, long sequence, Instant at) {
        PlayerPresence current = presences.find(event.playerId())
                .orElseGet(() -> PlayerPresence.offline(event.playerId()));
        presences.save(current.apply(event, sequence), gameId);
        String presenceId = PlayerPresenceIdentifier.of(event.playerId()).value();
        EventEnvelope envelope = EventEnvelope.of(presenceId, sequence, at, event);
        emitter.emit(GetPresenceQuery.class, query -> query.playerId().equals(event.playerId()), envelope);
    }
}
