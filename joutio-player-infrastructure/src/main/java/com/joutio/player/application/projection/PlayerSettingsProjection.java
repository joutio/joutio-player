package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.model.ProfileSettingsResponse;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.ProfileQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read model des réglages privés ({@code player_settings}) : l'événement porte les réglages entiers, écrits tels quels,
 * puis émis à la ressource {@code profile-settings} au commit. Version = nombre d'événements de l'agrégat (séquence + 1)
 * : les valeurs par défaut, servies avant tout réglage, sont à la version 0.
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
    public void on(PlayerSettingsEvent.PlayerSettingsChangedEvent event, @SequenceNumber long sequence) {
        long version = sequence + 1;
        ProfileSettingsResponse settings = ProfileSettingsResponse.of(event.userId(), event.settings(), version);
        profiles.saveSettings(settings);
        emitter.emit(
                ProfileQuery.GetProfileSettingsQuery.class,
                query -> query.userId().equals(event.userId()),
                settings
        );
    }
}
