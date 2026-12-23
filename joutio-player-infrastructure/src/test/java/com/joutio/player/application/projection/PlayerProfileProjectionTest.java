package com.joutio.player.application.projection;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.identity.domain.identifier.UserSuspensionIdentifier;
import com.joutio.identity.domain.model.EmailAddress;
import com.joutio.identity.domain.model.UserSuspensionReason;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.identity.domain.identifier.UserPremiumIdentifier;
import com.joutio.identity.domain.model.PremiumSource;
import com.joutio.player.application.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.query.PlayerProfile;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Le Premium recopié d'identity change le profil public, sa version comprise, et le pousse. */
class PlayerProfileProjectionTest {

    private static final Instant NOW = Instant.parse("2026-12-22T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final UserIdentifier USER = new UserIdentifier("u1");
    private static final UserPremiumIdentifier PREMIUM = new UserPremiumIdentifier("p1");
    private static final PlayerProfile FREE =
            new PlayerProfile(PLAYER, new Pseudonym("Ada"), null, null, null, null, null, false, false, 4);

    private final ProfileRepositoryPort profiles = mock(ProfileRepositoryPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final PlayerProfileProjection projection = new PlayerProfileProjection(profiles, emitter);

    @Test
    void a_premium_granted_makes_the_profile_premium_at_the_next_version() {
        when(profiles.findProfile(PLAYER)).thenReturn(Optional.of(FREE));

        projection.on(new UserEvent.UserPremiumGrantedEvent(USER, PREMIUM, PremiumSource.MANUAL, null, USER, NOW));

        PlayerProfile premium = new PlayerProfile(PLAYER, new Pseudonym("Ada"), null, null, null, null, null, true, false, 5);
        verify(profiles).saveProfile(premium);
        verify(emitter).emit(any(), any(), eq(premium));
    }

    @Test
    void an_expired_premium_on_a_free_profile_changes_nothing() {
        when(profiles.findProfile(PLAYER)).thenReturn(Optional.of(FREE));

        projection.on(new UserEvent.UserPremiumExpiredEvent(USER, PREMIUM, NOW));

        verify(profiles, never()).saveProfile(any());
    }

    @Test
    void the_premium_of_a_player_without_profile_changes_nothing() {
        when(profiles.findProfile(PLAYER)).thenReturn(Optional.empty());

        projection.on(new UserEvent.UserPremiumRevokedEvent(USER, PREMIUM, null, USER, NOW));

        verify(profiles, never()).saveProfile(any());
    }

    @Test
    void a_suspension_is_shown_on_the_profile_at_the_next_version() {
        when(profiles.findProfile(PLAYER)).thenReturn(Optional.of(FREE));

        projection.on(new UserEvent.UserSuspendedEvent(USER, new EmailAddress("ada@example.com"),
                new UserSuspensionIdentifier("s1"), UserSuspensionReason.HARASSMENT, null, USER, NOW, null));

        PlayerProfile suspended = new PlayerProfile(PLAYER, new Pseudonym("Ada"), null, null, null, null, null, false,
                true, 5);
        verify(profiles).saveProfile(suspended);
        verify(emitter).emit(any(), any(), eq(suspended));
    }
}
