package com.joutio.player.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant du profil d'un joueur ({@code profile:<joueur>}), unique dans l'event store. Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record PlayerProfileIdentifier(String value) implements Identifier {

    public PlayerProfileIdentifier {
        IdentifierProblems.requireValue(value, PlayerProfileIdentifier.class);
    }

    public static PlayerProfileIdentifier of(PlayerIdentifier playerId) {
        return new PlayerProfileIdentifier("profile:" + playerId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
