package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.application.port.out.PseudonymClaimPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.infrastructure.out.persistence.entity.PseudonymClaimJpaEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PseudonymClaimJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;

/**
 * Réservation des pseudonymes. Une réservation a sa propre transaction ({@code REQUIRES_NEW}) : une clé déjà prise lève
 * une violation d'unicité qui n'interrompt pas la transaction de la commande, et le tirage initial peut réessayer. Le
 * rendu de l'ancien pseudonyme suit la transaction de la commande : annulé avec elle, le joueur le garde.
 */
@Component
@SecondaryAdapter
public class PseudonymClaimAdapter implements PseudonymClaimPort {

    private final PseudonymClaimJpaRepository claims;
    private final TransactionTemplate ownTransaction;

    public PseudonymClaimAdapter(PseudonymClaimJpaRepository claims, PlatformTransactionManager transactionManager) {
        this.claims = claims;
        this.ownTransaction = new TransactionTemplate(transactionManager);
        this.ownTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public boolean claim(Pseudonym pseudonym, PlayerIdentifier playerId) {
        try {
            return Boolean.TRUE.equals(ownTransaction.execute(status -> claimOrCheck(pseudonym.key(), playerId)));
        } catch (DataIntegrityViolationException taken) {
            return false;
        }
    }

    @Override
    @Transactional
    public void release(Pseudonym pseudonym, PlayerIdentifier playerId) {
        claims.deleteByPseudonymKeyAndPlayerId(pseudonym.key(), playerId.value());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean available(Pseudonym pseudonym, PlayerIdentifier playerId) {
        return claims.findById(pseudonym.key())
                .map(claim -> claim.getPlayerId().equals(playerId.value()))
                .orElse(true);
    }

    @Override
    @Transactional
    public void releaseAll(PlayerIdentifier playerId) {
        claims.deleteByPlayerId(playerId.value());
    }

    private boolean claimOrCheck(String pseudonymKey, PlayerIdentifier playerId) {
        return claims.findById(pseudonymKey)
                .map(claim -> claim.getPlayerId().equals(playerId.value()))
                .orElseGet(() -> {
                    PseudonymClaimJpaEntity claim = new PseudonymClaimJpaEntity();
                    claim.setPseudonymKey(pseudonymKey);
                    claim.setPlayerId(playerId.value());
                    claim.setCreatedAt(Instant.now());
                    claims.saveAndFlush(claim);
                    return true;
                });
    }
}
