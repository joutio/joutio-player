package com.joutio.player.application.projection;

import com.joutio.player.application.port.out.RelationRepositoryPort;
import com.joutio.player.application.service.PlayerPopularityService;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.event.PlayerTopicFollowEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerTopicFollow;
import com.joutio.player.domain.query.RelationQuery.WatchBlocksQuery;
import com.joutio.player.domain.query.RelationQuery.WatchFollowedTopicsQuery;
import com.joutio.player.domain.query.RelationQuery.WatchFollowsQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Chaque relation est poussée aux veilles des joueurs qu'elle touche. */
class RelationProjectionTest {

    private static final Instant NOW = Instant.parse("2026-12-22T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("u2");

    private final RelationRepositoryPort relations = mock(RelationRepositoryPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final RelationProjection projection =
            new RelationProjection(relations, mock(PlayerPopularityService.class), emitter);

    @Test
    @SuppressWarnings("unchecked")
    void a_topic_follow_is_pushed_to_the_followed_topics_of_its_player() {
        PlayerTopicFollowEvent.TopicFollowedEvent followed =
                new PlayerTopicFollowEvent.TopicFollowedEvent(PLAYER, new TopicIdentifier("t1"), NOW);

        projection.on(followed, 3);

        ArgumentCaptor<Predicate<WatchFollowedTopicsQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        verify(emitter).emit(eq(WatchFollowedTopicsQuery.class), filter.capture(), eq(PlayerTopicFollow.of(followed, 3)));
        assertThat(filter.getValue().test(new WatchFollowedTopicsQuery(PLAYER))).isTrue();
        assertThat(filter.getValue().test(new WatchFollowedTopicsQuery(new PlayerIdentifier("u2")))).isFalse();
    }

    @Test
    @SuppressWarnings("unchecked")
    void a_follow_is_pushed_to_both_of_its_players() {
        PlayerFollowEvent.PlayerFollowedEvent followed = new PlayerFollowEvent.PlayerFollowedEvent(PLAYER, OTHER, NOW);

        projection.on(followed, 2);

        ArgumentCaptor<Predicate<WatchFollowsQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        verify(emitter).emit(eq(WatchFollowsQuery.class), filter.capture(), eq(PlayerFollow.of(followed, 2)));
        assertThat(filter.getValue().test(new WatchFollowsQuery(PLAYER))).isTrue();
        assertThat(filter.getValue().test(new WatchFollowsQuery(OTHER))).isTrue();
        assertThat(filter.getValue().test(new WatchFollowsQuery(new PlayerIdentifier("u3")))).isFalse();
    }

    @Test
    @SuppressWarnings("unchecked")
    void a_block_is_pushed_to_both_of_its_players() {
        PlayerBlockEvent.PlayerBlockedEvent blocked = new PlayerBlockEvent.PlayerBlockedEvent(PLAYER, OTHER, NOW);

        projection.on(blocked, 1);

        ArgumentCaptor<Predicate<WatchBlocksQuery>> filter = ArgumentCaptor.forClass(Predicate.class);
        verify(emitter).emit(eq(WatchBlocksQuery.class), filter.capture(), eq(PlayerBlock.of(blocked, 1)));
        assertThat(filter.getValue().test(new WatchBlocksQuery(OTHER))).isTrue();
        assertThat(filter.getValue().test(new WatchBlocksQuery(new PlayerIdentifier("u3")))).isFalse();
    }
}
