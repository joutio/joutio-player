package com.joutio.player.application.projection;

import com.joutio.microservice.core.domain.model.event.EventEnvelope;
import com.joutio.player.domain.event.PlayerPopularityEvent;
import com.joutio.player.domain.model.PlayerPopularity;
import com.joutio.player.domain.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.domain.query.RelationQuery.GetPlayerPopularityQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.SequenceNumber;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/** Read model de la popularité : le record {@link PlayerPopularity}, écrit puis émis à {@link GetPlayerPopularityQuery}. */
@Component
@ProcessingGroup("relation-projection")
public class PlayerPopularityProjection {

    private final PlayerPopularityRepositoryPort popularities;
    private final QueryUpdateEmitter emitter;

    public PlayerPopularityProjection(PlayerPopularityRepositoryPort popularities, QueryUpdateEmitter emitter) {
        this.popularities = popularities;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(PlayerPopularityEvent event, @SequenceNumber long sequence, @Timestamp Instant at) {
        popularities.save(PlayerPopularity.of(event, sequence));
        emitter.emit(GetPlayerPopularityQuery.class, query -> query.userId().equals(event.userId()),
                EventEnvelope.of(event.userId(), sequence, at, event));
    }
}
