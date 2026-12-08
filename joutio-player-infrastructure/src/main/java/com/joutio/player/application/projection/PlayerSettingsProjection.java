package com.joutio.player.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.ProfileQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/**
 * Read model des réglages privés ({@code player_settings}) : l'événement porte les réglages entiers, à leur version,
 * écrits tels quels puis émis à {@link ProfileQuery.GetProfileSettingsQuery} en {@link EventEnvelope}.
 */
@Component
@ProcessingGroup("player-settings-projection")
public class PlayerSettingsProjection {

    private final ProfileRepositoryPort profiles;
    private final QueryUpdateEmitter emitter;

    public PlayerSettingsProjection(ProfileRepositoryPort profiles, QueryUpdateEmitter emitter) {
        this.profiles = profiles;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerSettingsEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        profiles.saveSettings(event.settings());
        emitter.emit(ProfileQuery.GetProfileSettingsQuery.class, query -> query.userId().equals(event.userId()),
                EventEnvelope.of(event.userId(), sequence, at, event));
    }
}
