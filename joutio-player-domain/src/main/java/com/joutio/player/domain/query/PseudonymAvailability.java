package com.joutio.player.domain.query;

import com.joutio.player.domain.model.ProfileRules;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * Résultat de la vérification d'un pseudonyme en saisie.
 *
 * @param valid     respecte {@link ProfileRules#PSEUDONYM_PATTERN}
 * @param available libre, ou déjà détenu par le joueur qui vérifie
 */
@QueryModel
public record PseudonymAvailability(String pseudonym, boolean valid, boolean available) {
}
