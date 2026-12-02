CREATE TABLE admin_user (
    id             UUID PRIMARY KEY,
    oidc_subject   VARCHAR(255) NOT NULL UNIQUE,
    display_name   VARCHAR(80)  NOT NULL,
    token_version  INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL
);

CREATE TABLE wichtel_session (
    id                 UUID PRIMARY KEY,
    admin_id           UUID          NOT NULL REFERENCES admin_user (id),
    name               VARCHAR(80)   NOT NULL,
    budget             NUMERIC(8, 2) NOT NULL,
    gift_date          DATE          NOT NULL,
    gift_time          TIME,
    location           VARCHAR(200),
    note               VARCHAR(1000),
    invite_code        VARCHAR(64)   NOT NULL UNIQUE,
    status             VARCHAR(16)   NOT NULL,
    admin_participates BOOLEAN       NOT NULL,
    rolled_at          TIMESTAMPTZ,
    revealed_at        TIMESTAMPTZ,
    created_at         TIMESTAMPTZ   NOT NULL,
    CONSTRAINT wichtel_session_status_check CHECK (status IN ('OPEN', 'ROLLED'))
);

CREATE INDEX wichtel_session_admin_idx ON wichtel_session (admin_id);

CREATE TABLE member (
    id                   UUID PRIMARY KEY,
    session_id           UUID         NOT NULL REFERENCES wichtel_session (id) ON DELETE CASCADE,
    display_name         VARCHAR(40)  NOT NULL,
    name_key             VARCHAR(40)  NOT NULL,
    -- Null for the organiser's own seat: they sign in through SSO, never with a password.
    password_hash        VARCHAR(255),
    must_change_password BOOLEAN      NOT NULL DEFAULT FALSE,
    token_version        INTEGER      NOT NULL DEFAULT 0,
    admin_id             UUID REFERENCES admin_user (id),
    wish                 VARCHAR(400),
    wish_updated_at      TIMESTAMPTZ,
    envelope_opened_at   TIMESTAMPTZ,
    joined_at            TIMESTAMPTZ  NOT NULL,
    CONSTRAINT member_name_unique UNIQUE (session_id, name_key)
);

CREATE INDEX member_session_idx ON member (session_id);

CREATE TABLE exclusion (
    id          UUID PRIMARY KEY,
    session_id  UUID NOT NULL REFERENCES wichtel_session (id) ON DELETE CASCADE,
    -- Stored with member_a < member_b so one unordered pair has exactly one row.
    member_a_id UUID NOT NULL REFERENCES member (id) ON DELETE CASCADE,
    member_b_id UUID NOT NULL REFERENCES member (id) ON DELETE CASCADE,
    created_at  TIMESTAMPTZ NOT NULL,
    CONSTRAINT exclusion_pair_unique UNIQUE (member_a_id, member_b_id)
);

CREATE TABLE assignment (
    id          UUID PRIMARY KEY,
    session_id  UUID NOT NULL REFERENCES wichtel_session (id) ON DELETE CASCADE,
    giver_id    UUID NOT NULL UNIQUE REFERENCES member (id) ON DELETE CASCADE,
    receiver_id UUID NOT NULL REFERENCES member (id) ON DELETE CASCADE
);

CREATE INDEX assignment_session_idx ON assignment (session_id);
