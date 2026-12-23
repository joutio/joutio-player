package com.joutio.player.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;
import org.jspecify.annotations.NonNull;

/** Identifiant des réglages d'un joueur ({@code settings:<joueur>}), unique dans l'event store. Jamais nul ni vide ; sérialisé comme sa valeur, {@link #toString()} sert au routage d'Axon. */
public record PlayerSettingsIdentifier(String value) implements Identifier {

    public PlayerSettingsIdentifier {
        IdentifierProblems.requireValue(value, PlayerSettingsIdentifier.class);
    }

    public static PlayerSettingsIdentifier of(PlayerIdentifier playerId) {
        return new PlayerSettingsIdentifier("settings:" + playerId.value());
    }

    @NonNull
    @Override
    public String toString() {
        return value;
    }
}
