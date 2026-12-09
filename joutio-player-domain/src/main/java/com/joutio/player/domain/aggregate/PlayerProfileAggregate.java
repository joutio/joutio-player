package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerProfileIdentifier;
import com.joutio.player.domain.model.AvatarOptions;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;

/**
 * Le profil public d'un joueur ({@code profile:<joueur>}) : pseudonyme, avatar, bio, pays, bannière, titre porté.
 * Créé à l'inscription, modifié par le joueur seul, un champ par commande ; un fait par champ qui change.
 *
 * <p>Le pseudonyme est unique sans tenir compte de la casse : l'agrégat le réserve par {@link PseudonymClaimPort}
 * (un {@code @AggregatePort}, injecté par Axon) avant d'émettre le fait, puis rend celui qu'il quitte.</p>
 */
@Aggregate
public class PlayerProfileAggregate implements AggregateRoot<PlayerProfileAggregate, PlayerProfileIdentifier> {

    @AggregateIdentifier
    private PlayerProfileIdentifier profileId;
    private PlayerIdentifier playerId;
    private Pseudonym pseudonym;
    private AvatarOptions avatarOptions;
    private PlayerBio bio;
    private CountryCode country;
    private BannerUrl bannerUrl;
    private EquippedTitle equippedTitle;

    private static final int INITIAL_PSEUDONYM_ATTEMPTS = 10;

    protected PlayerProfileAggregate() {
    }

    @Override
    public PlayerProfileIdentifier getId() {
        return profileId;
    }

    /**
     * Idempotente : un rejeu de l'inscription ou du seed ne réserve ni n'émet rien si le profil existe. Le pseudonyme
     * proposé est gardé s'il est libre, sinon d'autres tirages, puis un suffixe dérivé de l'identifiant.
     */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerProfileCommand.CreatePlayerProfileCommand command, PseudonymClaimPort claims) {
        if (profileId != null) {
            return;
        }
        Pseudonym initial = claimInitialPseudonym(command.playerId(), command.proposedPseudonym(), claims);
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerProfileCreatedEvent(
                command.playerId(),
                initial,
                command.createdAt()));
    }

    /** Sans effet s'il ne change pas ; un changement de casse seule garde la réservation. */
    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerPseudonymCommand command, PseudonymClaimPort claims) {
        requireOwner(command.requestedBy());
        Pseudonym next = command.pseudonym();
        if (next.equals(pseudonym)) {
            return;
        }
        boolean claimNeeded = !next.key().equals(pseudonym.key());
        if (claimNeeded && !claims.claim(next, playerId)) {
            throw new PlayerProfileProblems.PseudonymTakenProblem(playerId, next);
        }
        Pseudonym previous = pseudonym;
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(
                playerId,
                next,
                previous,
                command.updatedAt()));
        if (claimNeeded) {
            claims.release(previous, playerId);
        }
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerAvatarCommand command) {
        requireOwner(command.requestedBy());
        updateAvatar(command.avatarOptions(), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerBioCommand command) {
        requireOwner(command.requestedBy());
        updateBio(command.bio(), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerCountryCommand command) {
        requireOwner(command.requestedBy());
        updateCountry(command.country(), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerBannerCommand command) {
        requireOwner(command.requestedBy());
        updateBanner(command.bannerUrl(), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerEquippedTitleCommand command) {
        requireOwner(command.requestedBy());
        updateEquippedTitle(command.equippedTitle(), command.updatedAt());
    }

    private void requireOwner(PlayerIdentifier requestedBy) {
        if (!playerId.equals(requestedBy)) {
            throw new PlayerProfileProblems.ProfileNotOwnerProblem(playerId, requestedBy);
        }
    }

    private void updateAvatar(@Nullable AvatarOptions next, Instant updatedAt) {
        if (Objects.equals(next, avatarOptions)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerAvatarUpdatedEvent(playerId, next, updatedAt));
    }

    private void updateBio(@Nullable PlayerBio next, Instant updatedAt) {
        if (Objects.equals(next, bio)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerBioUpdatedEvent(playerId, next, updatedAt));
    }

    private void updateCountry(@Nullable CountryCode next, Instant updatedAt) {
        if (Objects.equals(next, country)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerCountryUpdatedEvent(playerId, next, updatedAt));
    }

    private void updateBanner(@Nullable BannerUrl next, Instant updatedAt) {
        if (Objects.equals(next, bannerUrl)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerBannerUpdatedEvent(playerId, next, updatedAt));
    }

    private void updateEquippedTitle(@Nullable EquippedTitle next, Instant updatedAt) {
        if (Objects.equals(next, equippedTitle)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerEquippedTitleUpdatedEvent(playerId, next, updatedAt));
    }

    private static Pseudonym claimInitialPseudonym(PlayerIdentifier playerId,
                                                   Pseudonym proposed,
                                                   PseudonymClaimPort claims) {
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

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerProfileCreatedEvent event) {
        this.profileId = PlayerProfileIdentifier.of(event.playerId());
        this.playerId = event.playerId();
        this.pseudonym = event.pseudonym();
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerPseudonymUpdatedEvent event) {
        this.pseudonym = event.pseudonym();
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerAvatarUpdatedEvent event) {
        this.avatarOptions = event.avatarOptions();
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerBioUpdatedEvent event) {
        this.bio = event.bio();
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerCountryUpdatedEvent event) {
        this.country = event.country();
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerBannerUpdatedEvent event) {
        this.bannerUrl = event.bannerUrl();
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerEquippedTitleUpdatedEvent event) {
        this.equippedTitle = event.equippedTitle();
    }
}
