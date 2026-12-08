# AGENTS.md — joutio-player

Le contexte joueur ([ADR 0003](../../docs/backend/decisions/0003-decoupage-joueur-progression.md)) : profil public
(source d'existence et du pseudonyme), réglages privés, **présence**, suivis de joueurs et blocages. Package
`com.joutio.player`, base `joutio_player`, port local 8088 (gRPC 18088). Service headless : le BFF l'interroge par le
bus. La progression (XP, Elo, badges, titres, récompenses) est chez `joutio-progression`.

Lire : `../../AGENTS.md`, [`docs/backend/`](../../docs/backend/hexagonal.md), exposition dans
[`docs/api/joueurs.md`](../../docs/api/joueurs.md) et [`docs/api/compte.md`](../../docs/api/compte.md).

## Agrégats

Un agrégat par notion, ids préfixés, chaque événement porte l'**état entier** après le changement. Le profil et les
réglages portent aussi leur `version` : la séquence de leur événement (`AggregateLifecycle.getVersion()`), si bien que
le record de l'événement est celui que sert la requête.

| Agrégat (id) | Porte | Commandes → événements |
|---|---|---|
| `PlayerProfileAggregate` (`profile:<userId>`) | `PlayerProfile` : pseudonyme, avatar, bio, pays (ISO alpha-2), bannière, titre porté | `CreatePlayerProfileCommand` (idempotente) → `PlayerProfileCreatedEvent` ; `EditPlayerProfileCommand(correctif)` → `PlayerProfileChangedEvent` |
| `PlayerSettingsAggregate` (`settings:<userId>`) | `PlayerSettings` : langue, centres d'intérêt (0–3), entraînement auto, fin d'onboarding | `EditPlayerSettingsCommand(correctif)`, `CompleteOnboardingCommand` → `PlayerSettingsChangedEvent` |
| `PlayerFollowAggregate` (`follow:<suiveur>:<suivi>`) | suivi actif ou non | `FollowPlayerCommand`, `UnfollowPlayerCommand` → `PlayerFollowedEvent`, `PlayerUnfollowedEvent` |
| `PlayerBlockAggregate` (`block:<bloqueur>:<bloqué>`) | blocage actif ou non | `BlockPlayerCommand`, `UnblockPlayerCommand` → `PlayerBlockedEvent`, `PlayerUnblockedEvent` |
| `PlayerPopularityAggregate` (`popularity:<userId>`) | abonnés et abonnements comptés (`PlayerPopularityPolicy`, `@DisallowReplay`, sur les suivis) | `CountPlayerFollowerCommand`, `CountFollowedPlayerCommand` (idempotentes, chacune nomme sa source) → `PlayerPopularityChangedEvent` (état entier) |

- **Correctif** : un champ `null` reste inchangé, une chaîne vide efface un champ facultatif (le pseudonyme ne
  s'efface pas). Aucun événement si l'état ne change pas. Seul le joueur modifie son profil et ses réglages
  (`requestedBy`).
- **Pseudonyme** : 3–20 caractères `[A-Za-z][A-Za-z0-9_]*`, unique sans tenir compte de la casse (table
  `pseudonym_claim`, `PseudonymClaimPort` injecté dans le handler). Pseudonyme initial : `PseudonymGenerator`
  (déterministe), d'autres tirages s'il est pris, puis `Player_<suffixe>`.
- **Titre porté** : la forme `topicId:TIER` est vérifiée ici ; le titre réellement débloqué est vérifié par le BFF
  (progression). **Centres d'intérêt** : forme `[A-Z][A-Z_]*` ici, appartenance à `TopicCategory` vérifiée par le BFF.
- **Suivi et blocage** : idempotents, sans course (non destructifs). Se suivre ou se bloquer soi-même est refusé
  (`RelationProblems`). L'existence de la cible n'est pas vérifiée. Un blocage retire les suivis dans les deux sens
  (`BlockUnfollowHandler`) ; le BFF refuse défi, suivi et salon entre deux joueurs en relation de blocage, matchmaking
  annule leurs salles ouvertes.

## Flux

- **Inscription** : `PlayerRegistrationHandler` sur `UserRegisteredEvent` (identity) → `CreatePlayerProfileCommand`.
  `ProfileDataSeeder` garantit le profil du compte système.
- **Onboarding** : la première partie humaine terminée vaut onboarding acquis (`OnboardingCompletionHandler` sur
  `GameEndedEvent` de game).
- **Présence** (hors event store, ressource seule) : le BFF traduit les sessions STOMP en commandes
  (`PresenceCommand`) ; bail de 30 s renouvelé par lot, purge des sessions d'une instance au démarrage, fermeture de la
  dernière session → `offline_deadline_at` à +15 s, `PresenceOfflineSweeper` (5 s, `UPDATE` conditionnel) confirme et
  publie `PlayerWentOfflineEvent` dans la même transaction (forfait chez game, salles chez matchmaking). `IN_GAME` vient des parties humaines en
  cours (`PresenceGameHandler` sur la création et la fin d'une partie).

## Read models et ressources

Le `@QueryHandler` renvoie le record du domaine tel qu'il est stocké, `null` s'il n'existe pas ; la projection émet
ensuite chaque événement du domaine en `EventEnvelope` ([ADR 0002](../../docs/backend/decisions/0002-vues-servies-bff-passerelle.md),
avenant du 2026-12-03).

| Projection (groupe) | Table | Ressource |
|---|---|---|
| `PlayerProfileProjection` (`player-profile-projection`) | `player_profile` | `profile` → `PlayerProfile`, puis `PlayerProfileEvent` |
| `PlayerSettingsProjection` (`player-settings-projection`) | `player_settings` | `profile-settings` → `PlayerSettings` (valeurs par défaut à la version -1 avant tout réglage), puis `PlayerSettingsEvent` |
| `RelationProjection` (`relation-projection`) | `player_follow`, `player_block` (une ligne par paire, gardée après la fin) | `player-follow` (`suiveur:suivi`) → `PlayerFollow`, `player-block` (`bloqueur:bloqué`) → `PlayerBlock`, puis leurs événements |
| `PlayerPopularityProjection` (`relation-projection`) | `player_popularity` | `player-popularity` → `PlayerPopularity`, puis `PlayerPopularityEvent` |
| `PresenceService` (hors event store) | `presence_entry`, `presence_session` | `presence` → `PlayerPresence` public (`ONLINE\|IN_GAME\|OFFLINE`, `lastSeenAt`), valeur entière à chaque changement de statut, version incrémentée atomiquement (`nextVersion`) |

Autres lectures (`joutio-player-domain`) : `ProfileQuery` (`GetProfileSuggestionsQuery`,
`CountImageReferencesQuery`, `CheckPseudonymAvailabilityQuery`), `RelationQuery` (`GetFollowsQuery` → `FollowPage` :
ids dans l'ordre de suivi, `GetBlockedPlayersQuery`, `GetBlockRelationsQuery`). Suppression de compte
(`AccountDeletionHandler`) : tables du joueur, agrégats `profile:`, `settings:`, `popularity:`, `follow:`, `block:`
effacés de l'event store ; les joueurs encore reliés ne le comptent plus (commandes de popularité).

## Contrats consommés

`joutio-identity-domain` (inscription, suppression), `joutio-game-domain` (parties : onboarding, `IN_GAME`). Aucune
requête sortante à l'exécution.

## Commandes

```bash
mvn -q -pl joutio-player-domain test
mvn -pl joutio-player-infrastructure test
```

## Pièges

- `PseudonymGenerator` est déterministe (id du joueur + tentative) : une inscription rejouée propose le même pseudonyme.