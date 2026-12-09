package com.joutio.player.domain.exception;

import com.joutio.microservice.core.domain.exception.BaseProblem;
import com.joutio.microservice.core.domain.exception.ProblemCategory;
import java.util.Map;

/** Les valeurs refusées du profil et des réglages : elles ne nomment pas le joueur, qui n'est pas encore connu. */
public final class PlayerValueProblems {

    private PlayerValueProblems() {
    }

    public static class PseudonymInvalidProblem extends BaseProblem {
        public PseudonymInvalidProblem(String pseudonym, int minLength, int maxLength) {
            super(
                    "urn:joutio:profile:pseudonymInvalid",
                    ProblemCategory.VALIDATION,
                    "Invalid pseudonym",
                    "The pseudonym must be " + minLength + " to " + maxLength
                            + " characters: letters, digits or underscore, starting with a letter",
                    Map.of("pseudonym", String.valueOf(pseudonym)));
        }
    }

    public static class AvatarOptionsEmptyProblem extends BaseProblem {
        public AvatarOptionsEmptyProblem() {
            super(
                    "urn:joutio:profile:avatarOptionsEmpty",
                    ProblemCategory.VALIDATION,
                    "Avatar options cannot be empty",
                    "Empty avatar options restore the default avatar, they are not kept",
                    Map.of());
        }
    }

    public static class AvatarOptionsTooLongProblem extends BaseProblem {
        public AvatarOptionsTooLongProblem(int maxLength) {
            super(
                    "urn:joutio:profile:avatarOptionsTooLong",
                    ProblemCategory.VALIDATION,
                    "Avatar options too long",
                    "The avatar options must not exceed " + maxLength + " characters",
                    Map.of());
        }
    }

    public static class BioEmptyProblem extends BaseProblem {
        public BioEmptyProblem() {
            super(
                    "urn:joutio:profile:bioEmpty",
                    ProblemCategory.VALIDATION,
                    "Bio cannot be empty",
                    "An empty bio is removed, not kept",
                    Map.of());
        }
    }

    public static class BioTooLongProblem extends BaseProblem {
        public BioTooLongProblem(int maxLength) {
            super(
                    "urn:joutio:profile:bioTooLong",
                    ProblemCategory.VALIDATION,
                    "Bio too long",
                    "The bio must not exceed " + maxLength + " characters",
                    Map.of());
        }
    }

    public static class InvalidCountryProblem extends BaseProblem {
        public InvalidCountryProblem(String country) {
            super(
                    "urn:joutio:profile:invalidCountry",
                    ProblemCategory.VALIDATION,
                    "Invalid country",
                    "The country must be an ISO 3166-1 alpha-2 code",
                    Map.of("country", String.valueOf(country)));
        }
    }

    public static class BannerUrlEmptyProblem extends BaseProblem {
        public BannerUrlEmptyProblem() {
            super(
                    "urn:joutio:profile:bannerUrlEmpty",
                    ProblemCategory.VALIDATION,
                    "Banner URL cannot be empty",
                    "An empty banner URL is removed, not kept",
                    Map.of());
        }
    }

    public static class BannerUrlTooLongProblem extends BaseProblem {
        public BannerUrlTooLongProblem(int maxLength) {
            super(
                    "urn:joutio:profile:bannerUrlTooLong",
                    ProblemCategory.VALIDATION,
                    "Banner URL too long",
                    "The banner URL must not exceed " + maxLength + " characters",
                    Map.of());
        }
    }

    public static class EquippedTitleInvalidProblem extends BaseProblem {
        public EquippedTitleInvalidProblem(String tier) {
            super(
                    "urn:joutio:profile:invalidEquippedTitle",
                    ProblemCategory.VALIDATION,
                    "Invalid title",
                    "The equipped title tier must be an uppercase tier code",
                    Map.of("tier", String.valueOf(tier)));
        }
    }

    public static class InvalidInterestsProblem extends BaseProblem {
        public InvalidInterestsProblem(String detail) {
            super(
                    "urn:joutio:profile:invalidInterests",
                    ProblemCategory.VALIDATION,
                    "Invalid interests",
                    detail,
                    Map.of());
        }
    }
}
