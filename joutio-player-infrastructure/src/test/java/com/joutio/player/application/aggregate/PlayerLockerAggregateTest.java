package com.joutio.player.application.aggregate;

import com.joutio.player.domain.command.PlayerLockerCommand;
import com.joutio.player.domain.event.PlayerLockerEvent;
import com.joutio.player.domain.exception.PlayerLockerProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.AvatarTraits;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerAvatar;
import com.joutio.player.domain.model.TitleTier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerLockerAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-22T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("topic-1");
    private static final PlayerAvatar BASE = new PlayerAvatar(AvatarStyle.BASE, AvatarTraits.none());
    private static final PlayerAvatar MICAH = new PlayerAvatar(AvatarStyle.MICAH, AvatarTraits.none());
    private static final PlayerAvatar LORELEI = new PlayerAvatar(AvatarStyle.LORELEI, AvatarTraits.none());
    private static final EquippedTitle GOLD = new EquippedTitle(TOPIC, new TitleTier("OR"));

    private final AggregateTestFixture<PlayerLockerAggregate> fixture =
            new AggregateTestFixture<>(PlayerLockerAggregate.class);
    @Test
    void aFreeStyle_isWorn_fromAnEmptyLocker() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerLockerCommand.WearAvatarCommand.of(PLAYER, BASE))
                .expectEvents(new PlayerLockerEvent.PlayerAvatarWornEvent(PLAYER, BASE, NOW));
    }

    @Test
    void theSameAvatar_isNotWornAgain() {
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.PlayerAvatarWornEvent(PLAYER, BASE, NOW))
                .when(PlayerLockerCommand.WearAvatarCommand.of(PLAYER, BASE))
                .expectNoEvents();
    }

    @Test
    void micah_isRefused_untilItsRewardIsAdded() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerLockerCommand.WearAvatarCommand.of(PLAYER, MICAH))
                .expectException(PlayerLockerProblems.AvatarStyleLockedProblem.class);
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.RewardStyleAddedEvent(PLAYER, AvatarStyle.MICAH, NOW))
                .when(PlayerLockerCommand.WearAvatarCommand.of(PLAYER, MICAH))
                .expectEvents(new PlayerLockerEvent.PlayerAvatarWornEvent(PLAYER, MICAH, NOW));
    }

    @Test
    void aPremiumStyle_isWornWithPremium_andRefusedAfterIt() {
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.PremiumCosmeticsGrantedEvent(PLAYER, NOW))
                .when(PlayerLockerCommand.WearAvatarCommand.of(PLAYER, LORELEI))
                .expectEvents(new PlayerLockerEvent.PlayerAvatarWornEvent(PLAYER, LORELEI, NOW));
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.PremiumCosmeticsGrantedEvent(PLAYER, NOW),
                        new PlayerLockerEvent.PremiumCosmeticsWithdrawnEvent(PLAYER, NOW))
                .when(PlayerLockerCommand.WearAvatarCommand.of(PLAYER, LORELEI))
                .expectException(PlayerLockerProblems.PremiumRequiredProblem.class);
    }

    @Test
    void aLostStyle_staysWorn() {
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.PremiumCosmeticsGrantedEvent(PLAYER, NOW),
                        new PlayerLockerEvent.PlayerAvatarWornEvent(PLAYER, LORELEI, NOW))
                .when(PlayerLockerCommand.WithdrawPremiumCosmeticsCommand.of(PLAYER))
                .expectEvents(new PlayerLockerEvent.PremiumCosmeticsWithdrawnEvent(PLAYER, NOW));
    }

    @Test
    void theAvatar_isTakenOffOnce() {
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.PlayerAvatarWornEvent(PLAYER, BASE, NOW))
                .when(PlayerLockerCommand.TakeOffAvatarCommand.of(PLAYER))
                .expectEvents(new PlayerLockerEvent.PlayerAvatarTakenOffEvent(PLAYER, NOW));
        fixture.givenCurrentTime(NOW)
                .when(PlayerLockerCommand.TakeOffAvatarCommand.of(PLAYER))
                .expectNoEvents();
    }

    @Test
    void aTitle_isWorn_onceReached() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerLockerCommand.WearTitleCommand.of(PLAYER, GOLD))
                .expectException(PlayerLockerProblems.TitleNotEarnedProblem.class);
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.ReachedTitleAddedEvent(PLAYER, TOPIC, new TitleTier("OR"), NOW))
                .when(PlayerLockerCommand.WearTitleCommand.of(PLAYER, GOLD))
                .expectEvents(new PlayerLockerEvent.PlayerTitleWornEvent(PLAYER, GOLD, NOW));
    }

    @Test
    void theTitle_isTakenOff() {
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.ReachedTitleAddedEvent(PLAYER, TOPIC, new TitleTier("OR"), NOW),
                        new PlayerLockerEvent.PlayerTitleWornEvent(PLAYER, GOLD, NOW))
                .when(PlayerLockerCommand.TakeOffTitleCommand.of(PLAYER))
                .expectEvents(new PlayerLockerEvent.PlayerTitleTakenOffEvent(PLAYER, NOW));
    }

    @Test
    void translatedFacts_areAddedOnce() {
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.RewardStyleAddedEvent(PLAYER, AvatarStyle.MICAH, NOW),
                        new PlayerLockerEvent.ReachedTitleAddedEvent(PLAYER, TOPIC, new TitleTier("OR"), NOW),
                        new PlayerLockerEvent.PremiumCosmeticsGrantedEvent(PLAYER, NOW))
                .when(PlayerLockerCommand.AddRewardStyleCommand.of(PLAYER, AvatarStyle.MICAH))
                .expectNoEvents();
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.ReachedTitleAddedEvent(PLAYER, TOPIC, new TitleTier("OR"), NOW))
                .when(PlayerLockerCommand.AddReachedTitleCommand.of(PLAYER, TOPIC, new TitleTier("OR")))
                .expectNoEvents();
        fixture.givenCurrentTime(NOW)
                .andGiven(new PlayerLockerEvent.PremiumCosmeticsGrantedEvent(PLAYER, NOW))
                .when(PlayerLockerCommand.GrantPremiumCosmeticsCommand.of(PLAYER))
                .expectNoEvents();
    }
}
