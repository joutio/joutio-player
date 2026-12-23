package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Côté commande : un joueur qui en bloque un autre. */
@Getter
@Setter
@Entity
@Table(name = "cmd_block")
public class CommandBlockJpaEntity {

    @EmbeddedId
    private CommandBlockKey id;
}
