package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerLockerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerAvatar;
import com.joutio.player.domain.model.TitleTier;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;

/**
 * Le casier d'un joueur : ce qu'il porte, envoyé par le joueur lui-même, et ce qu'il possède, traduit des faits des
 * autres contextes par player. Sans instant : le handler le fixe.
 */
public sealed interface PlayerLockerCommand {

    PlayerLockerIdentifier lockerId();

    PlayerIdentifier playerId();

    /** Le joueur porte cet avatar (style et traits). */
    @Command
    record WearAvatarCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                             PlayerIdentifier playerId,
                             PlayerAvatar avatar) implements PlayerLockerCommand {

        public static WearAvatarCommand of(PlayerIdentifier playerId, PlayerAvatar avatar) {
            return new WearAvatarCommand(PlayerLockerIdentifier.of(playerId), playerId, avatar);
        }
    }

    /** Le joueur ôte son avatar : les initiales. */
    @Command
    record TakeOffAvatarCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                                PlayerIdentifier playerId) implements PlayerLockerCommand {

        public static TakeOffAvatarCommand of(PlayerIdentifier playerId) {
            return new TakeOffAvatarCommand(PlayerLockerIdentifier.of(playerId), playerId);
        }
    }

    /** Le joueur porte ce titre : un palier atteint dans un sujet. */
    @Command
    record WearTitleCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                            PlayerIdentifier playerId,
                            EquippedTitle title) implements PlayerLockerCommand {

        public static WearTitleCommand of(PlayerIdentifier playerId, EquippedTitle title) {
            return new WearTitleCommand(PlayerLockerIdentifier.of(playerId), playerId, title);
        }
    }

    /** Le joueur ôte son titre. */
    @Command
    record TakeOffTitleCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                               PlayerIdentifier playerId) implements PlayerLockerCommand {

        public static TakeOffTitleCommand of(PlayerIdentifier playerId) {
            return new TakeOffTitleCommand(PlayerLockerIdentifier.of(playerId), playerId);
        }
    }

    /** Traduction : le Premium du joueur commence (identity). */
    @Command
    record GrantPremiumCosmeticsCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                                        PlayerIdentifier playerId) implements PlayerLockerCommand {

        public static GrantPremiumCosmeticsCommand of(PlayerIdentifier playerId) {
            return new GrantPremiumCosmeticsCommand(PlayerLockerIdentifier.of(playerId), playerId);
        }
    }

    /** Traduction : le Premium du joueur est retiré ou échu (identity). */
    @Command
    record WithdrawPremiumCosmeticsCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                                           PlayerIdentifier playerId) implements PlayerLockerCommand {

        public static WithdrawPremiumCosmeticsCommand of(PlayerIdentifier playerId) {
            return new WithdrawPremiumCosmeticsCommand(PlayerLockerIdentifier.of(playerId), playerId);
        }
    }

    /** Traduction : une récompense de progression débloque ce style, pour toujours. */
    @Command
    record AddRewardStyleCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                                 PlayerIdentifier playerId,
                                 AvatarStyle style) implements PlayerLockerCommand {

        public static AddRewardStyleCommand of(PlayerIdentifier playerId, AvatarStyle style) {
            return new AddRewardStyleCommand(PlayerLockerIdentifier.of(playerId), playerId, style);
        }
    }

    /** Traduction : un palier de maîtrise atteint dans un sujet (progression) devient un titre à porter. */
    @Command
    record AddReachedTitleCommand(@TargetAggregateIdentifier PlayerLockerIdentifier lockerId,
                                  PlayerIdentifier playerId,
                                  TopicIdentifier topicId,
                                  TitleTier tier) implements PlayerLockerCommand {

        public static AddReachedTitleCommand of(PlayerIdentifier playerId, TopicIdentifier topicId, TitleTier tier) {
            return new AddReachedTitleCommand(PlayerLockerIdentifier.of(playerId), playerId, topicId, tier);
        }
    }
}
