package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerLockerProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Les règles du casier : l'accès aux styles d'avatar et les titres atteints. */
class LockerTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("topic-1");

    @Test
    void theBaseStyle_isFree() {
        assertEquals(AvatarStyleState.AVAILABLE, LockerStyles.none().stateOf(AvatarStyle.BASE));
        assertDoesNotThrow(() -> LockerStyles.none().require(PLAYER, AvatarStyle.BASE));
    }

    @Test
    void micah_isUnlockedByItsRewardOrByPremium() {
        assertEquals(AvatarStyleState.REWARD_LOCKED, LockerStyles.none().stateOf(AvatarStyle.MICAH));
        assertThrows(PlayerLockerProblems.AvatarStyleLockedProblem.class,
                () -> LockerStyles.none().require(PLAYER, AvatarStyle.MICAH));
        assertEquals(AvatarStyleState.AVAILABLE,
                LockerStyles.none().withRewarded(AvatarStyle.MICAH).stateOf(AvatarStyle.MICAH));
        assertEquals(AvatarStyleState.AVAILABLE, LockerStyles.none().withPremium(true).stateOf(AvatarStyle.MICAH));
    }

    @Test
    void loreleiAndNotionists_requirePremium_andCloseWithIt() {
        LockerStyles rewarded = new LockerStyles(Set.of(AvatarStyle.MICAH), false);
        assertThrows(PlayerLockerProblems.PremiumRequiredProblem.class,
                () -> rewarded.require(PLAYER, AvatarStyle.LORELEI));
        LockerStyles premium = rewarded.withPremium(true);
        assertDoesNotThrow(() -> premium.require(PLAYER, AvatarStyle.NOTIONISTS));
        assertEquals(AvatarStyleState.PREMIUM_LOCKED, premium.withPremium(false).stateOf(AvatarStyle.NOTIONISTS));
        assertEquals(AvatarStyleState.AVAILABLE, premium.withPremium(false).stateOf(AvatarStyle.MICAH));
    }

    @Test
    void everyStyle_isListedInCatalogOrder() {
        assertEquals(AvatarStyle.values().length, LockerStyles.none().all().size());
        assertEquals(AvatarStyle.BASE, LockerStyles.none().all().getFirst().style());
    }

    @Test
    void aTitle_requiresItsTierReachedInItsTopic() {
        ReachedTitles reached = ReachedTitles.none()
                .with(TOPIC, new TitleTier("BRONZE"))
                .with(TOPIC, new TitleTier("ARGENT"));
        assertDoesNotThrow(() -> reached.require(PLAYER, new EquippedTitle(TOPIC, new TitleTier("BRONZE"))));
        PlayerLockerProblems.TitleNotEarnedProblem refused = assertThrows(
                PlayerLockerProblems.TitleNotEarnedProblem.class,
                () -> reached.require(PLAYER, new EquippedTitle(TOPIC, new TitleTier("OR"))));
        assertEquals("ARGENT", refused.getContext().get("reachedGrade"));
    }

    @Test
    void aTitle_inAnUnplayedTopic_reportsNoTier() {
        PlayerLockerProblems.TitleNotEarnedProblem refused = assertThrows(
                PlayerLockerProblems.TitleNotEarnedProblem.class,
                () -> ReachedTitles.none().require(PLAYER, new EquippedTitle(TOPIC, new TitleTier("BRONZE"))));
        assertEquals("NONE", refused.getContext().get("reachedGrade"));
    }
}
