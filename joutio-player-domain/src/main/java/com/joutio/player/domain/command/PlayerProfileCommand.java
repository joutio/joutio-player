package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerProfileIdentifier;
import com.joutio.player.domain.model.AvatarOptions;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.Pseudonym;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Le profil public d'un joueur : une commande par champ, envoyée par le joueur lui-même ({@code requestedBy}). La
 * création et le pseudonyme passent par {@code PlayerProfileCommandHandler} (application), qui réserve le pseudonyme ;
 * les autres vont à l'agrégat.
 */
public sealed interface PlayerProfileCommand {

    PlayerProfileIdentifier profileId();

    /**
     * Création idempotente, à l'inscription (identity) ou pour le compte système ; le pseudonyme proposé est réservé
     * par {@code PlayerProfileCommandHandler}, ou remplacé s'il est pris.
     */
    @Command
    record CreatePlayerProfileCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                      PlayerIdentifier playerId,
                                      Pseudonym proposedPseudonym,
                                      Instant createdAt) implements PlayerProfileCommand {

        public static CreatePlayerProfileCommand of(PlayerIdentifier playerId,
                                                    Pseudonym proposedPseudonym,
                                                    Instant createdAt) {
            return new CreatePlayerProfileCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    proposedPseudonym,
                    createdAt);
        }
    }

    /** Nouveau pseudonyme, réservé par {@code PlayerProfileCommandHandler} avant l'agrégat. */
    @Command
    record UpdatePlayerPseudonymCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                        PlayerIdentifier playerId,
                                        PlayerIdentifier requestedBy,
                                        Pseudonym pseudonym,
                                        Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerPseudonymCommand of(PlayerIdentifier playerId,
                                                      PlayerIdentifier requestedBy,
                                                      Pseudonym pseudonym,
                                                      Instant updatedAt) {
            return new UpdatePlayerPseudonymCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    pseudonym,
                    updatedAt);
        }
    }

    /** Options DiceBear ; nulles : avatar par défaut. */
    @Command
    record UpdatePlayerAvatarCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                     PlayerIdentifier playerId,
                                     PlayerIdentifier requestedBy,
                                     @Nullable AvatarOptions avatarOptions,
                                     Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerAvatarCommand of(PlayerIdentifier playerId,
                                                   PlayerIdentifier requestedBy,
                                                   @Nullable AvatarOptions avatarOptions,
                                                   Instant updatedAt) {
            return new UpdatePlayerAvatarCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    avatarOptions,
                    updatedAt);
        }
    }

    /** Nulle : bio retirée. */
    @Command
    record UpdatePlayerBioCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                  PlayerIdentifier playerId,
                                  PlayerIdentifier requestedBy,
                                  @Nullable PlayerBio bio,
                                  Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerBioCommand of(PlayerIdentifier playerId,
                                                PlayerIdentifier requestedBy,
                                                @Nullable PlayerBio bio,
                                                Instant updatedAt) {
            return new UpdatePlayerBioCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    bio,
                    updatedAt);
        }
    }

    /** Nul : pays retiré. */
    @Command
    record UpdatePlayerCountryCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                      PlayerIdentifier playerId,
                                      PlayerIdentifier requestedBy,
                                      @Nullable CountryCode country,
                                      Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerCountryCommand of(PlayerIdentifier playerId,
                                                    PlayerIdentifier requestedBy,
                                                    @Nullable CountryCode country,
                                                    Instant updatedAt) {
            return new UpdatePlayerCountryCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    country,
                    updatedAt);
        }
    }

    /** Nulle : bannière retirée. */
    @Command
    record UpdatePlayerBannerCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                     PlayerIdentifier playerId,
                                     PlayerIdentifier requestedBy,
                                     @Nullable BannerUrl bannerUrl,
                                     Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerBannerCommand of(PlayerIdentifier playerId,
                                                   PlayerIdentifier requestedBy,
                                                   @Nullable BannerUrl bannerUrl,
                                                   Instant updatedAt) {
            return new UpdatePlayerBannerCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    bannerUrl,
                    updatedAt);
        }
    }

    /** Titre porté, débloqué (vérifié par le BFF) ; nul : aucun. */
    @Command
    record UpdatePlayerEquippedTitleCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                            PlayerIdentifier playerId,
                                            PlayerIdentifier requestedBy,
                                            @Nullable EquippedTitle equippedTitle,
                                            Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerEquippedTitleCommand of(PlayerIdentifier playerId,
                                                          PlayerIdentifier requestedBy,
                                                          @Nullable EquippedTitle equippedTitle,
                                                          Instant updatedAt) {
            return new UpdatePlayerEquippedTitleCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    equippedTitle,
                    updatedAt);
        }
    }
}
