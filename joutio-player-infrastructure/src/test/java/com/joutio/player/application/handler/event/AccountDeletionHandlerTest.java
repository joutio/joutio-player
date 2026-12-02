package com.joutio.player.application.handler.event;

import com.joutio.player.application.service.RelationService;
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
import static org.mockito.Mockito.mock;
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
        jdbc.update("INSERT INTO player_follow VALUES ('u1', 'u2', now()), ('u3', 'u1', now()), ('u2', 'u3', now())");
        jdbc.update("INSERT INTO player_block VALUES ('u4', 'u1', now())");
        jdbc.update("INSERT INTO live_version VALUES ('relation', 'u2:u1', 3), ('relation', 'u2:u3', 1)");
        RelationService relations = mock(RelationService.class);

        new AccountDeletionHandler(recording, erasure, relations)
                .on(new UserAccountDeletedEvent("u1", "d1", Instant.now()));

        List<String> userTables = jdbc.queryForList("""
                SELECT table_name FROM information_schema.columns
                WHERE table_schema = 'public' AND column_name = 'user_id'""", String.class);
        assertThat(purged).containsExactlyInAnyOrderElementsOf(userTables);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM player_profile", Long.class)).isZero();
        assertThat(jdbc.queryForList("SELECT follower_id || ':' || followed_id FROM player_follow", String.class))
                .containsExactly("u2:u3");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM player_block", Long.class)).isZero();
        assertThat(jdbc.queryForList("SELECT user_id FROM live_version", String.class)).containsExactly("u2:u3");
        ArgumentCaptor<List<String>> erased = ArgumentCaptor.captor();
        verify(erasure).eraseAggregates(erased.capture());
        assertThat(erased.getValue()).containsExactlyInAnyOrder("profile:u1", "settings:u1", "follow:u1:u2", "follow:u3:u1",
                "block:u4:u1");
        ArgumentCaptor<List<String>> counterparts = ArgumentCaptor.captor();
        verify(relations).followCountsChanged(counterparts.capture());
        assertThat(counterparts.getValue()).containsExactlyInAnyOrder("u2", "u3");
    }
}
