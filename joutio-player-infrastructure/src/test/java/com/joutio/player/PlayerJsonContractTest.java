package com.joutio.player;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.joutio.microservice.autoconfigure.jackson.JoutioJMoleculesModule;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.model.TitleTier;
import com.joutio.player.domain.query.PlayerProfile;
import org.junit.jupiter.api.Test;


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
                true,
                false,
                3);

        JsonNode json = mapper.valueToTree(profile);

        assertEquals("Ada", json.get("pseudonym").asText());
        assertEquals("FR", json.get("country").asText());
        assertTrue(json.get("bio").isNull());
        assertEquals("OR", json.get("equippedTitle").get("tier").asText());
        assertEquals(profile, mapper.treeToValue(json, PlayerProfile.class));
    }
}
