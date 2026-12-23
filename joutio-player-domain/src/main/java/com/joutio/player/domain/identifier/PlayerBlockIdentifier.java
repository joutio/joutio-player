package com.joutio.player.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant du blocage d'un joueur par un autre ({@code block:<bloqueur>:<bloqué>}). Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record PlayerBlockIdentifier(String value) implements Identifier {

    public PlayerBlockIdentifier {
        IdentifierProblems.requireValue(value, PlayerBlockIdentifier.class);
    }

    public static PlayerBlockIdentifier between(PlayerIdentifier blockerId, PlayerIdentifier blockedId) {
        return new PlayerBlockIdentifier("block:" + blockerId.value() + ":" + blockedId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
