package com.joutio.player.application.handler.query;

import com.joutio.player.application.port.out.PlayerLockerRepositoryPort;
import com.joutio.player.domain.query.PlayerLocker;
import com.joutio.player.domain.query.PlayerLockerQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/** Le casier : le record construit par la projection, qui émet ensuite chaque changement. */
@Component
public class PlayerLockerQueryHandler {

    private final PlayerLockerRepositoryPort lockers;

    public PlayerLockerQueryHandler(PlayerLockerRepositoryPort lockers) {
        this.lockers = lockers;
    }

    /** Un joueur sans fait de casier a un casier vide, à la version -1. */
    @QueryHandler
    public PlayerLocker handle(PlayerLockerQuery.GetPlayerLockerQuery query) {
        return lockers.find(query.playerId()).orElseGet(() -> PlayerLocker.empty(query.playerId()));
    }
}
