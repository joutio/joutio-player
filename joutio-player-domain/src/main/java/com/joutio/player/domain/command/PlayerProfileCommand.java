package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerProfileIdentifier;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.Pseudonym;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;
import org.jspecify.annotations.Nullable;


/**
 * Le profil public d'un joueur : une commande par champ, envoyée par le joueur lui-même ({@code requestedBy}). La
 * création et le pseudonyme réservent le pseudonyme ({@code PseudonymClaimPort}, reçu par l'agrégat).
 */
public sealed interface PlayerProfileCommand {

    PlayerProfileIdentifier profileId();

    /**
     * Création idempotente, à l'inscription (identity) ou pour le compte système ; le pseudonyme proposé est réservé,
     * ou remplacé s'il est pris.
     */
    @Command
    record CreatePlayerProfileCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                      PlayerIdentifier playerId,
                                      Pseudonym proposedPseudonym) implements PlayerProfileCommand {

        public static CreatePlayerProfileCommand of(PlayerIdentifier playerId,
                                                    Pseudonym proposedPseudonym) {
            return new CreatePlayerProfileCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    proposedPseudonym);
        }
    }

    /** Nouveau pseudonyme, réservé avant le fait ; l'ancien est rendu. */
    @Command
    record UpdatePlayerPseudonymCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                        PlayerIdentifier playerId,
                                        PlayerIdentifier requestedBy,
                                        Pseudonym pseudonym) implements PlayerProfileCommand {

        public static UpdatePlayerPseudonymCommand of(PlayerIdentifier playerId,
                                                      PlayerIdentifier requestedBy,
                                                      Pseudonym pseudonym) {
            return new UpdatePlayerPseudonymCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    pseudonym);
        }
    }

    /** Nulle : bio retirée. */
    @Command
    record UpdatePlayerBioCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                  PlayerIdentifier playerId,
                                  PlayerIdentifier requestedBy,
                                  @Nullable PlayerBio bio) implements PlayerProfileCommand {

        public static UpdatePlayerBioCommand of(PlayerIdentifier playerId,
                                                PlayerIdentifier requestedBy,
                                                @Nullable PlayerBio bio) {
            return new UpdatePlayerBioCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    bio);
        }
    }

    /** Nul : pays retiré. */
    @Command
    record UpdatePlayerCountryCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                      PlayerIdentifier playerId,
                                      PlayerIdentifier requestedBy,
                                      @Nullable CountryCode country) implements PlayerProfileCommand {

        public static UpdatePlayerCountryCommand of(PlayerIdentifier playerId,
                                                    PlayerIdentifier requestedBy,
                                                    @Nullable CountryCode country) {
            return new UpdatePlayerCountryCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    country);
        }
    }

    /** Nulle : bannière retirée. */
    @Command
    record UpdatePlayerBannerCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                     PlayerIdentifier playerId,
                                     PlayerIdentifier requestedBy,
                                     @Nullable BannerUrl bannerUrl) implements PlayerProfileCommand {

        public static UpdatePlayerBannerCommand of(PlayerIdentifier playerId,
                                                   PlayerIdentifier requestedBy,
                                                   @Nullable BannerUrl bannerUrl) {
            return new UpdatePlayerBannerCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    bannerUrl);
        }
    }
}
