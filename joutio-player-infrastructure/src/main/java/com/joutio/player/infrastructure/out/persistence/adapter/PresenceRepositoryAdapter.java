package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.domain.model.PlayerPresence;
import com.joutio.player.domain.port.out.PresenceRepositoryPort;
import com.joutio.player.infrastructure.out.persistence.entity.PresenceEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PresenceSessionEntity;
import com.joutio.player.infrastructure.out.persistence.mapper.PresenceEntityMapper;
import com.joutio.player.infrastructure.out.persistence.repository.PresenceJpaRepository;
import com.joutio.player.infrastructure.out.persistence.repository.PresenceSessionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class PresenceRepositoryAdapter implements PresenceRepositoryPort {

    private final PresenceJpaRepository presenceJpaRepository;
    private final PresenceSessionJpaRepository presenceSessionJpaRepository;

    public PresenceRepositoryAdapter(PresenceJpaRepository presenceJpaRepository,
                                     PresenceSessionJpaRepository presenceSessionJpaRepository) {
        this.presenceJpaRepository = presenceJpaRepository;
        this.presenceSessionJpaRepository = presenceSessionJpaRepository;
    }

    @Override
    @Transactional
    public PlayerPresence save(PlayerPresence presence) {
        PresenceEntity saved = presenceJpaRepository.save(PresenceEntityMapper.toEntity(presence));
        return PresenceEntityMapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerPresence> findById(String userId) {
        return presenceJpaRepository.findById(userId).map(PresenceEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public void addSession(String sessionId, String userId, String instanceId) {
        Instant now = Instant.now();
        PresenceSessionEntity session = new PresenceSessionEntity();
        session.setSessionId(sessionId);
        session.setUserId(userId);
        session.setInstanceId(instanceId);
        session.setConnectedAt(now);
        session.setLastSeenAt(now);
        presenceSessionJpaRepository.save(session);
    }

    @Override
    @Transactional
    public void removeSession(String sessionId) {
        presenceSessionJpaRepository.deleteById(sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countSessions(String userId) {
        return presenceSessionJpaRepository.countByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> userIdsByInstanceBefore(String instanceId, Instant before) {
        return presenceSessionJpaRepository.findUserIdsByInstanceBefore(instanceId, before);
    }

    @Override
    @Transactional
    public void deleteSessionsByInstanceBefore(String instanceId, Instant before) {
        presenceSessionJpaRepository.deleteByInstanceIdAndConnectedAtBefore(instanceId, before);
    }

    @Override
    @Transactional
    public void touchSessions(List<String> sessionIds, Instant now) {
        if (sessionIds.isEmpty()) {
            return;
        }
        presenceSessionJpaRepository.touchSessions(sessionIds, now);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findStaleSessionUserIds(Instant before) {
        return presenceSessionJpaRepository.findStaleSessionUserIds(before);
    }

    @Override
    @Transactional
    public void deleteStaleSessions(Instant before) {
        presenceSessionJpaRepository.deleteByLastSeenAtBefore(before);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerPresence> findDueOffline(Instant now) {
        return presenceJpaRepository.findDueOffline(now).stream()
                .map(PresenceEntityMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerPresence> findByGameId(String gameId) {
        return presenceJpaRepository.findByGameId(gameId).stream().map(PresenceEntityMapper::toDomain).toList();
    }

    @Override
    @Transactional
    public boolean markOffline(String userId, Instant now) {
        return presenceJpaRepository.markOffline(userId, now) == 1;
    }
}
