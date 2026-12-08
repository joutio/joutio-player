package com.joutio.player.application.handler.query;

import com.joutio.player.application.service.PresenceService;
import com.joutio.player.domain.model.PlayerPresence;
import com.joutio.player.domain.query.PresenceQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;


/**
 * La présence en ressource.
 */
@Component
public class PresenceQueryHandler {

    private final PresenceService presenceService;

    public PresenceQueryHandler(PresenceService presenceService) {
        this.presenceService = presenceService;
    }

    /** La présence en ressource ; ses nouvelles valeurs viennent de {@link PresenceService}. */
    @QueryHandler
    public PlayerPresence handle(PresenceQuery.GetPresenceQuery query) {
        return presenceService.presence(query.userId());
    }
}
