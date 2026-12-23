package com.joutio.player.application.handler.event;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.identity.domain.identifier.UserPremiumIdentifier;
import com.joutio.player.domain.command.PlayerLockerCommand;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.TitleTier;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.RewardCode;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class LockerTranslationHandlerTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final com.joutio.progression.domain.identifier.PlayerIdentifier PROGRESSION_PLAYER =
            new com.joutio.progression.domain.identifier.PlayerIdentifier("u1");

    private final CommandGateway gateway = mock(CommandGateway.class);
    private final LockerTranslationHandler handler = new LockerTranslationHandler(gateway);

    @Test
    void theMicahReward_addsTheMicahStyle() {
        handler.on(new BadgeProgressEvent.RewardUnlockedEvent(PROGRESSION_PLAYER, RewardCode.MICAH_AVATAR, NOW));

        verify(gateway).send(PlayerLockerCommand.AddRewardStyleCommand.of(PLAYER, AvatarStyle.MICAH));
    }

    @Test
    void aReachedTier_addsItsTitle() {
        handler.on(new TopicProgressEvent.MasteryTierReachedEvent(PROGRESSION_PLAYER,
                new com.joutio.progression.domain.identifier.TopicIdentifier("topic-1"),
                new com.joutio.progression.domain.identifier.GameIdentifier("game-1"), MasteryTier.OR, NOW));

        verify(gateway).send(PlayerLockerCommand.AddReachedTitleCommand.of(PLAYER, new TopicIdentifier("topic-1"),
                new TitleTier("OR")));
    }

    @Test
    void theEndOfPremium_withdrawsItsStyles() {
        handler.on(new UserEvent.UserPremiumExpiredEvent(new UserIdentifier("u1"),
                new UserPremiumIdentifier("premium-1"), NOW));

        verify(gateway).send(PlayerLockerCommand.WithdrawPremiumCosmeticsCommand.of(PLAYER));
    }

    @Test
    void otherRewards_areIgnored() {
        for (RewardCode reward : RewardCode.values()) {
            if (reward != RewardCode.MICAH_AVATAR) {
                handler.on(new BadgeProgressEvent.RewardUnlockedEvent(PROGRESSION_PLAYER, reward, NOW));
            }
        }

        verify(gateway, never()).send(any(Object.class));
    }
}
