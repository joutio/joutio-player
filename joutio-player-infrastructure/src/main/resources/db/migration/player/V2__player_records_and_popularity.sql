-- Joutio player — records du domaine servis tels quels (ADR 0002, avenant du 2026-12-03) : version = séquence de
-- l'événement de l'agrégat, suivis et blocages gardés après leur fin, popularité en agrégat, présence versionnée.

-- Profil et réglages : la version valait séquence + 1, elle vaut la séquence.
UPDATE public.player_profile SET version = version - 1;
UPDATE public.player_settings SET version = version - 1;

-- Réglages : la date de fin de l'onboarding, telle que l'agrégat la porte (approchée pour les lignes existantes).
ALTER TABLE public.player_settings ADD COLUMN onboarding_completed_at timestamp(6) with time zone;
UPDATE public.player_settings SET onboarding_completed_at = now() WHERE onboarding_completed;
ALTER TABLE public.player_settings DROP COLUMN onboarding_completed;

-- Présence : sa version, incrémentée atomiquement à chaque changement de statut, remplace live_version.
ALTER TABLE public.presence_entry ADD COLUMN version bigint NOT NULL DEFAULT 0;
UPDATE public.presence_entry p SET version = l.version
FROM public.live_version l WHERE l.view = 'presence' AND l.user_id = p.user_id;
DROP TABLE public.live_version;

COMMENT ON COLUMN public.presence_entry.version IS 'Changements de statut, incrémentée atomiquement (UPDATE … RETURNING)';

-- Suivis et blocages : une ligne par paire, gardée après « ne plus suivre » ou un déblocage.
ALTER TABLE public.player_follow RENAME COLUMN followed_at TO changed_at;
ALTER TABLE public.player_follow
    ADD COLUMN followed boolean NOT NULL DEFAULT true,
    ADD COLUMN version bigint NOT NULL DEFAULT 0;
ALTER TABLE public.player_block RENAME COLUMN blocked_at TO changed_at;
ALTER TABLE public.player_block
    ADD COLUMN blocked boolean NOT NULL DEFAULT true,
    ADD COLUMN version bigint NOT NULL DEFAULT 0;

COMMENT ON COLUMN public.player_follow.followed IS 'Suivi en cours ; faux après « ne plus suivre »';
COMMENT ON COLUMN public.player_block.blocked IS 'Blocage en cours ; faux après un déblocage';

-- Popularité d'un joueur (PlayerPopularityAggregate) : abonnés et abonnements.
CREATE TABLE public.player_popularity (
    user_id character varying(255) PRIMARY KEY,
    followers integer NOT NULL,
    following integer NOT NULL,
    version bigint NOT NULL
);
