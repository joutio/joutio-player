package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.identifier.PlayerProfileIdentifier;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.ProfileQuery.GetProfileQuery;
import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Read model du profil public ({@code player_profile}), construit depuis ses faits puis émis à {@link GetProfileQuery}. */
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
    public void on(PlayerProfileEvent.PlayerProfileCreatedEvent event, @SequenceNumber long sequence,
                   @Timestamp Instant at) {
        profiles.saveProfile(PlayerProfile.created(event, sequence));
        emit(event, sequence, at);
    }

    @EventHandler
    @Transactional
    public void on(PlayerProfileEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        PlayerProfile profile = profiles.findProfile(event.playerId()).orElseThrow();
        profiles.saveProfile(profile.apply(event, sequence));
        emit(event, sequence, at);
    }

    private void emit(PlayerProfileEvent event, long sequence, Instant at) {
        String profileId = PlayerProfileIdentifier.of(event.playerId()).value();
        EventEnvelope envelope = EventEnvelope.of(profileId, sequence, at, event);
        emitter.emit(GetProfileQuery.class, query -> query.playerId().equals(event.playerId()), envelope);
    }
}
