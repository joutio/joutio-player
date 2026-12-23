package com.joutio.player.domain.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;

/** Lectures du casier d'un joueur. */
public sealed interface PlayerLockerQuery {

    /** Le casier du joueur ({@link PlayerLocker}, vide à la version -1 s'il n'a encore rien). */
    record GetPlayerLockerQuery(PlayerIdentifier playerId) implements PlayerLockerQuery {
    }
}
