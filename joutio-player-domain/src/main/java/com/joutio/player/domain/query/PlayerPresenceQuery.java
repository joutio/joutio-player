package com.joutio.player.domain.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;

/** Lecture de la présence. */
public interface PlayerPresenceQuery {

    /** La présence du joueur ({@link PlayerPresence}), puis chaque nouvelle valeur entière. */
    record GetPresenceQuery(PlayerIdentifier playerId) implements PlayerPresenceQuery {
    }
}
