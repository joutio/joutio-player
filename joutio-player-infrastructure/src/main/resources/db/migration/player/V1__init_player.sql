-- Joutio player — schéma initial : profil public, réglages privés, réservation des pseudonymes, présence, suivis de
-- joueurs et blocages, versions des vues surveillées par les caches du BFF.

-- Profil public (agrégat profil) ; version = séquence du dernier événement de l'agrégat appliqué.
CREATE TABLE public.player_profile (
    user_id character varying(255) PRIMARY KEY,
    pseudonym character varying(100) NOT NULL,
    avatar_options character varying(2000),
    bio character varying(300),
    country character varying(2),
    banner_url character varying(1024),
    equipped_title character varying(128),
    version bigint NOT NULL
);
CREATE INDEX idx_player_profile_pseudonym ON public.player_profile (lower(pseudonym));
CREATE INDEX idx_player_profile_banner_url ON public.player_profile (banner_url);

-- Réglages privés (agrégat réglages).
CREATE TABLE public.player_settings (
    user_id character varying(255) PRIMARY KEY,
    language character varying(5) NOT NULL,
    interests character varying(255) NOT NULL,
    auto_train_on_timeout boolean NOT NULL,
    onboarding_completed boolean NOT NULL,
    version bigint NOT NULL
);

CREATE TABLE public.pseudonym_claim (
    pseudonym_key character varying(100) NOT NULL,
    user_id character varying(255) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    CONSTRAINT pseudonym_claim_pkey PRIMARY KEY (pseudonym_key)
);
CREATE INDEX idx_pseudonym_claim_user ON public.pseudonym_claim (user_id);

COMMENT ON TABLE public.pseudonym_claim IS 'Réservation unique d''un pseudonyme (clé insensible à la casse)';

-- Présence à trois états : connexion (online) et partie en cours suivie depuis game.
CREATE TABLE public.presence_entry (
    user_id character varying(255) NOT NULL,
    last_seen_at timestamp without time zone,
    offline_deadline_at timestamp without time zone,
    online boolean NOT NULL,
    game_id character varying(255),
    CONSTRAINT presence_entry_pkey PRIMARY KEY (user_id)
);
CREATE INDEX idx_presence_entry_last_seen ON public.presence_entry (last_seen_at);
CREATE INDEX idx_presence_entry_offline_deadline ON public.presence_entry (offline_deadline_at);

COMMENT ON COLUMN public.presence_entry.online IS 'Au moins une session ouverte, ou grâce de déconnexion pas encore échue';
COMMENT ON COLUMN public.presence_entry.game_id IS 'Partie en cours (GameCreatedEvent), effacée à sa fin ou à son annulation';

CREATE TABLE public.presence_session (
    session_id character varying(255) NOT NULL,
    user_id character varying(255) NOT NULL,
    connected_at timestamp without time zone NOT NULL,
    instance_id character varying(255),
    last_seen_at timestamp without time zone NOT NULL,
    CONSTRAINT presence_session_pkey PRIMARY KEY (session_id)
);
CREATE INDEX idx_presence_session_instance ON public.presence_session (instance_id);
CREATE INDEX idx_presence_session_last_seen ON public.presence_session (last_seen_at);
CREATE INDEX idx_presence_session_user ON public.presence_session (user_id);

-- Version des vues surveillées par les caches du BFF : un compteur par vue et par joueur, incrémenté à chaque écriture
-- qui change la vue.
CREATE TABLE public.live_version (
    view character varying(64) NOT NULL,
    user_id character varying(255) NOT NULL,
    version bigint NOT NULL,
    PRIMARY KEY (view, user_id)
);
CREATE INDEX live_version_user_idx ON public.live_version (user_id);

COMMENT ON TABLE public.live_version IS 'Version des ressources surveillées hors event store : présence, relations, compteurs de suivis';

-- Suivis de joueurs et blocages.
CREATE TABLE public.player_follow (
    follower_id character varying(255) NOT NULL,
    followed_id character varying(255) NOT NULL,
    followed_at timestamp(6) with time zone NOT NULL,
    CONSTRAINT player_follow_pkey PRIMARY KEY (follower_id, followed_id)
);
CREATE INDEX idx_player_follow_follower_at ON public.player_follow (follower_id, followed_at DESC);
CREATE INDEX idx_player_follow_followed_at ON public.player_follow (followed_id, followed_at DESC);

CREATE TABLE public.player_block (
    blocker_id character varying(255) NOT NULL,
    blocked_id character varying(255) NOT NULL,
    blocked_at timestamp(6) with time zone NOT NULL,
    CONSTRAINT player_block_pkey PRIMARY KEY (blocker_id, blocked_id)
);
CREATE INDEX idx_player_block_blocker_at ON public.player_block (blocker_id, blocked_at DESC);
CREATE INDEX idx_player_block_blocked ON public.player_block (blocked_id);
