package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.application.port.out.PlayerLockerRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.AvatarTraits;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.LockerStyles;
import com.joutio.player.domain.model.PlayerAvatar;
import com.joutio.player.domain.model.TitleTier;
import com.joutio.player.domain.query.PlayerLocker;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerLockerJpaEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerLockerJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@SecondaryAdapter
public class PlayerLockerRepositoryAdapter implements PlayerLockerRepositoryPort {

    private final PlayerLockerJpaRepository lockers;

    public PlayerLockerRepositoryAdapter(PlayerLockerJpaRepository lockers) {
        this.lockers = lockers;
    }

    @Override
    @Transactional
    public void save(PlayerLocker locker) {
        PlayerLockerJpaEntity entity = new PlayerLockerJpaEntity();
        entity.setPlayerId(locker.playerId().value());
        PlayerAvatar avatar = locker.avatar();
        if (avatar != null) {
            entity.setAvatarStyle(avatar.style().name());
            entity.setAvatarTraits(avatar.traits().values());
        }
        EquippedTitle title = locker.title();
        if (title != null) {
            entity.setTitleTopicId(title.topicId().value());
            entity.setTitleTier(title.tier().value());
        }
        entity.setRewardedStyles(locker.rewarded().stream().map(AvatarStyle::name).sorted().toList());
        entity.setPremium(locker.premium());
        entity.setVersion(locker.version());
        lockers.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerLocker> find(PlayerIdentifier playerId) {
        return lockers.findById(playerId.value()).map(PlayerLockerRepositoryAdapter::toLocker);
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        lockers.deleteById(playerId.value());
    }

    private static PlayerLocker toLocker(PlayerLockerJpaEntity entity) {
        PlayerAvatar avatar = null;
        if (entity.getAvatarStyle() != null) {
            avatar = new PlayerAvatar(AvatarStyle.valueOf(entity.getAvatarStyle()),
                    new AvatarTraits(entity.getAvatarTraits()));
        }
        EquippedTitle title = null;
        if (entity.getTitleTopicId() != null) {
            title = new EquippedTitle(new TopicIdentifier(entity.getTitleTopicId()),
                    new TitleTier(entity.getTitleTier()));
        }
        Set<AvatarStyle> rewarded = entity.getRewardedStyles().stream()
                .map(AvatarStyle::valueOf)
                .collect(Collectors.toSet());
        LockerStyles styles = new LockerStyles(rewarded, entity.isPremium());
        return new PlayerLocker(new PlayerIdentifier(entity.getPlayerId()), avatar, title, styles.rewarded(),
                styles.premium(), styles.all(), entity.getVersion());
    }
}
