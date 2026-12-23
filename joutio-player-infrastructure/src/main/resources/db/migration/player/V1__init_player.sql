-- Schéma de joutio-player : migrations compressées à la remise à zéro de la prod (2026-12-23).
-- Tables Axon (V0) fournies par le SDK. Une évolution ajoute une migration V2, V3…

CREATE TABLE cmd_block (
    blocker_id character varying(255) NOT NULL,
    blocked_id character varying(255) NOT NULL
);

CREATE TABLE player_block (
    blocker_id character varying(255) NOT NULL,
    blocked_id character varying(255) NOT NULL,
    changed_at timestamp(6) with time zone NOT NULL,
    blocked boolean DEFAULT true NOT NULL,
    version bigint DEFAULT 0 NOT NULL
);

CREATE TABLE player_follow (
    follower_id character varying(255) NOT NULL,
    followed_id character varying(255) NOT NULL,
    changed_at timestamp(6) with time zone NOT NULL,
    followed boolean DEFAULT true NOT NULL,
    version bigint DEFAULT 0 NOT NULL
);

CREATE TABLE player_locker (
    user_id character varying(255) NOT NULL,
    avatar_style character varying(32),
    avatar_traits jsonb,
    title_topic_id character varying(255),
    title_tier character varying(32),
    rewarded_styles jsonb NOT NULL,
    premium boolean NOT NULL,
    version bigint NOT NULL
);

CREATE TABLE player_popularity (
    user_id character varying(255) NOT NULL,
    followers integer NOT NULL,
    following integer NOT NULL,
    version bigint NOT NULL
);

CREATE TABLE player_presence (
    user_id character varying(255) NOT NULL,
    status character varying(16) NOT NULL,
    last_seen_at timestamp(6) with time zone,
    game_id character varying(255),
    version bigint NOT NULL
);

CREATE TABLE player_profile (
    user_id character varying(255) NOT NULL,
    pseudonym character varying(100) NOT NULL,
    bio character varying(300),
    country character varying(2),
    banner_url character varying(1024),
    version bigint NOT NULL,
    equipped_title_topic_id character varying(255),
    equipped_title_tier character varying(32),
    avatar_style character varying(32),
    avatar_traits jsonb,
    premium boolean DEFAULT false NOT NULL,
    suspended boolean DEFAULT false NOT NULL
);

CREATE TABLE player_settings (
    user_id character varying(255) NOT NULL,
    language character varying(5) NOT NULL,
    auto_train_on_timeout boolean NOT NULL,
    version bigint NOT NULL
);

CREATE TABLE player_topic_follow (
    user_id character varying(255) NOT NULL,
    topic_id character varying(255) NOT NULL,
    followed boolean NOT NULL,
    changed_at timestamp(6) with time zone NOT NULL,
    version bigint NOT NULL
);

CREATE TABLE pseudonym_claim (
    pseudonym_key character varying(100) NOT NULL,
    user_id character varying(255) NOT NULL,
    created_at timestamp without time zone NOT NULL
);

ALTER TABLE cmd_block
    ADD CONSTRAINT cmd_block_pkey PRIMARY KEY (blocker_id, blocked_id);

ALTER TABLE player_block
    ADD CONSTRAINT player_block_pkey PRIMARY KEY (blocker_id, blocked_id);

ALTER TABLE player_follow
    ADD CONSTRAINT player_follow_pkey PRIMARY KEY (follower_id, followed_id);

ALTER TABLE player_locker
    ADD CONSTRAINT player_locker_pkey PRIMARY KEY (user_id);

ALTER TABLE player_popularity
    ADD CONSTRAINT player_popularity_pkey PRIMARY KEY (user_id);

ALTER TABLE player_presence
    ADD CONSTRAINT player_presence_pkey PRIMARY KEY (user_id);

ALTER TABLE player_profile
    ADD CONSTRAINT player_profile_pkey PRIMARY KEY (user_id);

ALTER TABLE player_settings
    ADD CONSTRAINT player_settings_pkey PRIMARY KEY (user_id);

ALTER TABLE player_topic_follow
    ADD CONSTRAINT player_topic_follow_pkey PRIMARY KEY (user_id, topic_id);

ALTER TABLE pseudonym_claim
    ADD CONSTRAINT pseudonym_claim_pkey PRIMARY KEY (pseudonym_key);

CREATE INDEX idx_cmd_block_blocked ON cmd_block USING btree (blocked_id);

CREATE INDEX idx_player_block_blocked ON player_block USING btree (blocked_id);

CREATE INDEX idx_player_block_blocker_at ON player_block USING btree (blocker_id, changed_at DESC);

CREATE INDEX idx_player_follow_followed_at ON player_follow USING btree (followed_id, changed_at DESC);

CREATE INDEX idx_player_follow_follower_at ON player_follow USING btree (follower_id, changed_at DESC);

CREATE INDEX idx_player_presence_game ON player_presence USING btree (game_id);

CREATE INDEX idx_player_profile_banner_url ON player_profile USING btree (banner_url);

CREATE INDEX idx_player_profile_pseudonym ON player_profile USING btree (lower((pseudonym)::text));

CREATE INDEX idx_player_topic_follow_player_at ON player_topic_follow USING btree (user_id, changed_at DESC);

CREATE INDEX idx_pseudonym_claim_user ON pseudonym_claim USING btree (user_id);
