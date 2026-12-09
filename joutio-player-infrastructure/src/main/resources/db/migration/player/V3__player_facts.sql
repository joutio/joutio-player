-- Joutio player — agrégats en faits (ADR 0004) : présence en agrégat, suivis de sujets venus de theme, titre porté
-- typé, popularité en projection.

-- Présence : l'agrégat PlayerPresenceAggregate remplace les sessions et l'échéance en base ; le read model ne garde
-- que le statut servi et la partie en cours.
DROP TABLE public.presence_session;
DROP TABLE public.presence_entry;

CREATE TABLE public.player_presence (
    user_id character varying(255) PRIMARY KEY,
    status character varying(16) NOT NULL,
    last_seen_at timestamp(6) with time zone,
    game_id character varying(255),
    version bigint NOT NULL
);
CREATE INDEX idx_player_presence_game ON public.player_presence (game_id);

COMMENT ON COLUMN public.player_presence.game_id IS 'Partie en cours, jamais servie : retrouve les joueurs d''une partie annulée';

-- Suivis de sujets (PlayerTopicFollowAggregate) : une ligne par paire, gardée après « ne plus suivre ».
CREATE TABLE public.player_topic_follow (
    user_id character varying(255) NOT NULL,
    topic_id character varying(255) NOT NULL,
    followed boolean NOT NULL,
    changed_at timestamp(6) with time zone NOT NULL,
    version bigint NOT NULL,
    CONSTRAINT player_topic_follow_pkey PRIMARY KEY (user_id, topic_id)
);
CREATE INDEX idx_player_topic_follow_player_at ON public.player_topic_follow (user_id, changed_at DESC);

-- Titre porté : un sujet et un palier, plus une clé texte.
ALTER TABLE public.player_profile DROP COLUMN equipped_title;
ALTER TABLE public.player_profile
    ADD COLUMN equipped_title_topic_id character varying(255),
    ADD COLUMN equipped_title_tier character varying(32);

-- Popularité : comptée par la projection des suivis, version de ligne (verrouillage optimiste).
COMMENT ON TABLE public.player_popularity IS 'Abonnés et abonnements comptés par relation-projection ; version de la ligne';
