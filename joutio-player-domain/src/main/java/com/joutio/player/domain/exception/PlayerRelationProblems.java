package com.joutio.player.domain.exception;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.microservice.core.domain.exception.ProblemCategory;

/** Refus d'un suivi ou d'un blocage. */
public interface PlayerRelationProblems {

    class CannotFollowSelfProblem extends PlayerProblem {
        public CannotFollowSelfProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:player:followSelf", ProblemCategory.BUSINESS_INVALID_COMMAND,
                    "Cannot follow yourself", "A player cannot follow themselves", null);
        }
    }

    class CannotBlockSelfProblem extends PlayerProblem {
        public CannotBlockSelfProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:player:blockSelf", ProblemCategory.BUSINESS_INVALID_COMMAND,
                    "Cannot block yourself", "A player cannot block themselves", null);
        }
    }

    /** Refus générique d'une action envers un joueur en relation de blocage : il ne dit pas qui a bloqué qui. */
    class PlayerUnavailableProblem extends PlayerProblem {
        public PlayerUnavailableProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:player:unavailable", ProblemCategory.PERMISSION,
                    "Player unavailable", "This action is not available with this player", null);
        }
    }
}
