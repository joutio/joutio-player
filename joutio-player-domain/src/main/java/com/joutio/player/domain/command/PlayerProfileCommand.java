package com.joutio.player.domain.command;

import com.joutio.player.domain.model.PlayerProfilePatch;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Le profil public d'un joueur, identifié par {@code profile:<userId>} ({@link #profileId}). */
public interface PlayerProfileCommand {

    static String profileId(String userId) {
        return "profile:" + userId;
    }

    /** Création idempotente, à l'inscription du joueur (identity) ou pour le compte système. */
    record CreatePlayerProfileCommand(@TargetAggregateIdentifier String profileId, String userId,
                                      String initialPseudonym) implements PlayerProfileCommand {

        public static CreatePlayerProfileCommand of(String userId, String initialPseudonym) {
            return new CreatePlayerProfileCommand(PlayerProfileCommand.profileId(userId), userId, initialPseudonym);
        }
    }

    /** Édition par le joueur lui-même ({@code requestedBy}), par correctif. */
    record EditPlayerProfileCommand(@TargetAggregateIdentifier String profileId, String userId, String requestedBy,
                                    PlayerProfilePatch patch) implements PlayerProfileCommand {

        public static EditPlayerProfileCommand of(String userId, String requestedBy, PlayerProfilePatch patch) {
            return new EditPlayerProfileCommand(PlayerProfileCommand.profileId(userId), userId, requestedBy, patch);
        }
    }
}
