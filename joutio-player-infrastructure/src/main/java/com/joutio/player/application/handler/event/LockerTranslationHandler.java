package com.joutio.player.application.handler.event;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.player.domain.command.PlayerLockerCommand;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.TitleTier;
import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.model.RewardCode;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * La couche de traduction du casier : les faits d'identity (Premium) et de progression (récompenses, paliers) deviennent
 * des commandes du casier, dans le langage de player. C'est ici, et seulement ici, qu'une récompense devient un style ;
 * progression ignore les styles, le casier ignore les badges. Les commandes sont sans effet si rien ne change : un
 * rejeu ne produit rien de plus.
 */
@Component
@ProcessingGroup("locker-translation")
public class LockerTranslationHandler {

    private final CommandGateway commandGateway;

    public LockerTranslationHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(UserEvent.UserPremiumGrantedEvent event) {
        commandGateway.send(PlayerLockerCommand.GrantPremiumCosmeticsCommand.of(playerOf(event.userId())));
    }

    @EventHandler
    public void on(UserEvent.UserPremiumRevokedEvent event) {
        commandGateway.send(PlayerLockerCommand.WithdrawPremiumCosmeticsCommand.of(playerOf(event.userId())));
    }

    @EventHandler
    public void on(UserEvent.UserPremiumExpiredEvent event) {
        commandGateway.send(PlayerLockerCommand.WithdrawPremiumCosmeticsCommand.of(playerOf(event.userId())));
    }

    /** La récompense Micah débloque le style Micah. */
    @EventHandler
    public void on(BadgeProgressEvent.RewardUnlockedEvent event) {
        if (event.reward() == RewardCode.MICAH_AVATAR) {
            commandGateway.send(PlayerLockerCommand.AddRewardStyleCommand.of(
                    new PlayerIdentifier(event.playerId().value()), AvatarStyle.MICAH));
        }
    }

    @EventHandler
    public void on(TopicProgressEvent.MasteryTierReachedEvent event) {
        commandGateway.send(PlayerLockerCommand.AddReachedTitleCommand.of(
                new PlayerIdentifier(event.playerId().value()),
                new TopicIdentifier(event.topicId().value()),
                new TitleTier(event.tier().name())));
    }

    private static PlayerIdentifier playerOf(UserIdentifier userId) {
        return new PlayerIdentifier(userId.value());
    }
}
