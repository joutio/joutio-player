package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerLockerEvent;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.AvatarTraits;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerAvatar;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.model.TitleTier;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class PlayerProfileTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");

    @Test
    void apply_rebuildsTheProfileFromItsFacts_atTheVersionOfTheLine() {
        Pseudonym initial = new Pseudonym("Player_one");
        Pseudonym ada = new Pseudonym("Ada");
        CountryCode france = new CountryCode("FR");
        PlayerProfile profile = PlayerProfile.created(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, initial, NOW));

        profile = profile.apply(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, ada, initial, NOW));
        profile = profile.apply(new PlayerProfileEvent.PlayerCountryUpdatedEvent(PLAYER, france, NOW));

        assertEquals(new PlayerProfile(PLAYER, ada, null, null, france, null, null, false, false, 2), profile);
    }

    @Test
    void premium_changes_the_profile_once_and_raises_its_version() {
        PlayerProfile profile = PlayerProfile.created(
                new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, new Pseudonym("Ada"), NOW));

        PlayerProfile premium = profile.withPremium(true);

        assertEquals(true, premium.premium());
        assertEquals(1, premium.version());
        assertSame(premium, premium.withPremium(true));
        assertEquals(new PlayerProfile(PLAYER, new Pseudonym("Ada"), null, null, null, null, null, false, false, 2),
                premium.withPremium(false));
    }

    @Test
    void whatTheLockerWears_isShown_theRestChangesNothing() {
        PlayerProfile profile = PlayerProfile.created(
                new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, new Pseudonym("Ada"), NOW));
        PlayerAvatar avatar = new PlayerAvatar(AvatarStyle.BASE, AvatarTraits.none());
        EquippedTitle title = new EquippedTitle(new TopicIdentifier("t1"), new TitleTier("OR"));

        PlayerProfile wearing = profile
                .apply(new PlayerLockerEvent.PlayerAvatarWornEvent(PLAYER, avatar, NOW))
                .apply(new PlayerLockerEvent.PlayerTitleWornEvent(PLAYER, title, NOW));

        assertEquals(avatar, wearing.avatar());
        assertEquals(title, wearing.equippedTitle());
        assertEquals(2, wearing.version());
        assertSame(wearing, wearing.apply(new PlayerLockerEvent.PremiumCosmeticsGrantedEvent(PLAYER, NOW)));
        assertEquals(null, wearing.apply(new PlayerLockerEvent.PlayerAvatarTakenOffEvent(PLAYER, NOW)).avatar());
    }

    @Test
    void suspension_changes_the_profile_once() {
        PlayerProfile profile = PlayerProfile.created(
                new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, new Pseudonym("Ada"), NOW));

        PlayerProfile suspended = profile.withSuspended(true);

        assertEquals(true, suspended.suspended());
        assertSame(suspended, suspended.withSuspended(true));
        assertEquals(false, suspended.withSuspended(false).suspended());
    }
}
