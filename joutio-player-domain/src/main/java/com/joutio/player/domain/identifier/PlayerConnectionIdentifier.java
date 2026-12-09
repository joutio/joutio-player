package com.joutio.player.domain.identifier;

import com.joutio.microservice.core.domain.exception.IdentifierProblems;
import org.jmolecules.ddd.types.Identifier;

/**
 * Identifiant d'une connexion du joueur (un appareil, un onglet), donné par le BFF. Jamais nul ni vide ; sérialisé
 * comme sa valeur, {@link #toString()} sert au routage d'Axon.
 */
public record PlayerConnectionIdentifier(String value) implements Identifier {

    public PlayerConnectionIdentifier {
        IdentifierProblems.requireValue(value, PlayerConnectionIdentifier.class);
    }

    @Override
    public String toString() {
        return value;
    }
}
