package com.joutio.player.domain.model;

import com.joutio.player.domain.identifier.TopicIdentifier;
import org.jmolecules.ddd.types.ValueObject;

/**
 * Le titre porté par un joueur : un palier de maîtrise dans un sujet, atteint chez progression (jugé par
 * le casier, {@link ReachedTitles#require}). Sans libellé : le client compose « palier · sujet » dans la langue du lecteur, si bien que le
 * titre suit le renommage du sujet.
 */
public record EquippedTitle(TopicIdentifier topicId, TitleTier tier) implements ValueObject {
}
