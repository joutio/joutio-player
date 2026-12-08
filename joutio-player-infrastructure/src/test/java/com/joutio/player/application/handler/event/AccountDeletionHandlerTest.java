package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerPopularityCommand.CountFollowedPlayerCommand;
import com.joutio.player.domain.command.PlayerPopularityCommand.CountPlayerFollowerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent.UserAccountDeletedEvent;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;

/**
 * Suppression du compte sur le vrai schéma du profil : chaque table qui porte un {@code user_id} est purgée, et une
 * table absente du schéma fait échouer le test (elle annulait toute la suppression, 2026-11-19).
 */
@Testcontainers
class AccountDeletionHandlerTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    private static final Pattern DELETE = Pattern.compile("DELETE FROM (\\w+) WHERE user_id = \\?.*");

    private static DataSource dataSource;

    @BeforeAll
    static void schema() {
        dataSource = new DriverManagerDataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration/player").load().migrate();
    }


    @Test
    void purgesEveryUserTableOfTheProfileSchema() {
        Set<String> purged = new TreeSet<>();
        JdbcTemplate recording = new JdbcTemplate(dataSource) {
            @Override
            public int update(String sql, Object... args) {
                Matcher table = DELETE.matcher(sql);
                if (table.matches()) purged.add(table.group(1));
                return super.update(sql, args);
            }
        };
        AxonEventStoreErasureService erasure = mock(AxonEventStoreErasureService.class);
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.update("""
                INSERT INTO player_profile (user_id, pseudonym, version) VALUES ('u1', 'Nadia', 1)""");
        jdbc.update("""
                INSERT INTO player_follow (follower_id, followed_id, changed_at, followed)
                VALUES ('u1', 'u2', now(), true), ('u3', 'u1', now(), true), ('u5', 'u1', now(), false),
                       ('u2', 'u3', now(), true)""");
        jdbc.update("INSERT INTO player_block (blocker_id, blocked_id, changed_at) VALUES ('u4', 'u1', now())");
        jdbc.update("INSERT INTO player_popularity VALUES ('u1', 2, 1, 3)");
        CommandGateway commands = mock(CommandGateway.class);

        new AccountDeletionHandler(recording, erasure, commands)
                .on(new UserAccountDeletedEvent("u1", "d1", Instant.now(), null));

        List<String> userTables = jdbc.queryForList("""
                SELECT table_name FROM information_schema.columns
                WHERE table_schema = 'public' AND column_name = 'user_id'""", String.class);
        assertThat(purged).containsExactlyInAnyOrderElementsOf(userTables);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM player_profile", Long.class)).isZero();
        assertThat(jdbc.queryForList("SELECT follower_id || ':' || followed_id FROM player_follow", String.class))
                .containsExactly("u2:u3");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM player_block", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM player_popularity", Long.class)).isZero();
        ArgumentCaptor<List<String>> erased = ArgumentCaptor.captor();
        verify(erasure).eraseAggregates(erased.capture());
        assertThat(erased.getValue()).containsExactlyInAnyOrder("profile:u1", "settings:u1", "popularity:u1",
                "follow:u1:u2", "follow:u3:u1", "follow:u5:u1", "block:u4:u1");
        // Les joueurs encore reliés ne le comptent plus : u2 perd un abonné, u3 un abonnement ; u5 ne le suivait plus.
        verify(commands).send(argThat(command -> command instanceof CountPlayerFollowerCommand follower
                && follower.userId().equals("u2") && follower.followerId().equals("u1") && !follower.counted()));
        verify(commands).send(argThat(command -> command instanceof CountFollowedPlayerCommand followed
                && followed.userId().equals("u3") && followed.followedId().equals("u1") && !followed.counted()));
        verifyNoMoreInteractions(commands);
    }
}
