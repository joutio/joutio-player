package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerProfileIdentifier;
import com.joutio.player.domain.model.EquippedTitle;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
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
    record CreatePlayerProfileCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                      PlayerIdentifier playerId,
                                      String proposedPseudonym,
                                      Instant createdAt) implements PlayerProfileCommand {

        public static CreatePlayerProfileCommand of(PlayerIdentifier playerId,
                                                    String proposedPseudonym,
                                                    Instant createdAt) {
            return new CreatePlayerProfileCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    proposedPseudonym,
                    createdAt);
        }
    }

    /** Nouveau pseudonyme, réservé par {@code PlayerProfileCommandHandler} avant l'agrégat. */
    record UpdatePlayerPseudonymCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                        PlayerIdentifier playerId,
                                        PlayerIdentifier requestedBy,
                                        String pseudonym,
                                        Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerPseudonymCommand of(PlayerIdentifier playerId,
                                                      PlayerIdentifier requestedBy,
                                                      String pseudonym,
                                                      Instant updatedAt) {
            return new UpdatePlayerPseudonymCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    pseudonym,
                    updatedAt);
        }
    }

    /** Options DiceBear sérialisées ; nul ou vide : avatar par défaut. */
    record UpdatePlayerAvatarCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                     PlayerIdentifier playerId,
                                     PlayerIdentifier requestedBy,
                                     @Nullable String avatarOptions,
                                     Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerAvatarCommand of(PlayerIdentifier playerId,
                                                   PlayerIdentifier requestedBy,
                                                   String avatarOptions,
                                                   Instant updatedAt) {
            return new UpdatePlayerAvatarCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    avatarOptions,
                    updatedAt);
        }
    }

    /** Nulle ou vide : bio retirée. */
    record UpdatePlayerBioCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                  PlayerIdentifier playerId,
                                  PlayerIdentifier requestedBy,
                                  @Nullable String bio,
                                  Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerBioCommand of(PlayerIdentifier playerId,
                                                PlayerIdentifier requestedBy,
                                                String bio,
                                                Instant updatedAt) {
            return new UpdatePlayerBioCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    bio,
                    updatedAt);
        }
    }

    /** Code ISO 3166-1 alpha-2 en toute casse ; nul ou vide : pays retiré. */
    record UpdatePlayerCountryCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                      PlayerIdentifier playerId,
                                      PlayerIdentifier requestedBy,
                                      @Nullable String country,
                                      Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerCountryCommand of(PlayerIdentifier playerId,
                                                    PlayerIdentifier requestedBy,
                                                    String country,
                                                    Instant updatedAt) {
            return new UpdatePlayerCountryCommand(
                    PlayerProfileIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    country,
                    updatedAt);
        }
    }

    /** URL de la bannière ; nulle ou vide : bannière retirée. */
    record UpdatePlayerBannerCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                     PlayerIdentifier playerId,
                                     PlayerIdentifier requestedBy,
                                     @Nullable String bannerUrl,
                                     Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerBannerCommand of(PlayerIdentifier playerId,
                                                   PlayerIdentifier requestedBy,
                                                   String bannerUrl,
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
    record UpdatePlayerEquippedTitleCommand(@TargetAggregateIdentifier PlayerProfileIdentifier profileId,
                                            PlayerIdentifier playerId,
                                            PlayerIdentifier requestedBy,
                                            @Nullable EquippedTitle equippedTitle,
                                            Instant updatedAt) implements PlayerProfileCommand {

        public static UpdatePlayerEquippedTitleCommand of(PlayerIdentifier playerId,
                                                          PlayerIdentifier requestedBy,
                                                          EquippedTitle equippedTitle,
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
