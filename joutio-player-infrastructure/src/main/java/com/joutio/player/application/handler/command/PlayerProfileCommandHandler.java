package com.joutio.player.application.handler.command;

import com.joutio.player.domain.aggregate.PlayerProfileAggregate;
import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.ProfileRules;
import com.joutio.player.domain.model.PseudonymGenerator;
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
        String pseudonym = claimInitialPseudonym(playerId, command.proposedPseudonym());
        try {
            profile.execute(aggregate -> aggregate.create(playerId, pseudonym, command.createdAt()));
        } catch (RuntimeException refused) {
            claims.release(ProfileRules.pseudonymKey(pseudonym), playerId);
            throw refused;
        }
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerPseudonymCommand command) {
        Aggregate<PlayerProfileAggregate> profile = profiles.load(command.profileId().value());
        PlayerIdentifier playerId = command.playerId();
        String previousKey = ProfileRules.pseudonymKey(profile.invoke(PlayerProfileAggregate::pseudonym));
        String nextKey = ProfileRules.pseudonymKey(command.pseudonym());
        boolean claimNeeded = ProfileRules.isValidPseudonym(command.pseudonym()) && !nextKey.equals(previousKey);
        if (claimNeeded && !claims.claim(nextKey, playerId)) {
            throw new PlayerProfileProblems.PseudonymTakenProblem(playerId, command.pseudonym());
        }
        try {
            profile.execute(aggregate -> aggregate.updatePseudonym(command));
        } catch (RuntimeException refused) {
            if (claimNeeded) {
                claims.release(nextKey, playerId);
            }
            throw refused;
        }
        if (claimNeeded) {
            claims.release(previousKey, playerId);
        }
    }

    /**
     * Pseudonyme initial unique : celui proposé s'il est libre, sinon d'autres tirages du générateur, puis un suffixe
     * dérivé de l'identifiant (le résultat est figé dans le fait, donc rejouable).
     */
    private String claimInitialPseudonym(PlayerIdentifier playerId, String proposed) {
        if (proposed == null || proposed.isBlank()) {
            throw new PlayerProfileProblems.PseudonymBlankProblem(playerId, proposed);
        }
        if (claims.claim(ProfileRules.pseudonymKey(proposed), playerId)) {
            return proposed;
        }
        for (int attempt = 1; attempt <= INITIAL_PSEUDONYM_ATTEMPTS; attempt++) {
            String candidate = PseudonymGenerator.generate(playerId.value(), attempt);
            if (claims.claim(ProfileRules.pseudonymKey(candidate), playerId)) {
                return candidate;
            }
        }
        String fallback = fallbackPseudonym(playerId);
        if (!claims.claim(ProfileRules.pseudonymKey(fallback), playerId)) {
            throw new PlayerProfileProblems.PseudonymTakenProblem(playerId, fallback);
        }
        return fallback;
    }

    private static String fallbackPseudonym(PlayerIdentifier playerId) {
        String fallback = "Player_" + Integer.toUnsignedString(playerId.value().hashCode(), 36);
        return fallback.substring(0, Math.min(fallback.length(), ProfileRules.MAX_PSEUDONYM_CHARS));
    }
}
