package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.application.port.out.PlayerBlocksPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.infrastructure.out.persistence.entity.CommandBlockKey;
import com.joutio.player.infrastructure.out.persistence.repository.CommandBlockJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/** La lecture de {@code cmd_block}, la seule table côté commande de player. */
@Component
@SecondaryAdapter
public class PlayerFactsAdapter implements PlayerBlocksPort {

    private final CommandBlockJpaRepository blocks;

    public PlayerFactsAdapter(CommandBlockJpaRepository blocks) {
        this.blocks = blocks;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean blocks(PlayerIdentifier blockerId, PlayerIdentifier blockedId) {
        return blocks.existsById(new CommandBlockKey(blockerId.value(), blockedId.value()));
    }
}
