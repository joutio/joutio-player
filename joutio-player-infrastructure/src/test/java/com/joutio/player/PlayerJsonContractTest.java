package com.joutio.player;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.joutio.microservice.autoconfigure.jackson.JoutioJMoleculesModule;
import com.joutio.microservice.core.domain.model.i18n.Language;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.InterestCode;
import com.joutio.player.domain.model.PlayerInterests;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.model.TitleTier;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.PlayerSettings;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Les value objects voyagent comme leur valeur (bus, event store, REST), dans les deux sens. */
class PlayerJsonContractTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("p-1");

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JoutioJMoleculesModule())
            .registerModule(new JavaTimeModule());

    @Test
    void profile_isWrittenAndReadWithPlainValues() throws Exception {
        EquippedTitle title = new EquippedTitle(new TopicIdentifier("topic-1"), new TitleTier("OR"));
        PlayerProfile profile = new PlayerProfile(
                PLAYER,
                new Pseudonym("Ada"),
                null,
                null,
                new CountryCode("FR"),
                null,
                title,
                3);

        JsonNode json = mapper.valueToTree(profile);

        assertEquals("Ada", json.get("pseudonym").asText());
        assertEquals("FR", json.get("country").asText());
        assertTrue(json.get("bio").isNull());
        assertEquals("OR", json.get("equippedTitle").get("tier").asText());
        assertEquals(profile, mapper.treeToValue(json, PlayerProfile.class));
    }

    @Test
    void interests_areWrittenAndReadAsCodes() throws Exception {
        PlayerInterests interests = new PlayerInterests(List.of(
                new InterestCode("SCIENCE"),
                new InterestCode("HISTORY")));
        PlayerSettings settings = new PlayerSettings(PLAYER, Language.EN, interests, false, null, 1);

        JsonNode json = mapper.valueToTree(settings);

        assertEquals("SCIENCE", json.get("interests").get(0).asText());
        assertEquals("HISTORY", json.get("interests").get(1).asText());
        assertEquals(settings, mapper.treeToValue(json, PlayerSettings.class));
    }
}
