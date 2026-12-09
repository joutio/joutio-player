package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerProfileTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");

    @Test
    void apply_rebuildsTheProfileFromItsFacts() {
        PlayerProfile profile = PlayerProfile.created(
                new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Player_one", NOW), 0);

        profile = profile.apply(
                new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, "Ada", "Player_one", NOW), 1);
        profile = profile.apply(new PlayerProfileEvent.PlayerCountryUpdatedEvent(PLAYER, "FR", NOW), 2);

        assertEquals(new PlayerProfile(PLAYER, "Ada", null, null, "FR", null, null, 2), profile);
    }
}
