package com.joutio.player.domain.exception;

/** Refus d'un suivi ou d'un blocage. */
public interface RelationProblems {

    class CannotFollowSelfProblem extends ProfileProblem {
        public CannotFollowSelfProblem(String userId) {
            super(userId, "urn:joutio:player:followSelf", "Cannot follow yourself",
                    "A player cannot follow themselves");
        }
    }

    class CannotBlockSelfProblem extends ProfileProblem {
        public CannotBlockSelfProblem(String userId) {
            super(userId, "urn:joutio:player:blockSelf", "Cannot block yourself",
                    "A player cannot block themselves");
        }
    }
}
