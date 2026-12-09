# AGENTS.md — joutio-player

Le contexte joueur ([ADR 0003](../../docs/backend/decisions/0003-decoupage-joueur-progression.md)) : profil public
(source d'existence et du pseudonyme), réglages privés, **présence**, suivis de joueurs et de sujets, blocages. Package
`com.joutio.player`, base `joutio_player`, port local 8088 (gRPC 18088). Service headless : le BFF l'interroge par le
bus. La progression (XP, Elo, badges, titres, récompenses) est chez `joutio-progression`.

Lire : `../../AGENTS.md`, [`docs/backend/`](../../docs/backend/hexagonal.md), exposition dans
[`docs/api/joueurs.md`](../../docs/api/joueurs.md) et [`docs/api/compte.md`](../../docs/api/compte.md).

## Agrégats

Service au [standard](../../docs/backend/standard-service.md) (ADR 0004) : agrégats à l'état minimal de leurs invariants
(jamais le record servi), un fait par changement, ids typés (`domain/identifier`) et préfixés dans l'event store.
Les commandes portent l'heure ; une commande par champ, jamais de correctif.

| Agrégat (id) | Commandes → faits |
|---|---|
| `PlayerProfileAggregate` (`profile:<joueur>`) | `CreatePlayerProfileCommand` (idempotente) → `PlayerProfileCreatedEvent` ; `UpdatePlayer{Pseudonym,Avatar,Bio,Country,Banner,EquippedTitle}Command` → `Player{Pseudonym,Avatar,Bio,Country,Banner,EquippedTitle}UpdatedEvent` |
| `PlayerSettingsAggregate` (`settings:<joueur>`) | `UpdatePlayer{Language,Interests,AutoTrain}Command` → `Player{Language,Interests,AutoTrain}UpdatedEvent` ; `CompleteOnboardingCommand` → `PlayerOnboardingCompletedEvent` |
| `PlayerFollowAggregate` (`follow:<suiveur>:<suivi>`) | `FollowPlayerCommand`, `UnfollowPlayerCommand` → `PlayerFollowedEvent`, `PlayerUnfollowedEvent` |
| `PlayerBlockAggregate` (`block:<bloqueur>:<bloqué>`) | `BlockPlayerCommand`, `UnblockPlayerCommand` → `PlayerBlockedEvent`, `PlayerUnblockedEvent` |
| `PlayerTopicFollowAggregate` (`topic-follow:<joueur>:<sujet>`) | `FollowTopicCommand`, `UnfollowTopicCommand` → `TopicFollowedEvent`, `TopicUnfollowedEvent` (theme en compte la popularité du sujet) |
| `PlayerPresenceAggregate` (`presence:<joueur>`, statut et partie en cours, cache `playerPresenceAggregateCache`) | `MarkPlayerOnlineCommand`, `MarkPlayerOfflineCommand` (BFF), `MarkPlayerInGameCommand`, `MarkPlayerOutOfGameCommand` (`PlayerPresenceGameHandler`, depuis les parties) → `PlayerWentOnlineEvent`, `PlayerWentOfflineEvent`, `PlayerWentInGameEvent`, `PlayerWentOutOfGameEvent` |

- **Aucun fait si rien ne change.** Seul le joueur modifie son profil et ses réglages (`requestedBy`,
  `ProfileNotOwnerProblem`). Effacer : `null` (avatar par défaut, bio, pays, bannière, titre) ; le BFF change une
  chaîne vide en `null`.
- **Value objects** (`domain/model`), validés à leur construction, problèmes sans id de joueur
  (`PlayerValueProblems`, `urn:joutio:profile:*`) : `Pseudonym`, `AvatarOptions` (≤ 2000, JSON DiceBear),
  `PlayerBio` (≤ 300, sans espaces autour), `CountryCode` (ISO 3166-1 alpha-2, en majuscules), `BannerUrl` (≤ 1024),
  `TitleTier`, `EquippedTitle`, `InterestCode`, `PlayerInterests` (3 au plus, sans doublon). Valeurs vides refusées.
  Les agrégats ne gardent que le droit (`requireOwner`) et l'idempotence. Sérialisés par leur valeur : le JSON ne
  change pas.
- **Pseudonyme** (`Pseudonym`) : 3–20 caractères `[A-Za-z][A-Za-z0-9_]*`, unique sans tenir compte de la casse
  (`key()`). Règle ensembliste hors de l'agrégat : `PlayerProfileCommandHandler` (application) traite la création et
  `UpdatePlayerPseudonymCommand`, réserve le pseudonyme (`PseudonymClaimPort`, table `pseudonym_claim`, transaction
  propre), appelle l'agrégat par son `Repository`, puis rend le nouveau si l'agrégat refuse ou l'ancien s'il accepte.
  Pseudonyme initial : `Pseudonym.proposedFor(joueur, tentative)` (déterministe), d'autres tirages s'il est pris, puis
  `Player_<suffixe>`. Compte système : `JoutioBot` (`ProfileDataSeeder`).
- **Titre porté** : valeur `EquippedTitle(topicId, TitleTier)`, sans libellé (le client compose « palier · sujet »
  dans la langue du lecteur). Player vérifie la forme du palier ; le BFF vérifie le titre débloqué chez progression.
  **Centres d'intérêt** : forme `[A-Z][A-Z_]*` ici, appartenance à `TopicCategory` vérifiée par le BFF.
- **Suivis et blocage** : idempotents, non destructifs. Se suivre ou se bloquer soi-même est refusé
  (`PlayerRelationProblems`). L'existence de la cible n'est pas vérifiée. Un blocage retire les suivis dans les deux
  sens (`BlockUnfollowHandler`) ; le BFF refuse défi, suivi et salon entre deux joueurs en relation de blocage,
  matchmaking annule leurs salles ouvertes.
- **Présence** : purement métier, un statut (`ONLINE`, `IN_GAME`, `OFFLINE`) et la partie en cours. Le BFF, seule
  surface websocket, compte les sessions dans son infrastructure : il marque le joueur en ligne à la première, hors ligne
  à la fermeture de la dernière. Sans délai de grâce ni balayeur côté player. `IN_GAME` suit les parties humaines
  (`PlayerPresenceGameHandler` sur la création, la fin et l'annulation d'une partie), et seulement en ligne.
  `PlayerWentOfflineEvent`, en partie ou non, clôt un duel par forfait (game) et libère les salles (matchmaking).

## Flux

- **Inscription** : `PlayerRegistrationHandler` sur `UserRegisteredEvent` (identity) → `CreatePlayerProfileCommand`.
  `ProfileDataSeeder` garantit le profil du compte système.
- **Onboarding** : la première partie humaine terminée vaut onboarding acquis (`OnboardingCompletionHandler` sur
  `GameEndedEvent` de game).
- **Suppression de compte** (`AccountDeletionHandler`, par les ports) : profil, réglages, présence, suivis, blocages,
  suivis de sujets, popularité et pseudonymes effacés, agrégats effacés de l'event store ; les joueurs encore reliés ne
  le comptent plus (`PlayerPopularityService`).

## Lectures

Le `@QueryHandler` renvoie le record de `domain/query` (`@QueryModel`), `null` s'il n'existe pas ; la projection émet
ensuite chaque fait en `EventEnvelope`, à sa séquence.

| Projection (groupe) | Table | Ressource |
|---|---|---|
| `PlayerProfileProjection` (`player-profile-projection`) | `player_profile` | `profile` → `PlayerProfile` (`PlayerProfile.apply`), puis `PlayerProfileEvent` |
| `PlayerSettingsProjection` (`player-settings-projection`) | `player_settings` | `profile-settings` → `PlayerSettings` (défauts à la version -1), puis `PlayerSettingsEvent` |
| `RelationProjection` (`relation-projection`) | `player_follow`, `player_block`, `player_topic_follow` (une ligne par paire, gardée après la fin), `player_popularity` | `player-follow`, `player-block`, `topic-follow` et leurs faits ; `player-popularity` → `PlayerPopularity` (à zéro, version -1, sans ligne), puis `PlayerPopularityUpdatedEvent` à la version de la ligne (`@Version`) ; `@ResetHandler` efface tout avant un rejeu |
| `PlayerPresenceProjection` (`player-presence-projection`) | `player_presence` (statut et partie en cours, jamais servie) | `presence` → `PlayerPresence` (hors ligne à la version -1), puis chacun de ses faits |

Autres lectures : `ProfileQuery` (`GetProfileSuggestionsQuery`, `CountImageReferencesQuery`,
`CheckPseudonymAvailabilityQuery`), `RelationQuery` (`GetFollowsQuery(SearchRequest)` → `SearchResponse<PlayerFollow>`,
suivis en cours, filtres `followerId`/`followedId`, plus récents d'abord ; `GetFollowedTopicsQuery` (1 000 au plus) ;
`GetBlockedPlayersQuery` ; `GetBlockRelationsQuery` → `List<PlayerIdentifier>`).

Persistance : entités `*JpaEntity`, méthodes dérivées seulement (`DerivedQueriesTest`), recherche du SDK pour les
suivis. Migration `V3` : `player_presence` remplace `presence_entry` et `presence_session`, `player_topic_follow`,
titre porté en deux colonnes.

## Contrats consommés

`joutio-identity-domain` (inscription, suppression), `joutio-game-domain` (parties : onboarding, `IN_GAME`). Aucune
requête sortante à l'exécution.

## Commandes

```bash
mvn -q -pl joutio-player-domain test
mvn -pl joutio-player-infrastructure test
```

## Pièges

- `Pseudonym.proposedFor` est déterministe (id du joueur + tentative) : une inscription rejouée propose le même
  pseudonyme.
