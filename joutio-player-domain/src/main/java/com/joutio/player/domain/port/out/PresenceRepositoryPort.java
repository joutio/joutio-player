package com.joutio.player.domain.port.out;

import com.joutio.player.domain.model.PresenceEntry;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Persistance de la présence joueur (read-model éphémère, hors event sourcing) et des
 * sessions temps réel qui la sous-tendent.
 */
public interface PresenceRepositoryPort {

    PresenceEntry save(PresenceEntry presence);

    /** Incrémente atomiquement la version de la présence et la renvoie, à cette version. */
    PresenceEntry nextVersion(String userId);

    Optional<PresenceEntry> findById(String userId);



    /** Enregistre une session temps réel ouverte pour un joueur (rattachée à une instance BFF). */
    void addSession(String sessionId, String userId, String instanceId);

    /** Supprime une session temps réel fermée. */
    void removeSession(String sessionId);

    /** Nombre de sessions temps réel encore ouvertes pour un joueur. */
    long countSessions(String userId);

    /** Renouvelle le bail ({@code last_seen_at}) des sessions fournies (heartbeat batch du BFF). */
    void touchSessions(List<String> sessionIds, Instant now);

    /** Joueurs ayant au moins une session sans renouvellement depuis {@code before}. */
    List<String> findStaleSessionUserIds(Instant before);

    /** Supprime les sessions sans renouvellement depuis {@code before} (instance BFF disparue). */
    void deleteStaleSessions(Instant before);

    /** Joueurs ayant au moins une session ouverte sur l'instance BFF donnée, ouverte avant {@code before}. */
    List<String> userIdsByInstanceBefore(String instanceId, Instant before);

    /** Supprime les sessions d'une instance BFF ouvertes avant {@code before} (purge au redémarrage). */
    void deleteSessionsByInstanceBefore(String instanceId, Instant before);

    /** Présences en ligne dont l'échéance hors ligne est dépassée (aucune session restante). */
    List<PresenceEntry> findDueOffline(Instant now);

    /** Les présences dont la partie en cours est {@code gameId}. */
    List<PresenceEntry> findByGameId(String gameId);

    /**
     * Transition conditionnelle en ligne → hors ligne si l'échéance est toujours dépassée et
     * qu'aucune session n'existe (idempotent, sûr entre instances).
     *
     * @return {@code true} si la ligne a effectivement basculé (à publier), {@code false} sinon.
     */
    boolean markOffline(String userId, Instant now);
}
