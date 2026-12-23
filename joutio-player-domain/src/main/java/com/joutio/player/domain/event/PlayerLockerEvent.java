package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerAvatar;
import com.joutio.player.domain.model.TitleTier;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;

/** Faits du casier d'un joueur : ce qu'il porte (repris par le profil public) et ce qu'il possède. */
public sealed interface PlayerLockerEvent extends DomainEvent {

    PlayerIdentifier playerId();

    record PlayerAvatarWornEvent(PlayerIdentifier playerId, PlayerAvatar avatar, Instant wornAt)
            implements PlayerLockerEvent {
    }

    record PlayerAvatarTakenOffEvent(PlayerIdentifier playerId, Instant takenOffAt) implements PlayerLockerEvent {
    }

    record PlayerTitleWornEvent(PlayerIdentifier playerId, EquippedTitle title, Instant wornAt)
            implements PlayerLockerEvent {
    }

    record PlayerTitleTakenOffEvent(PlayerIdentifier playerId, Instant takenOffAt) implements PlayerLockerEvent {
    }

    /** Le Premium ouvre ses styles. */
    record PremiumCosmeticsGrantedEvent(PlayerIdentifier playerId, Instant grantedAt) implements PlayerLockerEvent {
    }

    /** Le Premium ne les ouvre plus ; un style porté le reste, mais ne se choisit plus. */
    record PremiumCosmeticsWithdrawnEvent(PlayerIdentifier playerId, Instant withdrawnAt)
            implements PlayerLockerEvent {
    }

    /** Un style débloqué par une récompense. */
    record RewardStyleAddedEvent(PlayerIdentifier playerId, AvatarStyle style, Instant addedAt)
            implements PlayerLockerEvent {
    }

    /** Un palier atteint dans un sujet : un titre à porter. */
    record ReachedTitleAddedEvent(PlayerIdentifier playerId, TopicIdentifier topicId, TitleTier tier, Instant addedAt)
            implements PlayerLockerEvent {
    }
}
