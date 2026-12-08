package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerPopularityCommand;
import com.joutio.player.domain.event.PlayerPopularityEvent;
import com.joutio.player.domain.event.PlayerPopularityEvent.Source;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * La popularité d'un joueur, identifiée par {@code popularity:userId} : ses abonnés et ses abonnements. Elle garde
 * les joueurs comptés, si bien qu'une commande rejouée ne compte rien deux fois. Séparée des suivis, un agrégat par
 * paire, pour que le profil lise un seul compteur.
 */
@Aggregate
public class PlayerPopularityAggregate {

    @AggregateIdentifier
    private String popularityId;
    private final Set<String> followers = new HashSet<>();
    private final Set<String> following = new HashSet<>();

    protected PlayerPopularityAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPopularityCommand.CountPlayerFollowerCommand command) {
        if (command.counted() != followers.contains(command.followerId())) {
            change(command.userId(), Source.FOLLOWER, command.followerId(), command.counted(), command.at());
        }
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPopularityCommand.CountFollowedPlayerCommand command) {
        if (command.counted() != following.contains(command.followedId())) {
            change(command.userId(), Source.FOLLOWING, command.followedId(), command.counted(), command.at());
        }
    }

    @EventSourcingHandler
    void on(PlayerPopularityEvent.PlayerPopularityChangedEvent event) {
        this.popularityId = PlayerPopularityCommand.popularityId(event.userId());
        Set<String> sources = event.source() == Source.FOLLOWER ? followers : following;
        if (event.counted()) {
            sources.add(event.sourceId());
        } else {
            sources.remove(event.sourceId());
        }
    }

    private void change(String userId, Source source, String sourceId, boolean counted, Instant at) {
        int delta = counted ? 1 : -1;
        AggregateLifecycle.apply(new PlayerPopularityEvent.PlayerPopularityChangedEvent(userId, source, sourceId,
                counted,
                followers.size() + (source == Source.FOLLOWER ? delta : 0),
                following.size() + (source == Source.FOLLOWING ? delta : 0),
                at));
    }
}
