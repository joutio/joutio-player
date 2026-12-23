package com.joutio.player.application.projection;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.player.application.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.event.PlayerLockerEvent;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.ProfileQuery.GetProfileQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/**
 * Read model du profil public ({@code player_profile}), construit depuis ses faits, ce que porte le casier, et le
 * Premium et la suspension recopiés d'identity, puis poussé entier à {@link GetProfileQuery}. Un fait d'un joueur sans
 * profil (compte supprimé) ne change rien.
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
    public void on(PlayerProfileEvent.PlayerProfileCreatedEvent event) {
        save(PlayerProfile.created(event));
    }

    @EventHandler
    @Transactional
    public void on(PlayerProfileEvent event) {
        PlayerProfile profile = profiles.findProfile(event.playerId()).orElseThrow();
        save(profile.apply(event));
    }

    /** Ce que porte le casier se voit sur le profil public ; un joueur sans profil (compte supprimé) n'en a plus. */
    @EventHandler
    @Transactional
    public void on(PlayerLockerEvent event) {
        profiles.findProfile(event.playerId()).ifPresent(profile -> {
            PlayerProfile updated = profile.apply(event);
            if (updated != profile) {
                save(updated);
            }
        });
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserSuspendedEvent event) {
        suspended(event.userId(), true);
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserReinstatedEvent event) {
        suspended(event.userId(), false);
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserPremiumGrantedEvent event) {
        premium(event.userId(), true);
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserPremiumRevokedEvent event) {
        premium(event.userId(), false);
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserPremiumExpiredEvent event) {
        premium(event.userId(), false);
    }

    private void premium(UserIdentifier userId, boolean premium) {
        profiles.findProfile(new PlayerIdentifier(userId.value())).ifPresent(profile -> {
            PlayerProfile updated = profile.withPremium(premium);
            if (updated != profile) {
                save(updated);
            }
        });
    }

    private void suspended(UserIdentifier userId, boolean suspended) {
        profiles.findProfile(new PlayerIdentifier(userId.value())).ifPresent(profile -> {
            PlayerProfile updated = profile.withSuspended(suspended);
            if (updated != profile) {
                save(updated);
            }
        });
    }

    private void save(PlayerProfile profile) {
        profiles.saveProfile(profile);
        emitter.emit(GetProfileQuery.class, query -> query.playerId().equals(profile.playerId()), profile);
    }
}
