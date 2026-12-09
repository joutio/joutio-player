package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarOptions;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.InterestCode;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.PlayerInterests;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.model.TitleTier;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.PlayerSettings;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerProfileJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerSettingsJpaEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerProfileJpaRepository;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerSettingsJpaRepository;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.jspecify.annotations.Nullable;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Component
@SecondaryAdapter
public class ProfileRepositoryAdapter implements ProfileRepositoryPort {

    private final PlayerProfileJpaRepository profiles;
    private final PlayerSettingsJpaRepository settings;

    public ProfileRepositoryAdapter(PlayerProfileJpaRepository profiles, PlayerSettingsJpaRepository settings) {
        this.profiles = profiles;
        this.settings = settings;
    }

    @Override
    @Transactional
    public void saveProfile(PlayerProfile profile) {
        PlayerProfileJpaEntity entity = new PlayerProfileJpaEntity();
        entity.setPlayerId(profile.playerId().value());
        entity.setPseudonym(profile.pseudonym().value());
        entity.setAvatarOptions(valueOf(profile.avatarOptions(), AvatarOptions::value));
        entity.setBio(valueOf(profile.bio(), PlayerBio::value));
        entity.setCountry(valueOf(profile.country(), CountryCode::value));
        entity.setBannerUrl(valueOf(profile.bannerUrl(), BannerUrl::value));
        EquippedTitle title = profile.equippedTitle();
        if (title != null) {
            entity.setEquippedTitleTopicId(title.topicId().value());
            entity.setEquippedTitleTier(title.tier().value());
        }
        entity.setVersion(profile.version());
        profiles.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerProfile> findProfile(PlayerIdentifier playerId) {
        return profiles.findById(playerId.value()).map(ProfileRepositoryAdapter::toProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerProfile> findSuggestions(String nameQuery, int limit) {
        return profiles.findByPseudonymContainingIgnoreCaseOrderByPseudonymAsc(nameQuery, Limit.of(limit)).stream()
                .map(ProfileRepositoryAdapter::toProfile)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countBannerReferences(String bannerUrl) {
        return profiles.countByBannerUrl(bannerUrl);
    }

    @Override
    @Transactional
    public void saveSettings(PlayerSettings value) {
        PlayerSettingsJpaEntity entity = new PlayerSettingsJpaEntity();
        entity.setPlayerId(value.playerId().value());
        entity.setLanguage(value.language().code());
        List<String> interests = value.interests().codes().stream()
                .map(InterestCode::value)
                .toList();
        entity.setInterests(String.join(",", interests));
        entity.setAutoTrainOnTimeout(value.autoTrainOnTimeout());
        entity.setOnboardingCompletedAt(value.onboardingCompletedAt());
        entity.setVersion(value.version());
        settings.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerSettings> findSettings(PlayerIdentifier playerId) {
        return settings.findById(playerId.value()).map(ProfileRepositoryAdapter::toSettings);
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        profiles.deleteById(playerId.value());
        settings.deleteById(playerId.value());
    }

    private static PlayerProfile toProfile(PlayerProfileJpaEntity entity) {
        EquippedTitle title = null;
        if (entity.getEquippedTitleTopicId() != null) {
            title = new EquippedTitle(
                    new TopicIdentifier(entity.getEquippedTitleTopicId()),
                    new TitleTier(entity.getEquippedTitleTier()));
        }
        return new PlayerProfile(
                new PlayerIdentifier(entity.getPlayerId()),
                new Pseudonym(entity.getPseudonym()),
                valueOf(entity.getAvatarOptions(), AvatarOptions::new),
                valueOf(entity.getBio(), PlayerBio::new),
                valueOf(entity.getCountry(), CountryCode::new),
                valueOf(entity.getBannerUrl(), BannerUrl::new),
                title,
                entity.getVersion());
    }

    private static PlayerSettings toSettings(PlayerSettingsJpaEntity entity) {
        PlayerInterests interests = PlayerInterests.none();
        if (!entity.getInterests().isEmpty()) {
            List<InterestCode> codes = Arrays.stream(entity.getInterests().split(","))
                    .map(InterestCode::new)
                    .toList();
            interests = new PlayerInterests(codes);
        }
        return new PlayerSettings(
                new PlayerIdentifier(entity.getPlayerId()),
                Language.fromCode(entity.getLanguage()),
                interests,
                entity.isAutoTrainOnTimeout(),
                entity.getOnboardingCompletedAt(),
                entity.getVersion());
    }

    /** Une valeur facultative, convertie seulement si elle est présente. */
    private static <S, T> @Nullable T valueOf(@Nullable S source, Function<S, T> conversion) {
        if (source == null) {
            return null;
        }
        return conversion.apply(source);
    }
}
