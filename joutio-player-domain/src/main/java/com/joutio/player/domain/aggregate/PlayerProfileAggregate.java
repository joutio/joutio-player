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
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;

/**
 * Le profil public d'un joueur ({@code profile:<joueur>}) : pseudonyme, avatar, bio, pays, bannière, titre porté.
 * Créé à l'inscription, modifié par le joueur seul, un champ par commande ; un fait par champ qui change.
 *
 * <p>L'unicité du pseudonyme est une règle ensembliste, hors de l'agrégat : {@code PlayerProfileCommandHandler}
 * (application) le réserve, puis appelle {@link #create} ou {@link #updatePseudonym}.</p>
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

    /** Profil vide, avant sa création ({@code Repository.loadOrCreate} du handler applicatif). */
    public PlayerProfileAggregate() {
    }

    @Override
    public PlayerProfileIdentifier getId() {
        return profileId;
    }

    /** Vrai une fois le profil créé : sa création est idempotente. */
    public boolean exists() {
        return profileId != null;
    }

    public Pseudonym pseudonym() {
        return pseudonym;
    }

    /** Création avec le pseudonyme déjà réservé ; sans effet si le profil existe. */
    public void create(PlayerIdentifier playerId, Pseudonym pseudonym, Instant createdAt) {
        if (exists()) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerProfileCreatedEvent(
                playerId,
                pseudonym,
                createdAt));
    }

    /** Pseudonyme déjà réservé par l'appelant ; sans effet s'il ne change pas. */
    public void updatePseudonym(PlayerProfileCommand.UpdatePlayerPseudonymCommand command) {
        requireOwner(command.requestedBy());
        updatePseudonym(command.pseudonym(), command.updatedAt());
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

    private void updatePseudonym(Pseudonym next, Instant updatedAt) {
        if (next.equals(pseudonym)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(
                playerId,
                next,
                pseudonym,
                updatedAt));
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
