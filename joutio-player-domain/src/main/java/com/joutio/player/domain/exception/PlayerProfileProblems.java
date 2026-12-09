package com.joutio.player.domain.exception;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.ProfileRules;
import com.joutio.microservice.core.domain.exception.ProblemCategory;

import java.util.Map;

/** Refus d'une écriture du profil ou des réglages d'un joueur. */
public interface PlayerProfileProblems {

    class ProfileNotFoundProblem extends PlayerProblem {
        public ProfileNotFoundProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:profile:notFound",
                    ProblemCategory.BUSINESS_RESOURCE_MISSING,
                    "Profile not found",
                    "The profile " + playerId.value() + " was not found", null);
        }
    }

    class ProfileNotOwnerProblem extends PlayerProblem {
        public ProfileNotOwnerProblem(PlayerIdentifier playerId, PlayerIdentifier requestedBy) {
            super(playerId.value(), "urn:joutio:profile:notOwner",
                    ProblemCategory.PERMISSION,
                    "Profile update not allowed",
                    "Only the owner of the profile can update it",
                    Map.of("requestedBy", requestedBy.value()));
        }
    }

    class PseudonymBlankProblem extends PlayerProblem {
        public PseudonymBlankProblem(PlayerIdentifier playerId, String pseudonym) {
            super(playerId.value(), "urn:joutio:profile:blankPseudonym",
                    ProblemCategory.VALIDATION,
                    "Pseudonym is required",
                    "The pseudonym must not be blank",
                    Map.of("pseudonym", String.valueOf(pseudonym)));
        }
    }

    class PseudonymInvalidProblem extends PlayerProblem {
        public PseudonymInvalidProblem(PlayerIdentifier playerId, String pseudonym) {
            super(playerId.value(), "urn:joutio:profile:pseudonymInvalid",
                    ProblemCategory.VALIDATION,
                    "Invalid pseudonym",
                    "The pseudonym must be " + ProfileRules.MIN_PSEUDONYM_CHARS + " to "
                            + ProfileRules.MAX_PSEUDONYM_CHARS
                            + " characters: letters, digits or underscore, starting with a letter",
                    Map.of("pseudonym", pseudonym == null ? "" : pseudonym));
        }
    }

    class PseudonymTakenProblem extends PlayerProblem {
        public PseudonymTakenProblem(PlayerIdentifier playerId, String pseudonym) {
            super(playerId.value(), "urn:joutio:profile:pseudonymTaken",
                    ProblemCategory.BUSINESS_INVALID_COMMAND,
                    "Pseudonym already taken",
                    "This pseudonym is already used by another player",
                    Map.of("pseudonym", String.valueOf(pseudonym)));
        }
    }

    class BioTooLongProblem extends PlayerProblem {
        public BioTooLongProblem(PlayerIdentifier playerId, String bio) {
            super(playerId.value(), "urn:joutio:profile:bioTooLong",
                    ProblemCategory.VALIDATION,
                    "Bio too long",
                    "The bio must not exceed " + ProfileRules.MAX_BIO_LENGTH + " characters",
                    Map.of("bio", bio));
        }
    }

    class InvalidCountryProblem extends PlayerProblem {
        public InvalidCountryProblem(PlayerIdentifier playerId, String country) {
            super(playerId.value(), "urn:joutio:profile:invalidCountry",
                    ProblemCategory.VALIDATION,
                    "Invalid country",
                    "The country must be an ISO 3166-1 alpha-2 code",
                    Map.of("country", country));
        }
    }

    class AvatarOptionsTooLongProblem extends PlayerProblem {
        public AvatarOptionsTooLongProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:profile:avatarOptionsTooLong",
                    ProblemCategory.VALIDATION,
                    "Avatar options too long",
                    "The avatar options must not exceed " + ProfileRules.MAX_AVATAR_OPTIONS_LENGTH + " characters",
                    null);
        }
    }

    class BannerUrlTooLongProblem extends PlayerProblem {
        public BannerUrlTooLongProblem(PlayerIdentifier playerId) {
            super(playerId.value(), "urn:joutio:profile:bannerUrlTooLong",
                    ProblemCategory.VALIDATION,
                    "Banner URL too long",
                    "The banner URL must not exceed " + ProfileRules.MAX_BANNER_URL_LENGTH + " characters",
                    null);
        }
    }

    /** Centres d'intérêt invalides : plus de 3, doublon, code vide ou mal formé. */
    class InvalidInterestsProblem extends PlayerProblem {
        public InvalidInterestsProblem(PlayerIdentifier playerId, String detail) {
            super(playerId.value(), "urn:joutio:profile:invalidInterests",
                    ProblemCategory.VALIDATION,
                    "Invalid interests",
                    detail,
                    null);
        }
    }

    /** Palier de titre porté mal formé. */
    class EquippedTitleInvalidProblem extends PlayerProblem {
        public EquippedTitleInvalidProblem(PlayerIdentifier playerId, String tier) {
            super(playerId.value(), "urn:joutio:profile:invalidEquippedTitle",
                    ProblemCategory.VALIDATION,
                    "Invalid title",
                    "The equipped title tier must be an uppercase tier code",
                    Map.of("tier", String.valueOf(tier)));
        }
    }
}
