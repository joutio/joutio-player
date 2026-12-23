package com.joutio.player.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant du suivi d'un joueur par un autre ({@code follow:<suiveur>:<suivi>}). Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record PlayerFollowIdentifier(String value) implements Identifier {

    public PlayerFollowIdentifier {
        IdentifierProblems.requireValue(value, PlayerFollowIdentifier.class);
    }

    public static PlayerFollowIdentifier between(PlayerIdentifier followerId, PlayerIdentifier followedId) {
        return new PlayerFollowIdentifier("follow:" + followerId.value() + ":" + followedId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
