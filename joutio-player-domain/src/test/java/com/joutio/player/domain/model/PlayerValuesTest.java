package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Les valeurs du profil et des réglages se valident à leur construction. */
class PlayerValuesTest {

    @ParameterizedTest
    @ValueSource(strings = {"Ada", "Player_one", "a12345678901234567890"})
    void pseudonym_acceptsItsShape(String candidate) {
        boolean expected = candidate.length() <= Pseudonym.MAX_LENGTH;
        assertEquals(expected, Pseudonym.isValid(candidate));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Ab", "1abc", "_abc", "ab cd", "Adé"})
    void pseudonym_rejectsAnythingElse(String candidate) {
        assertFalse(Pseudonym.isValid(candidate));
        assertThrows(PlayerValueProblems.PseudonymInvalidProblem.class, () -> new Pseudonym(candidate));
    }

    @Test
    void pseudonym_keyIgnoresTheCase() {
        assertEquals(new Pseudonym("ada").key(), new Pseudonym("ADA").key());
    }

    @Test
    void proposedPseudonym_isDeterministic_andDiffersByAttempt() {
        PlayerIdentifier player = new PlayerIdentifier("user-1");

        assertEquals(Pseudonym.proposedFor(player, 0), Pseudonym.proposedFor(player, 0));
        assertNotEquals(Pseudonym.proposedFor(player, 0), Pseudonym.proposedFor(player, 1));
        String proposed = Pseudonym.proposedFor(player, 3).value();
        assertTrue(proposed.matches("[A-Z][a-z]+[A-Z][a-z]+[1-9][0-9]"), proposed);
    }

    @Test
    void bio_isTrimmed_andBounded() {
        assertEquals("Hello", new PlayerBio("  Hello ").value());
        assertThrows(PlayerValueProblems.BioEmptyProblem.class, () -> new PlayerBio(" "));
        assertThrows(PlayerValueProblems.BioTooLongProblem.class, () -> new PlayerBio("x".repeat(301)));
    }

    @Test
    void avatarOptions_areBounded() {
        assertThrows(PlayerValueProblems.AvatarOptionsEmptyProblem.class, () -> new AvatarOptions(""));
        assertThrows(PlayerValueProblems.AvatarOptionsTooLongProblem.class, () -> new AvatarOptions("x".repeat(2001)));
    }

    @Test
    void country_isAnUpperCaseIsoCode() {
        assertEquals("FR", new CountryCode(" fr ").value());
        assertThrows(PlayerValueProblems.InvalidCountryProblem.class, () -> new CountryCode("ZZ"));
        assertThrows(PlayerValueProblems.InvalidCountryProblem.class, () -> new CountryCode("FRA"));
    }

    @Test
    void bannerUrl_isBounded() {
        assertThrows(PlayerValueProblems.BannerUrlEmptyProblem.class, () -> new BannerUrl(" "));
        assertThrows(PlayerValueProblems.BannerUrlTooLongProblem.class, () -> new BannerUrl("x".repeat(1025)));
    }

    @Test
    void titleTier_isAnUpperCaseCode() {
        assertEquals("PLATINE", new TitleTier("PLATINE").value());
        assertThrows(PlayerValueProblems.EquippedTitleInvalidProblem.class, () -> new TitleTier("gold"));
    }

    @Test
    void interests_areCanonical_unique_andThreeAtMost() {
        assertEquals("HISTORY", new InterestCode(" history ").value());
        assertThrows(PlayerValueProblems.InvalidInterestsProblem.class, () -> new InterestCode("SCIENCE-1"));
        assertThrows(PlayerValueProblems.InvalidInterestsProblem.class, () -> new PlayerInterests(List.of(
                new InterestCode("SCIENCE"),
                new InterestCode("science"))));
        assertThrows(PlayerValueProblems.InvalidInterestsProblem.class, () -> new PlayerInterests(List.of(
                new InterestCode("A"),
                new InterestCode("B"),
                new InterestCode("C"),
                new InterestCode("D"))));
        assertTrue(PlayerInterests.none().codes().isEmpty());
    }
}
