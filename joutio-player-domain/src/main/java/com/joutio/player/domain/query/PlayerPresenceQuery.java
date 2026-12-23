package com.joutio.player.domain.query;

import java.util.List;

import com.joutio.player.domain.identifier.PlayerIdentifier;

/** Lecture de la présence. */
public interface PlayerPresenceQuery {

    /** La présence du joueur ({@link PlayerPresence}), puis chaque nouvelle valeur entière. */
    record GetPresenceQuery(PlayerIdentifier playerId) implements PlayerPresenceQuery {
    }

    /**
     * Les présences de ces joueurs ({@code List<PlayerPresence>}), une par joueur, hors ligne pour un joueur jamais vu.
     * Lue une fois, par lot, par les écrans du BFF.
     */
    record GetPresencesQuery(List<PlayerIdentifier> playerIds) implements PlayerPresenceQuery {
        public GetPresencesQuery {
            playerIds = List.copyOf(playerIds);
        }
    }
}
