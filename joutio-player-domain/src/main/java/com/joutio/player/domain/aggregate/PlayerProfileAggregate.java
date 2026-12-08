package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.exception.ProfileProblems;
import com.joutio.player.domain.model.CountryCodes;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.player.domain.model.PlayerProfilePatch;
import com.joutio.player.domain.model.ProfileRules;
import com.joutio.player.domain.model.PseudonymGenerator;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.util.Locale;

/**
 * Le profil public d'un joueur ({@code profile:<userId>}) : pseudonyme, avatar, bio, pays, bannière, titre porté.
 * Créé à l'inscription, modifié par le joueur seul, par correctif ; chaque changement émet le profil entier, à la
 * version de son événement. Le
 * pseudonyme est réservé sans tenir compte de la casse ({@link PseudonymClaimPort}).
 */
@Aggregate
public class PlayerProfileAggregate {

    private static final int INITIAL_PSEUDONYM_ATTEMPTS = 10;

    @AggregateIdentifier
    private String profileId;
    private String userId;
    private PlayerProfile profile;

    protected PlayerProfileAggregate() {
    }

    /** Création idempotente : un rejeu de l'inscription ou du seed n'émet rien si le profil existe. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerProfileCommand.CreatePlayerProfileCommand command, PseudonymClaimPort claims) {
        if (profile != null) {
            return;
        }
        String pseudonym = claimInitialPseudonym(command.userId(), command.initialPseudonym(), claims);
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerProfileCreatedEvent(command.userId(),
                PlayerProfile.of(command.userId(), pseudonym), Instant.now()));
    }

    @CommandHandler
    public void handle(PlayerProfileCommand.EditPlayerProfileCommand command, PseudonymClaimPort claims) {
        if (!userId.equals(command.requestedBy())) {
            throw new ProfileProblems.ProfileNotOwnerProblem(userId, command.requestedBy());
        }
        PlayerProfilePatch patch = command.patch();
        PlayerProfile next = new PlayerProfile(
                userId,
                patch.pseudonym() == null ? profile.pseudonym() : validPseudonym(patch.pseudonym()),
                patch.avatarOptions() == null ? profile.avatarOptions() : validAvatarOptions(patch.avatarOptions()),
                patch.bio() == null ? profile.bio() : validBio(patch.bio()),
                patch.country() == null ? profile.country() : validCountry(patch.country()),
                patch.bannerUrl() == null ? profile.bannerUrl() : validBannerUrl(patch.bannerUrl()),
                patch.equippedTitle() == null ? profile.equippedTitle() : validEquippedTitle(patch.equippedTitle()),
                profile.version());
        if (next.equals(profile.at(profile.version()))) {
            return;
        }
        if (!next.pseudonym().equals(profile.pseudonym())) {
            renamePseudonym(profile.pseudonym(), next.pseudonym(), claims);
        }
        AggregateLifecycle.apply(new PlayerProfileEvent.PlayerProfileChangedEvent(userId, next.at(nextVersion()),
                Instant.now()));
    }

    /** Séquence du prochain événement : la version qu'il porte, quel que soit l'historique. */
    private static long nextVersion() {
        Long current = AggregateLifecycle.getVersion();
        return current == null ? 0 : current + 1;
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerProfileCreatedEvent event) {
        this.profileId = PlayerProfileCommand.profileId(event.userId());
        this.userId = event.userId();
        this.profile = event.profile();
    }

    @EventSourcingHandler
    void on(PlayerProfileEvent.PlayerProfileChangedEvent event) {
        this.profile = event.profile();
    }

    /**
     * Pseudonyme initial unique : celui proposé s'il est libre, sinon d'autres tirages du générateur, puis un suffixe
     * dérivé de l'identifiant (le résultat est figé dans l'événement, donc rejouable).
     */
    private static String claimInitialPseudonym(String userId, String proposed, PseudonymClaimPort claims) {
        if (proposed == null || proposed.isBlank()) {
            throw new ProfileProblems.PseudonymBlankProblem(userId, proposed);
        }
        if (claims.claim(ProfileRules.pseudonymKey(proposed), userId)) {
            return proposed;
        }
        for (int attempt = 1; attempt <= INITIAL_PSEUDONYM_ATTEMPTS; attempt++) {
            String candidate = PseudonymGenerator.generate(userId, attempt);
            if (claims.claim(ProfileRules.pseudonymKey(candidate), userId)) {
                return candidate;
            }
        }
        String fallback = "Player_" + Integer.toUnsignedString(userId.hashCode(), 36);
        fallback = fallback.substring(0, Math.min(fallback.length(), ProfileRules.MAX_PSEUDONYM_CHARS));
        if (!claims.claim(ProfileRules.pseudonymKey(fallback), userId)) {
            throw new ProfileProblems.PseudonymTakenProblem(userId, fallback);
        }
        return fallback;
    }

    private void renamePseudonym(String previous, String next, PseudonymClaimPort claims) {
        String nextKey = ProfileRules.pseudonymKey(next);
        if (!claims.claim(nextKey, userId)) {
            throw new ProfileProblems.PseudonymTakenProblem(userId, next);
        }
        String previousKey = ProfileRules.pseudonymKey(previous);
        if (!previousKey.equals(nextKey)) {
            claims.release(previousKey, userId);
        }
    }

    private String validPseudonym(String pseudonym) {
        if (!ProfileRules.isValidPseudonym(pseudonym)) {
            throw new ProfileProblems.PseudonymInvalidProblem(userId, pseudonym);
        }
        return pseudonym;
    }

    private String validAvatarOptions(String avatarOptions) {
        if (avatarOptions.length() > ProfileRules.MAX_AVATAR_OPTIONS_LENGTH) {
            throw new ProfileProblems.AvatarOptionsTooLongProblem(userId);
        }
        return blankToNull(avatarOptions);
    }

    private String validBio(String bio) {
        if (bio.length() > ProfileRules.MAX_BIO_LENGTH) {
            throw new ProfileProblems.BioTooLongProblem(userId, bio);
        }
        return blankToNull(bio);
    }

    /** Code ISO alpha-2 en toute casse, rendu en majuscules ; vide retire le pays. */
    private String validCountry(String country) {
        if (country.isBlank()) {
            return null;
        }
        String code = country.trim().toUpperCase(Locale.ROOT);
        if (!CountryCodes.isValid(code)) {
            throw new ProfileProblems.InvalidCountryProblem(userId, country);
        }
        return code;
    }

    private String validBannerUrl(String bannerUrl) {
        if (bannerUrl.length() > ProfileRules.MAX_BANNER_URL_LENGTH) {
            throw new ProfileProblems.BannerUrlTooLongProblem(userId);
        }
        return blankToNull(bannerUrl);
    }

    /**
     * Titre porté : clé {@code topicId:TIER}, vide pour n'en porter aucun. Player ne vérifie que la forme ; le titre
     * débloqué (chez progression) est vérifié par l'appelant.
     */
    private String validEquippedTitle(String titleKey) {
        if (titleKey.isEmpty()) {
            return null;
        }
        if (titleKey.length() > ProfileRules.MAX_EQUIPPED_TITLE_LENGTH) {
            throw new ProfileProblems.EquippedTitleTooLongProblem(userId);
        }
        if (!ProfileRules.EQUIPPED_TITLE_KEY.matcher(titleKey).matches()) {
            throw new ProfileProblems.EquippedTitleInvalidProblem(userId, titleKey);
        }
        return titleKey;
    }

    private static String blankToNull(String value) {
        return value.isBlank() ? null : value;
    }
}
