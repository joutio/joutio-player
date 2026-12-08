package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.microservice.core.domain.model.event.EventEnvelope;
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
    void change_writesTheProfileAndEmitsTheEvent() {
        PlayerProfile profile = new PlayerProfile("u1", "Alpha", null, "Hello", "FR", null, null, 2);
        PlayerProfileEvent event = new PlayerProfileEvent.PlayerProfileChangedEvent("u1", profile, AT);

        projection.on(event, 2, AT);

        verify(profiles).saveProfile(profile);
        verify(emitter).emit(eq(ProfileQuery.GetProfileQuery.class), any(Predicate.class),
                eq(EventEnvelope.of("u1", 2, AT, event)));
    }
}
