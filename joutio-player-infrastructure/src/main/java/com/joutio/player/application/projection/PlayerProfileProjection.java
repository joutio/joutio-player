package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.ProfileQuery.GetProfileQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/** Read model du profil public ({@code player_profile}), construit depuis ses faits puis poussé entier à {@link GetProfileQuery}. */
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
    public void on(PlayerProfileEvent.PlayerProfileCreatedEvent event, @SequenceNumber long sequence) {
        save(PlayerProfile.created(event, sequence));
    }

    @EventHandler
    @Transactional
    public void on(PlayerProfileEvent event, @SequenceNumber long sequence) {
        PlayerProfile profile = profiles.findProfile(event.playerId()).orElseThrow();
        save(profile.apply(event, sequence));
    }

    private void save(PlayerProfile profile) {
        profiles.saveProfile(profile);
        emitter.emit(GetProfileQuery.class, query -> query.playerId().equals(profile.playerId()), profile);
    }
}
