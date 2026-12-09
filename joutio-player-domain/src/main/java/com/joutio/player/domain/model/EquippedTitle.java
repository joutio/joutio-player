package com.joutio.player.domain.model;

import com.joutio.player.domain.identifier.TopicIdentifier;
import org.jmolecules.ddd.types.ValueObject;

/**
 * Le titre porté par un joueur : un palier de maîtrise dans un sujet, débloqué chez progression (vérifié par le BFF qui
 * prépare la commande). Sans libellé : le client compose « palier · sujet » dans la langue du lecteur, si bien que le
 * titre suit le renommage du sujet.
 *
 * @param tier palier de maîtrise ({@code MasteryTier} de progression, dont player ne dépend pas)
 */
public record EquippedTitle(TopicIdentifier topicId, String tier) implements ValueObject {
}
