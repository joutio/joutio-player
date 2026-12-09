package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerProfileIdentifier;
import com.joutio.player.domain.model.CountryCodes;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.ProfileRules;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Locale;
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
    private String pseudonym;
    private String avatarOptions;
    private String bio;
    private String country;
    private String bannerUrl;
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

    public String pseudonym() {
        return pseudonym;
    }

    /** Création avec le pseudonyme déjà réservé ; sans effet si le profil existe. */
    public void create(PlayerIdentifier playerId, String pseudonym, Instant createdAt) {
        if (exists()) {
            return;
        }
        if (pseudonym == null || pseudonym.isBlank()) {
            throw new PlayerProfileProblems.PseudonymBlankProblem(playerId, pseudonym);
        }

        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerProfileCreatedEvent(
                playerId,
                pseudonym,
                createdAt));
    }

    /** Pseudonyme déjà réservé par l'appelant ; sans effet s'il ne change pas. */
    public void updatePseudonym(PlayerProfileCommand.UpdatePlayerPseudonymCommand command) {
        requireOwner(command.requestedBy());
        updatePseudonym(validPseudonym(command.pseudonym()), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerAvatarCommand command) {
        requireOwner(command.requestedBy());
        updateAvatar(validAvatarOptions(command.avatarOptions()), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerBioCommand command) {
        requireOwner(command.requestedBy());
        updateBio(validBio(command.bio()), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerCountryCommand command) {
        requireOwner(command.requestedBy());
        updateCountry(validCountry(command.country()), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerBannerCommand command) {
        requireOwner(command.requestedBy());
        updateBanner(validBannerUrl(command.bannerUrl()), command.updatedAt());
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.UpdatePlayerEquippedTitleCommand command) {
        requireOwner(command.requestedBy());
        updateEquippedTitle(validEquippedTitle(command.equippedTitle()), command.updatedAt());
    }

    private void requireOwner(PlayerIdentifier requestedBy) {
        if (!playerId.equals(requestedBy)) {
            throw new PlayerProfileProblems.ProfileNotOwnerProblem(playerId, requestedBy);
        }
    }

    private void updatePseudonym(String next, Instant updatedAt) {
        if (next.equals(pseudonym)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(
                playerId,
                next,
                pseudonym,
                updatedAt));
    }

    private void updateAvatar(@Nullable String next, Instant updatedAt) {
        if (Objects.equals(next, avatarOptions)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerAvatarUpdatedEvent(playerId, next, updatedAt));
    }

    private void updateBio(@Nullable String next, Instant updatedAt) {
        if (Objects.equals(next, bio)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerBioUpdatedEvent(playerId, next, updatedAt));
    }

    private void updateCountry(@Nullable String next, Instant updatedAt) {
        if (Objects.equals(next, country)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerCountryUpdatedEvent(playerId, next, updatedAt));
    }

    private void updateBanner(@Nullable String next, Instant updatedAt) {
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

    private String validPseudonym(String candidate) {
        if (!ProfileRules.isValidPseudonym(candidate)) {
            throw new PlayerProfileProblems.PseudonymInvalidProblem(playerId, candidate);
        }
        return candidate;
    }

    private @Nullable String validAvatarOptions(@Nullable String candidate) {
        if (candidate == null) {
            return null;
        }
        if (candidate.length() > ProfileRules.MAX_AVATAR_OPTIONS_LENGTH) {
            throw new PlayerProfileProblems.AvatarOptionsTooLongProblem(playerId);
        }
        return blankToNull(candidate);
    }

    private @Nullable String validBio(@Nullable String candidate) {
        if (candidate == null) {
            return null;
        }
        if (candidate.length() > ProfileRules.MAX_BIO_LENGTH) {
            throw new PlayerProfileProblems.BioTooLongProblem(playerId, candidate);
        }
        return blankToNull(candidate);
    }

    /** Code ISO alpha-2 en toute casse, rendu en majuscules ; nul ou vide retire le pays. */
    private @Nullable String validCountry(@Nullable String candidate) {
        if (candidate == null || candidate.isBlank()) {
            return null;
        }
        String code = candidate.trim().toUpperCase(Locale.ROOT);
        if (!CountryCodes.isValid(code)) {
            throw new PlayerProfileProblems.InvalidCountryProblem(playerId, candidate);
        }
        return code;
    }

    private @Nullable String validBannerUrl(@Nullable String candidate) {
        if (candidate == null) {
            return null;
        }
        if (candidate.length() > ProfileRules.MAX_BANNER_URL_LENGTH) {
            throw new PlayerProfileProblems.BannerUrlTooLongProblem(playerId);
        }
        return blankToNull(candidate);
    }

    /** Player ne vérifie que la forme du palier ; le titre débloqué (chez progression) est vérifié par l'appelant. */
    private @Nullable EquippedTitle validEquippedTitle(@Nullable EquippedTitle candidate) {
        if (candidate == null) {
            return null;
        }
        if (!ProfileRules.TITLE_TIER_PATTERN.matcher(candidate.tier()).matches()) {
            throw new PlayerProfileProblems.EquippedTitleInvalidProblem(playerId, candidate.tier());
        }
        return candidate;
    }

    private static @Nullable String blankToNull(String value) {
        if (value.isBlank()) {
            return null;
        }
        return value;
    }
}
