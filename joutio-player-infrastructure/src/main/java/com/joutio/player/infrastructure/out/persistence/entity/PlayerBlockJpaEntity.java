package com.joutio.player.infrastructure.out.persistence.entity;

import com.joutio.microservice.core.domain.model.search.FieldType;
import com.joutio.microservice.core.domain.model.search.Searchable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Read model d'un blocage ({@code PlayerBlock}), gardé après un déblocage ; catalogue des joueurs bloqués. */
@Getter
@Setter
@Entity
@Table(name = "player_block")
@IdClass(PlayerBlockKey.class)
public class PlayerBlockJpaEntity {

    @Id
    @Searchable(type = FieldType.STRING)
    @Column(name = "blocker_id", nullable = false)
    private String blockerId;

    @Id
    @Searchable(type = FieldType.STRING)
    @Column(name = "blocked_id", nullable = false)
    private String blockedId;

    @Searchable(type = FieldType.BOOLEAN)
    @Column(name = "blocked", nullable = false)
    private boolean blocked;

    @Searchable(type = FieldType.DATE)
    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @Column(name = "version", nullable = false)
    private long version;
}
