package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.player.domain.model.ProfileResponse;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.ProfileQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.function.Predicate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PlayerProfileProjectionTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final ProfileRepositoryPort profiles = mock(ProfileRepositoryPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final PlayerProfileProjection projection = new PlayerProfileProjection(profiles, emitter);

    @Test
    @SuppressWarnings("unchecked")
    void change_writesAndEmitsTheWholeProfile_atTheNumberOfEvents() {
        PlayerProfile profile = new PlayerProfile("Alpha", null, "Hello", "FR", null, null);
        ProfileResponse expected = new ProfileResponse("u1", "Alpha", null, "FR", "Hello", null, null, 3);

        projection.on(new PlayerProfileEvent.PlayerProfileChangedEvent("u1", profile, AT), 2);

        verify(profiles).saveProfile(expected);
        verify(emitter).emit(eq(ProfileQuery.GetProfileQuery.class), any(Predicate.class), eq(expected));
    }
}
