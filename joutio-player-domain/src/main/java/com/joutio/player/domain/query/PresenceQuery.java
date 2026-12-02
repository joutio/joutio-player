package com.joutio.player.domain.query;

public interface PresenceQuery {

    /**
     * La présence du joueur ({@link com.joutio.player.domain.model.PresenceResponse}), puis chaque nouvelle valeur
     * entière.
     */
    record GetPresenceQuery(String userId) implements PresenceQuery {
    }
}
