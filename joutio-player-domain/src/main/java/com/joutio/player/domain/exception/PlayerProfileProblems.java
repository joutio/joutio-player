package com.joutio.player.domain.exception;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.microservice.core.domain.exception.ProblemCategory;

import java.util.Map;

/** Refus d'une écriture du profil ou des réglages d'un joueur. */
public interface PlayerProfileProblems {

    class ProfileNotOwnerProblem extends PlayerProblem {
        public ProfileNotOwnerProblem(PlayerIdentifier playerId, PlayerIdentifier requestedBy) {
            super(playerId.value(), "urn:joutio:profile:notOwner",
                    ProblemCategory.PERMISSION,
                    "Profile update not allowed",
                    "Only the owner of the profile can update it",
                    Map.of("requestedBy", requestedBy.value()));
        }
    }

    class PseudonymTakenProblem extends PlayerProblem {
        public PseudonymTakenProblem(PlayerIdentifier playerId, Pseudonym pseudonym) {
            super(playerId.value(), "urn:joutio:profile:pseudonymTaken",
                    ProblemCategory.BUSINESS_INVALID_COMMAND,
                    "Pseudonym already taken",
                    "This pseudonym is already used by another player",
                    Map.of("pseudonym", pseudonym.value()));
        }
    }

    /** Aucun profil pour ce joueur : inconnu, compte supprimé, ou inscription pas encore recopiée. */
    class ProfileNotFoundProblem extends PlayerProblem {
        public ProfileNotFoundProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:profile:notFound",
                    ProblemCategory.BUSINESS_RESOURCE_MISSING,
                    "Profile not found",
                    "No profile exists for this player",
                    Map.of());
        }
    }
}
