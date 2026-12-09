package com.joutio.player.application.handler.command;

import com.joutio.player.domain.aggregate.PlayerProfileAggregate;
import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.modelling.command.Aggregate;
import org.axonframework.modelling.command.Repository;
import org.springframework.stereotype.Component;

/**
 * La création du profil et le changement de pseudonyme : l'unicité du pseudonyme est une règle ensembliste, tenue hors
 * de l'agrégat. Le handler réserve le pseudonyme ({@link PseudonymClaimPort}, transaction propre), appelle
 * l'agrégat, puis rend la réservation qui ne sert plus : la nouvelle si l'agrégat refuse, l'ancienne s'il accepte.
 */
@Component
public class PlayerProfileCommandHandler {

    private static final int INITIAL_PSEUDONYM_ATTEMPTS = 10;

    private final Repository<PlayerProfileAggregate> profiles;
    private final PseudonymClaimPort claims;

    public PlayerProfileCommandHandler(Repository<PlayerProfileAggregate> profiles, PseudonymClaimPort claims) {
        this.profiles = profiles;
        this.claims = claims;
    }

    /** Idempotente : un rejeu de l'inscription ou du seed ne réserve ni n'émet rien si le profil existe. */
    @CommandHandler
    public void handle(PlayerProfileCommand.CreatePlayerProfileCommand command) throws Exception {
        Aggregate<PlayerProfileAggregate> profile = profiles.loadOrCreate(
                command.profileId().value(),
                PlayerProfileAggregate::new);
        if (profile.invoke(PlayerProfileAggregate::exists)) {
            return;
        }
        PlayerIdentifier playerId = command.playerId();
        Pseudonym pseudonym = claimInitialPseudonym(playerId, command.proposedPseudonym());
        try {
            profile.execute(aggregate -> aggregate.create(playerId, pseudonym, command.createdAt()));
        } catch (RuntimeException refused) {
            claims.release(pseudonym, playerId);
            throw refused;
        }
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerPseudonymCommand command) {
        Aggregate<PlayerProfileAggregate> profile = profiles.load(command.profileId().value());
        PlayerIdentifier playerId = command.playerId();
        Pseudonym previous = profile.invoke(PlayerProfileAggregate::pseudonym);
        Pseudonym next = command.pseudonym();
        boolean claimNeeded = !next.key().equals(previous.key());
        if (claimNeeded && !claims.claim(next, playerId)) {
            throw new PlayerProfileProblems.PseudonymTakenProblem(playerId, next);
        }
        try {
            profile.execute(aggregate -> aggregate.updatePseudonym(command));
        } catch (RuntimeException refused) {
            if (claimNeeded) {
                claims.release(next, playerId);
            }
            throw refused;
        }
        if (claimNeeded) {
            claims.release(previous, playerId);
        }
    }

    /**
     * Pseudonyme initial unique : celui proposé s'il est libre, sinon d'autres tirages du générateur, puis un suffixe
     * dérivé de l'identifiant (le résultat est figé dans le fait, donc rejouable).
     */
    private Pseudonym claimInitialPseudonym(PlayerIdentifier playerId, Pseudonym proposed) {
        if (claims.claim(proposed, playerId)) {
            return proposed;
        }
        for (int attempt = 1; attempt <= INITIAL_PSEUDONYM_ATTEMPTS; attempt++) {
            Pseudonym candidate = Pseudonym.proposedFor(playerId, attempt);
            if (claims.claim(candidate, playerId)) {
                return candidate;
            }
        }
        Pseudonym fallback = fallbackPseudonym(playerId);
        if (!claims.claim(fallback, playerId)) {
            throw new PlayerProfileProblems.PseudonymTakenProblem(playerId, fallback);
        }
        return fallback;
    }

    private static Pseudonym fallbackPseudonym(PlayerIdentifier playerId) {
        String fallback = "Player_" + Integer.toUnsignedString(playerId.value().hashCode(), 36);
        int length = Math.min(fallback.length(), Pseudonym.MAX_LENGTH);
        return new Pseudonym(fallback.substring(0, length));
    }
}
