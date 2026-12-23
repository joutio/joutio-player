package com.joutio.player.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant du suivi d'un sujet par un joueur ({@code topic-follow:<joueur>:<sujet>}). Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record PlayerTopicFollowIdentifier(String value) implements Identifier {

    public PlayerTopicFollowIdentifier {
        IdentifierProblems.requireValue(value, PlayerTopicFollowIdentifier.class);
    }

    public static PlayerTopicFollowIdentifier between(PlayerIdentifier playerId, TopicIdentifier topicId) {
        return new PlayerTopicFollowIdentifier("topic-follow:" + playerId.value() + ":" + topicId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
