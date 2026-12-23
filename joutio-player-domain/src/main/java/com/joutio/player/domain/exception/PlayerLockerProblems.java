package com.joutio.player.domain.exception;

import com.joutio.microservice.core.domain.exception.ProblemCategory;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.EquippedTitle;

import java.util.Map;

/** Refus de porter un cosmétique que le casier ne contient pas. */
public interface PlayerLockerProblems {

    /** Un style d'avatar qui se débloque par une récompense de progression, ni débloquée ni ouverte par le Premium. */
    class AvatarStyleLockedProblem extends PlayerProblem {
        public AvatarStyleLockedProblem(PlayerIdentifier playerId, AvatarStyle style) {
            super(playerId.value(), "urn:joutio:authorization:micahLocked",
                    ProblemCategory.PERMISSION,
                    "Avatar style locked",
                    "This avatar style is unlocked by a reward or Premium",
                    Map.of("style", style.name()));
        }
    }

    class PremiumRequiredProblem extends PlayerProblem {
        public PremiumRequiredProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:authorization:premiumRequired",
                    ProblemCategory.PERMISSION,
                    "Premium required",
                    "This feature is reserved for Premium accounts",
                    Map.of());
        }
    }

    /** Un titre dont le palier n'est pas atteint dans son sujet ; {@code reachedGrade} : le plus haut atteint. */
    class TitleNotEarnedProblem extends PlayerProblem {
        public TitleNotEarnedProblem(PlayerIdentifier playerId, EquippedTitle title, String reachedGrade) {
            super(playerId.value(), "urn:joutio:profile:titleNotEarned",
                    ProblemCategory.VALIDATION,
                    "Title not earned",
                    "The title has not been unlocked",
                    Map.of("topicId", title.topicId().value(),
                            "tier", title.tier().value(),
                            "reachedGrade", reachedGrade));
        }
    }
}
