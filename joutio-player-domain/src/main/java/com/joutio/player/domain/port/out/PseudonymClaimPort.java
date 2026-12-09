package com.joutio.player.domain.port.out;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/**
 * Réservation des pseudonymes, sans tenir compte de la casse ({@code ProfileRules.pseudonymKey}). Chaque écriture est
 * commitée dans sa propre transaction : un conflit n'interrompt pas celle de la commande, et une réservation rendue
 * après un échec le reste.
 */
@SecondaryPort
public interface PseudonymClaimPort {

    /** Réserve la clé pour le joueur ; vrai si elle est à lui (libre, ou déjà la sienne). */
    boolean claim(String pseudonymKey, PlayerIdentifier playerId);

    /** Rend la clé si elle appartient au joueur. */
    void release(String pseudonymKey, PlayerIdentifier playerId);

    /** Libre, ou déjà détenue par le joueur. */
    boolean available(String pseudonymKey, PlayerIdentifier playerId);

    /** Rend toutes les clés du joueur (suppression du compte). */
    void releaseAll(PlayerIdentifier playerId);
}
