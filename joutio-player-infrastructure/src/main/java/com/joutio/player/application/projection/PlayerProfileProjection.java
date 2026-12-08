package com.joutio.player.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.player.domain.event.PlayerProfileEvent;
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
 * Read model du profil public ({@code player_profile}) : chaque événement porte le profil entier, à sa version, écrit
 * tel quel puis émis à {@link ProfileQuery.GetProfileQuery} en {@link EventEnvelope}.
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
    public void on(PlayerProfileEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        profiles.saveProfile(event.profile());
        emitter.emit(ProfileQuery.GetProfileQuery.class, query -> query.userId().equals(event.userId()),
                EventEnvelope.of(event.userId(), sequence, at, event));
    }
}
