package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.identifier.PlayerSettingsIdentifier;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.PlayerSettings;
import com.joutio.player.domain.query.ProfileQuery.GetProfileSettingsQuery;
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
 * Read model des réglages ({@code player_settings}), construit depuis leurs faits sur les valeurs par défaut, puis
 * émis à {@link GetProfileSettingsQuery}.
 */
@Component
@ProcessingGroup("player-settings-projection")
public class PlayerSettingsProjection {

    private final ProfileRepositoryPort settings;
    private final QueryUpdateEmitter emitter;

    public PlayerSettingsProjection(ProfileRepositoryPort settings, QueryUpdateEmitter emitter) {
        this.settings = settings;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerSettingsEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        PlayerSettings current = settings.findSettings(event.playerId())
                .orElseGet(() -> PlayerSettings.defaults(event.playerId()));
        settings.saveSettings(current.apply(event, sequence));
        String settingsId = PlayerSettingsIdentifier.of(event.playerId()).value();
        EventEnvelope envelope = EventEnvelope.of(settingsId, sequence, at, event);
        emitter.emit(GetProfileSettingsQuery.class, query -> query.playerId().equals(event.playerId()), envelope);
    }
}
