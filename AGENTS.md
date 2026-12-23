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
Les commandes ne portent pas d'instant : le handler le fixe (`GenericEventMessage.clock`) ; une commande par champ,
jamais de correctif.

| Agrégat (id) | Commandes → faits |
|---|---|
| `PlayerProfileAggregate` (`profile:<joueur>`) | `CreatePlayerProfileCommand` (idempotente) → `PlayerProfileCreatedEvent` ; `UpdatePlayer{Pseudonym,Bio,Country,Banner}Command` → `Player{Pseudonym,Bio,Country,Banner}UpdatedEvent` |
| `PlayerLockerAggregate` (`locker:<joueur>`, créé au premier fait) | Le joueur : `WearAvatarCommand`, `TakeOffAvatarCommand`, `WearTitleCommand`, `TakeOffTitleCommand` → `PlayerAvatarWornEvent`, `PlayerAvatarTakenOffEvent`, `PlayerTitleWornEvent`, `PlayerTitleTakenOffEvent` ; traduits (`LockerTranslationHandler`) : `GrantPremiumCosmeticsCommand`, `WithdrawPremiumCosmeticsCommand`, `AddRewardStyleCommand`, `AddReachedTitleCommand` → `PremiumCosmeticsGrantedEvent`, `PremiumCosmeticsWithdrawnEvent`, `RewardStyleAddedEvent`, `ReachedTitleAddedEvent` |
| `PlayerSettingsAggregate` (`settings:<joueur>`) | `UpdatePlayer{Language,AutoTrain}Command` → `Player{Language,AutoTrain}UpdatedEvent` |
| `PlayerFollowAggregate` (`follow:<suiveur>:<suivi>`) | `FollowPlayerCommand`, `UnfollowPlayerCommand` → `PlayerFollowedEvent`, `PlayerUnfollowedEvent` |
| `PlayerBlockAggregate` (`block:<bloqueur>:<bloqué>`) | `BlockPlayerCommand`, `UnblockPlayerCommand` → `PlayerBlockedEvent`, `PlayerUnblockedEvent` |
| `PlayerTopicFollowAggregate` (`topic-follow:<joueur>:<sujet>`) | `FollowTopicCommand`, `UnfollowTopicCommand` → `TopicFollowedEvent`, `TopicUnfollowedEvent` (theme en compte la popularité du sujet) |
| `PlayerPresenceAggregate` (`presence:<joueur>`, statut et partie en cours, cache `playerPresenceAggregateCache`) | `MarkPlayerOnlineCommand`, `MarkPlayerOfflineCommand` (BFF), `MarkPlayerInGameCommand`, `MarkPlayerOutOfGameCommand` (`PlayerPresenceGameHandler`, depuis les parties) → `PlayerWentOnlineEvent`, `PlayerWentOfflineEvent`, `PlayerWentInGameEvent`, `PlayerWentOutOfGameEvent` |

- **Aucun fait si rien ne change.** Seul le joueur modifie son profil et ses réglages (`requestedBy`,
  `ProfileNotOwnerProblem`). `ProfileNotFoundProblem` (`urn:joutio:profile:notFound`) : le refus des lecteurs (BFF)
  quand un joueur n'a pas de profil. Effacer : `null` (bio, pays, bannière) ; le BFF change une
  chaîne vide en `null`.
- **Value objects** (`domain/model`), validés à leur construction, problèmes sans id de joueur
  (`PlayerValueProblems`, `urn:joutio:profile:*`) : `Pseudonym`, `PlayerAvatar` (`AvatarStyle` et `AvatarTraits`, voir
  plus bas),
  `PlayerBio` (≤ 300, sans espaces autour), `CountryCode` (ISO 3166-1 alpha-2, en majuscules), `BannerUrl` (≤ 1024),
  `TitleTier`, `EquippedTitle`. Valeurs vides refusées.
  Sérialisés par leur valeur : le JSON ne change pas.
- **Pseudonyme** (`Pseudonym`) : 3–20 caractères `[A-Za-z][A-Za-z0-9_]*`, unique sans tenir compte de la casse
  (`key()`). Règle ensembliste : les handlers de création et de `UpdatePlayerPseudonymCommand` de l'agrégat
  reçoivent `PseudonymClaimPort` (`@AggregatePort`, table `pseudonym_claim`, transaction propre), vérifient le droit,
  réservent le nouveau pseudonyme, émettent le fait, puis rendent l'ancien.
  Pseudonyme initial : `Pseudonym.proposedFor(joueur, tentative)` (déterministe), d'autres tirages s'il est pris, puis
  `Player_<suffixe>`. Compte système : `JoutioBot` (`ProfileDataSeeder`).
- **Avatar** : `PlayerAvatar(AvatarStyle style, AvatarTraits traits)`, nul : les initiales. `AvatarStyle` : `BASE`
  (gratuit), `MICAH` (récompense ou Premium), `LORELEI` et `NOTIONISTS` (Premium) ; `AvatarTraits` : les attributs
  DiceBear (nom → valeur, 32 au plus), forme seule vérifiée (`urn:joutio:profile:avatarTraitsInvalid`), le catalogue
  des variantes reste aux clients. Read model : `avatar_style` et `avatar_traits` (jsonb).
- **Casier** (`PlayerLockerAggregate`) : ce que le joueur possède et ce qu'il porte, seul juge de l'invariant « ce
  qui est porté appartient au casier ». Il possède des styles débloqués par une récompense (pour toujours), le
  Premium en cours, et les paliers atteints par sujet ; `LockerStyles` juge l'accès d'un style (`AvatarStyleState` :
  `AVAILABLE`, `REWARD_LOCKED` → `urn:joutio:authorization:micahLocked`, `PREMIUM_LOCKED` →
  `urn:joutio:authorization:premiumRequired`), `ReachedTitles` celui d'un titre (`urn:joutio:profile:titleNotEarned`,
  avec `reachedGrade`, le palier le plus haut atteint dans le sujet, `NONE` sans aucun) ; problèmes dans
  `PlayerLockerProblems`. Ôter est libre. Un style perdu (fin du Premium) reste porté, mais ne se choisit plus.
  `LockerTranslationHandler` (groupe `locker-translation`) est la couche de traduction : Premium d'identity,
  `RewardUnlockedEvent(MICAH_AVATAR)` et `MasteryTierReachedEvent` de progression deviennent des commandes du casier ;
  c'est le seul endroit où une récompense devient un style. Le profil public reprend ce qui est porté.
- **Titre porté** : valeur `EquippedTitle(topicId, TitleTier)`, sans libellé (le client compose « palier · sujet »
  dans la langue du lecteur). Les paliers sont ceux de progression : player n'en connaît pas l'ordre, le plus haut
  atteint dans un sujet est le dernier atteint.
- **Suivis et blocage** : idempotents, non destructifs. Se suivre ou se bloquer soi-même est refusé
  (`PlayerRelationProblems`). L'existence de la cible n'est pas vérifiée. Un blocage retire les suivis dans les deux
  sens (`BlockUnfollowHandler`). `FollowPlayerCommand` reçoit `PlayerBlocksPort` (`@AggregatePort`) : un suivi
  entre deux joueurs en relation de blocage, dans un sens ou dans l'autre, est refusé d'un refus générique
  (`urn:joutio:player:unavailable`), avec le léger retard de la copie accepté. Matchmaking refuse défi et salon
  partagé entre eux, et annule leurs salles ouvertes.
- **Présence** : purement métier, un statut (`ONLINE`, `IN_GAME`, `OFFLINE`) et la partie en cours. Le BFF, seule
  surface websocket, compte les sessions dans son infrastructure : il marque le joueur en ligne à la première, hors ligne
  à la fermeture de la dernière. Sans délai de grâce ni balayeur côté player. `IN_GAME` suit les parties humaines
  (`PlayerPresenceGameHandler` sur la création, la fin et l'annulation d'une partie), et seulement en ligne.
  `PlayerWentOfflineEvent`, en partie ou non, clôt un duel par forfait (game) et libère les salles (matchmaking).

## Flux

- **Inscription** : `PlayerRegistrationHandler` sur `UserRegisteredEvent` (identity) → `CreatePlayerProfileCommand`.
  `ProfileDataSeeder` garantit le profil du compte système.
- **Suppression de compte** (`AccountDeletionHandler`, par les ports) : profil, réglages, présence, casier, suivis, blocages,
  suivis de sujets, popularité et pseudonymes effacés, agrégats effacés de l'event store ; les joueurs encore reliés ne
  le comptent plus (`PlayerPopularityService`).

## Lectures

Le `@QueryHandler` renvoie le record de `domain/query` (`@QueryModel`), `null` s'il n'existe pas. Une projection ne
pousse le record entier, à sa version, qu'aux requêtes que le BFF écoute en abonnement : `GetProfileQuery`,
`GetProfileSettingsQuery` et `GetPlayerLockerQuery` (fil et canaux), et les veilles `Watch…` ; suivis, blocages,
popularité et présence se lisent ponctuellement.

| Projection (groupe) | Table | Ressource |
|---|---|---|
| `PlayerProfileProjection` (`player-profile-projection`) | `player_profile` | `profile` → `PlayerProfile` (`PlayerProfile.apply`), avec l'avatar et le titre portés (faits du casier), `premium`, recopié de `UserPremiumGrantedEvent`, `UserPremiumRevokedEvent`, `UserPremiumExpiredEvent` d'identity (`withPremium`), et `suspended`, recopié de `UserSuspendedEvent` et `UserReinstatedEvent` (`withSuspended`, motif et échéance privés) ; rien pour un joueur sans profil ; `version` = version de la ligne (0 à la création, +1 à chaque changement) ; `GetProfilesByIdsQuery` → les profils d'un lot (écrans du BFF) |
| `PlayerLockerProjection` (`player-locker-projection`) | `player_locker` | `locker` → `PlayerLocker` (porté, styles récompensés, Premium, état de chaque style ; vide à la version -1), à la séquence de l'agrégat |
| `PlayerSettingsProjection` (`player-settings-projection`) | `player_settings` | `profile-settings` → `PlayerSettings` (défauts à la version -1) |
| `RelationProjection` (`relation-projection`) | `player_follow`, `player_block`, `player_topic_follow` (une ligne par paire, gardée après la fin), `player_popularity` | `player-follow`, `player-block`, `topic-follow` ; `player-popularity` → `PlayerPopularity` (à zéro, version -1, sans ligne), à la version de la ligne (`@Version`) ; `@ResetHandler` efface tout avant un rejeu |
| `PlayerPresenceProjection` (`player-presence-projection`) | `player_presence` (statut et partie en cours, jamais servie) | `presence` → `PlayerPresence` (hors ligne à la version -1) ; `GetPresencesQuery` → les présences d'un lot, dans l'ordre demandé (écrans du BFF) |

Autres lectures : `ProfileQuery` (`GetProfileSuggestionsQuery`, `CountImageReferencesQuery`,
`CheckPseudonymAvailabilityQuery`), `RelationQuery` (`GetFollowsQuery(SearchRequest)` → `SearchResponse<PlayerFollow>`,
suivis en cours, filtres `followerId`/`followedId`, plus récents d'abord ; `GetFollowedTopicsQuery` (1 000 au plus, lue une fois) ; `WatchFollowedTopicsQuery(playerId)`, veille du fil du BFF :
aucune valeur initiale, puis chaque `PlayerTopicFollow` changé du joueur ; `WatchFollowsQuery(playerId)` et
`WatchBlocksQuery(playerId)`, veilles du fil du BFF : aucune valeur initiale, puis chaque `PlayerFollow` ou
`PlayerBlock` changé dont le joueur est l'une des deux parties ;
`GetBlocksQuery(SearchRequest)` → `SearchResponse<PlayerBlock>`, blocages en cours, filtre `blockerId`, plus récents
d'abord).

Persistance : entités `*JpaEntity`, méthodes dérivées seulement (`DerivedQueriesTest`), recherche du SDK pour les
suivis et les blocages. Migration `V3` : `player_presence` remplace `presence_entry` et `presence_session`, `player_topic_follow`,
titre porté en deux colonnes. Migration `V4` : avatar en `avatar_style` + `avatar_traits`, tables `cmd_*`. Migration
`V5` : `premium` du profil public. Migration `V6` : `player_locker`, `suspended` du profil, tables `cmd_player_*` retirées.

## Mini-projection côté commande

Faits lus par les `@AggregatePort`, jamais par un `@QueryHandler` (`ArchitectureTest`). Une ligne par fait, clé =
identifiant du fait, une seule source d'écriture : `PlayerFactsProjector`, groupe `player-command-rights`
(`PlayerFactsRepositoryPort`), rejouable avec son propre token.

- `cmd_block(blocker_id, blocked_id)` : `PlayerBlockedEvent`, `PlayerUnblockedEvent` ;
- `UserAccountDeletedEvent` efface les blocages du joueur et ceux qui le visent.

Les droits cosmétiques ne sont pas une copie : ils sont l'état du casier, un agrégat.

## Contrats consommés

`joutio-identity-domain` (inscription, suppression, Premium et son échéance, suspension), `joutio-game-domain` (parties :
`IN_GAME`), `joutio-progression-domain` (récompenses, paliers atteints). Aucune requête sortante à
l'exécution.

## Commandes

```bash
mvn -q -pl joutio-player-domain test
mvn -pl joutio-player-infrastructure test
```

## Pièges

- `Pseudonym.proposedFor` est déterministe (id du joueur + tentative) : une inscription rejouée propose le même
  pseudonyme.
