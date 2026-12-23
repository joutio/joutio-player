package com.joutio.player.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant de la présence d'un joueur ({@code presence:<joueur>}), unique dans l'event store. Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record PlayerPresenceIdentifier(String value) implements Identifier {

    public PlayerPresenceIdentifier {
        IdentifierProblems.requireValue(value, PlayerPresenceIdentifier.class);
    }

    public static PlayerPresenceIdentifier of(PlayerIdentifier playerId) {
        return new PlayerPresenceIdentifier("presence:" + playerId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
