package com.joutio.player.domain.aggregate;

import com.joutio.axon.test.JoutioAxonMatchers;
import com.joutio.player.domain.command.PlayerProfileCommand.CreatePlayerProfileCommand;
import com.joutio.player.domain.command.PlayerProfileCommand.EditPlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent.PlayerProfileChangedEvent;
import com.joutio.player.domain.event.PlayerProfileEvent.PlayerProfileCreatedEvent;
import com.joutio.player.domain.exception.ProfileProblems;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.player.domain.model.PlayerProfilePatch;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PlayerProfileAggregateTest {

    private static final Instant NOW = Instant.parse("2026-09-20T10:00:00Z");
    private static final PlayerProfile ALPHA = PlayerProfile.of("user-1", "Alpha");

    private final AggregateTestFixture<PlayerProfileAggregate> fixture =
            new AggregateTestFixture<>(PlayerProfileAggregate.class);
    private final InMemoryClaims claims = new InMemoryClaims();

    @BeforeEach
    void registerClaims() {
        fixture.registerInjectableResource(claims);
    }

    /** Réservations en mémoire : clé normalisée → joueur. */
    static final class InMemoryClaims implements PseudonymClaimPort {
        final Map<String, String> owners = new HashMap<>();

        @Override
        public boolean claim(String key, String userId) {
            return userId.equals(owners.computeIfAbsent(key, _ -> userId));
        }

        @Override
        public void release(String key, String userId) {
            owners.remove(key, userId);
        }

        @Override
        public boolean available(String key, String userId) {
            String owner = owners.get(key);
            return owner == null || owner.equals(userId);
        }
    }

    @Test
    void create_claimsThePseudonym_once() {
        fixture.givenNoPriorActivity()
                .when(CreatePlayerProfileCommand.of("user-1", "Alpha"))
                .expectEventsMatching(only(PlayerProfileCreatedEvent.class,
                        event -> event.userId().equals("user-1") && event.profile().equals(ALPHA)));
        assertEquals("user-1", claims.owners.get("alpha"));

        fixture.given(created())
                .when(CreatePlayerProfileCommand.of("user-1", "Alpha"))
                .expectNoEvents();
    }

    @Test
    void create_withTakenPseudonym_drawsAnotherUniqueOne() {
        claims.owners.put("alpha", "user-2");
        fixture.givenNoPriorActivity()
                .when(CreatePlayerProfileCommand.of("user-1", "Alpha"))
                .expectEventsMatching(only(PlayerProfileCreatedEvent.class,
                        event -> !event.profile().pseudonym().equals("Alpha")));
    }

    @Test
    void create_withBlankPseudonym_isRejected() {
        fixture.givenNoPriorActivity()
                .when(CreatePlayerProfileCommand.of("user-1", " "))
                .expectException(ProfileProblems.PseudonymBlankProblem.class);
    }

    @Test
    void edit_emitsTheWholeProfile() {
        fixture.given(created())
                .when(edit(new PlayerProfilePatch(null, "{\"hair\":\"full\"}", "Hello", "fr", "https://b", "t1:OR")))
                .expectEventsMatching(only(PlayerProfileChangedEvent.class, event -> event.profile().equals(
                        new PlayerProfile("user-1", "Alpha", "{\"hair\":\"full\"}", "Hello", "FR", "https://b", "t1:OR",
                                1))));
    }

    @Test
    void edit_withoutChange_emitsNothing() {
        fixture.given(created()).when(edit(PlayerProfilePatch.pseudonym("Alpha"))).expectNoEvents();
        fixture.given(created()).when(edit(PlayerProfilePatch.bio(""))).expectNoEvents();
    }

    @Test
    void edit_emptyValues_clearOptionalFields() {
        fixture.given(created(), changed(new PlayerProfile("user-1", "Alpha", "{}", "Hello", "FR", "https://b", "t1:OR", 1)))
                .when(edit(new PlayerProfilePatch(null, "", "", "", "", "")))
                .expectEventsMatching(only(PlayerProfileChangedEvent.class,
                        event -> event.profile().equals(ALPHA.at(2))));
    }

    @Test
    void edit_byAnotherPlayer_isRejected() {
        fixture.given(created())
                .when(EditPlayerProfileCommand.of("user-1", "user-2", PlayerProfilePatch.bio("Hi")))
                .expectException(ProfileProblems.ProfileNotOwnerProblem.class);
    }

    @Test
    void rename_releasesThePreviousPseudonym() {
        claims.owners.put("alpha", "user-1");
        fixture.given(created())
                .when(edit(PlayerProfilePatch.pseudonym("Bravo")))
                .expectEventsMatching(only(PlayerProfileChangedEvent.class,
                        event -> event.profile().pseudonym().equals("Bravo")));
        assertEquals("user-1", claims.owners.get("bravo"));
        assertFalse(claims.owners.containsKey("alpha"));
    }

    @Test
    void rename_caseChangeOfOwnPseudonym_isAllowed() {
        claims.owners.put("alpha", "user-1");
        fixture.given(created())
                .when(edit(PlayerProfilePatch.pseudonym("ALPHA")))
                .expectEventsMatching(only(PlayerProfileChangedEvent.class,
                        event -> event.profile().pseudonym().equals("ALPHA")));
        assertEquals("user-1", claims.owners.get("alpha"));
    }

    @Test
    void rename_toATakenPseudonym_isRejected() {
        claims.owners.put("bravo", "user-2");
        fixture.given(created())
                .when(edit(PlayerProfilePatch.pseudonym("BRAVO")))
                .expectException(ProfileProblems.PseudonymTakenProblem.class);
    }

    @Test
    void rename_toAnInvalidPseudonym_isRejected() {
        for (String invalid : new String[]{"Ab", "1Alpha", "Él ève", ""}) {
            fixture.given(created())
                    .when(edit(PlayerProfilePatch.pseudonym(invalid)))
                    .expectException(ProfileProblems.PseudonymInvalidProblem.class);
        }
    }

    @Test
    void invalidFields_areRejected() {
        fixture.given(created()).when(edit(PlayerProfilePatch.bio("x".repeat(301))))
                .expectException(ProfileProblems.BioTooLongProblem.class);
        fixture.given(created()).when(edit(PlayerProfilePatch.country("France")))
                .expectException(ProfileProblems.InvalidCountryProblem.class);
        fixture.given(created()).when(edit(PlayerProfilePatch.country("ZZ")))
                .expectException(ProfileProblems.InvalidCountryProblem.class);
        fixture.given(created()).when(edit(PlayerProfilePatch.avatarOptions("x".repeat(2001))))
                .expectException(ProfileProblems.AvatarOptionsTooLongProblem.class);
        fixture.given(created()).when(edit(PlayerProfilePatch.bannerUrl("x".repeat(1025))))
                .expectException(ProfileProblems.BannerUrlTooLongProblem.class);
        fixture.given(created()).when(edit(PlayerProfilePatch.equippedTitle("no-tier")))
                .expectException(ProfileProblems.EquippedTitleInvalidProblem.class);
        fixture.given(created()).when(edit(PlayerProfilePatch.equippedTitle("t:" + "A".repeat(130))))
                .expectException(ProfileProblems.EquippedTitleTooLongProblem.class);
    }

    private static EditPlayerProfileCommand edit(PlayerProfilePatch patch) {
        return EditPlayerProfileCommand.of("user-1", "user-1", patch);
    }

    private static PlayerProfileCreatedEvent created() {
        return new PlayerProfileCreatedEvent("user-1", ALPHA, NOW);
    }

    private static PlayerProfileChangedEvent changed(PlayerProfile profile) {
        return new PlayerProfileChangedEvent("user-1", profile, NOW);
    }

    @SuppressWarnings("unchecked")
    static <T> org.hamcrest.Matcher<? extends java.util.List<? super org.axonframework.eventhandling.EventMessage<?>>> only(
            Class<T> type, Predicate<T> predicate) {
        return JoutioAxonMatchers.singlePayloadMatching(type, payload -> predicate.test((T) payload));
    }
}
