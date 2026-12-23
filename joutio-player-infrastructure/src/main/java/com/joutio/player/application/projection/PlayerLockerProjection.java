package com.joutio.player.application.projection;

import com.joutio.player.application.port.out.PlayerLockerRepositoryPort;
import com.joutio.player.domain.event.PlayerLockerEvent;
import com.joutio.player.domain.query.PlayerLocker;
import com.joutio.player.domain.query.PlayerLockerQuery.GetPlayerLockerQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read model du casier ({@code player_locker}), construit depuis ses faits sur un casier vide, puis émis entier à
 * {@link GetPlayerLockerQuery}, à la séquence de l'agrégat.
 */
@Component
@ProcessingGroup("player-locker-projection")
public class PlayerLockerProjection {

    private final PlayerLockerRepositoryPort lockers;
    private final QueryUpdateEmitter emitter;

    public PlayerLockerProjection(PlayerLockerRepositoryPort lockers, QueryUpdateEmitter emitter) {
        this.lockers = lockers;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerLockerEvent event, @SequenceNumber long sequence) {
        PlayerLocker next = lockers.find(event.playerId())
                .orElseGet(() -> PlayerLocker.empty(event.playerId()))
                .apply(event, sequence);
        lockers.save(next);
        emitter.emit(GetPlayerLockerQuery.class, query -> query.playerId().equals(event.playerId()), next);
    }
}
