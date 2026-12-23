package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.application.port.out.PlayerFactsRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.infrastructure.out.persistence.entity.CommandBlockJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.CommandBlockKey;
import com.joutio.player.infrastructure.out.persistence.repository.CommandBlockJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/** L'écriture des tables {@code cmd_*} de player, chaque ligne par son identifiant. */
@Component
@SecondaryAdapter
public class PlayerFactsRepositoryAdapter implements PlayerFactsRepositoryPort {

    private final CommandBlockJpaRepository blocks;

    public PlayerFactsRepositoryAdapter(CommandBlockJpaRepository blocks) {
        this.blocks = blocks;
    }

    @Override
    @Transactional
    public void saveBlock(PlayerIdentifier blockerId, PlayerIdentifier blockedId) {
        CommandBlockJpaEntity block = new CommandBlockJpaEntity();
        block.setId(new CommandBlockKey(blockerId.value(), blockedId.value()));
        blocks.save(block);
    }

    @Override
    @Transactional
    public void deleteBlock(PlayerIdentifier blockerId, PlayerIdentifier blockedId) {
        blocks.deleteById(new CommandBlockKey(blockerId.value(), blockedId.value()));
    }

    @Override
    @Transactional
    public void forget(PlayerIdentifier playerId) {
        blocks.deleteByIdBlockerId(playerId.value());
        blocks.deleteByIdBlockedId(playerId.value());
    }
}
