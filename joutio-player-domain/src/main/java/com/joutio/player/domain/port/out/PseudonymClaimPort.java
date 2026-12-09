package com.joutio.player.domain.port.out;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.Pseudonym;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/**
 * Réservation des pseudonymes, sans tenir compte de la casse ({@link Pseudonym#key()}). Chaque écriture est
 * commitée dans sa propre transaction : un conflit n'interrompt pas celle de la commande, et une réservation rendue
 * après un échec le reste.
 */
@SecondaryPort
public interface PseudonymClaimPort {

    /** Réserve le pseudonyme pour le joueur ; vrai s'il est à lui (libre, ou déjà le sien). */
    boolean claim(Pseudonym pseudonym, PlayerIdentifier playerId);

    /** Rend le pseudonyme s'il appartient au joueur. */
    void release(Pseudonym pseudonym, PlayerIdentifier playerId);

    /** Libre, ou déjà détenu par le joueur. */
    boolean available(Pseudonym pseudonym, PlayerIdentifier playerId);

    /** Rend toutes les clés du joueur (suppression du compte). */
    void releaseAll(PlayerIdentifier playerId);
}
