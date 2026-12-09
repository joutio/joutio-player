package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.Pseudonym;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerProfileTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");

    @Test
    void apply_rebuildsTheProfileFromItsFacts() {
        Pseudonym initial = new Pseudonym("Player_one");
        Pseudonym ada = new Pseudonym("Ada");
        CountryCode france = new CountryCode("FR");
        PlayerProfile profile = PlayerProfile.created(
                new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, initial, NOW), 0);

        profile = profile.apply(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, ada, initial, NOW), 1);
        profile = profile.apply(new PlayerProfileEvent.PlayerCountryUpdatedEvent(PLAYER, france, NOW), 2);

        assertEquals(new PlayerProfile(PLAYER, ada, null, null, france, null, null, 2), profile);
    }
}
