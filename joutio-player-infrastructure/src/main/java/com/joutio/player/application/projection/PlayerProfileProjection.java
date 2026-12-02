package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.model.ProfileResponse;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.ProfileQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/**
 * Read model du profil public ({@code player_profile}) : chaque événement porte le profil entier, écrit tel quel, puis
 * émis à la ressource {@code profile} et au cache du BFF au commit. Version = nombre d'événements de l'agrégat
 * (séquence + 1).
 */
@Component
@ProcessingGroup("player-profile-projection")
public class PlayerProfileProjection {

    private final ProfileRepositoryPort profiles;
    private final QueryUpdateEmitter emitter;

    public PlayerProfileProjection(ProfileRepositoryPort profiles, QueryUpdateEmitter emitter) {
        this.profiles = profiles;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerProfileEvent event, @SequenceNumber long sequence) {
        long version = sequence + 1;
        ProfileResponse profile = ProfileResponse.of(event.userId(), event.profile(), version);
        profiles.saveProfile(profile);
        emitter.emit(ProfileQuery.GetProfileQuery.class, query -> query.userId().equals(event.userId()), profile);
    }
}
