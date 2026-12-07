-- Core schema for AI Interviewer platform (Day 2)

CREATE TABLE users (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email               VARCHAR(255) NOT NULL UNIQUE,
    google_sub          VARCHAR(255) UNIQUE,
    name                VARCHAR(255),
    given_name          VARCHAR(120),
    picture_url         TEXT,
    preferred_name      VARCHAR(120),
    phone               VARCHAR(32),
    phone_verified      BOOLEAN NOT NULL DEFAULT FALSE,
    signed_up           BOOLEAN NOT NULL DEFAULT FALSE,
    college             VARCHAR(255),
    graduation_year     INTEGER,
    target_role         VARCHAR(120),
    linkedin_url        VARCHAR(500),
    github_url          VARCHAR(500),
    show_on_leaderboard BOOLEAN NOT NULL DEFAULT TRUE,
    rank_name           VARCHAR(32) NOT NULL DEFAULT 'Soldier',
    points              INTEGER NOT NULL DEFAULT 0,
    at_risk             BOOLEAN NOT NULL DEFAULT FALSE,
    credits             INTEGER NOT NULL DEFAULT 0,
    free_status         VARCHAR(32) NOT NULL DEFAULT 'available',
    unlimited_until     TIMESTAMPTZ,
    is_admin            BOOLEAN NOT NULL DEFAULT FALSE,
    blocked             BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_rank_points ON users (rank_name, points DESC);

CREATE TABLE resumes (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    filename            VARCHAR(255) NOT NULL,
    content_type        VARCHAR(160),
    storage_key         VARCHAR(500) NOT NULL,
    extracted_text      TEXT,
    experienced         BOOLEAN NOT NULL DEFAULT FALSE,
    ats_score           INTEGER,
    ats_checks_json     JSONB,
    ats_suggestions_json JSONB,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_resumes_user_active ON resumes (user_id, is_active);

CREATE TABLE problems (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug                VARCHAR(120) NOT NULL UNIQUE,
    title               VARCHAR(255) NOT NULL,
    round_type          VARCHAR(32) NOT NULL, -- dsa, sql, system_design, frontend
    difficulty          VARCHAR(32) NOT NULL, -- Easy, Medium, Hard
    companies_json      JSONB NOT NULL DEFAULT '[]'::jsonb,
    topics_json         JSONB NOT NULL DEFAULT '[]'::jsonb,
    statement           TEXT NOT NULL,
    examples_json       JSONB NOT NULL DEFAULT '[]'::jsonb,
    constraints_json    JSONB NOT NULL DEFAULT '[]'::jsonb,
    fixed_preamble      TEXT,
    starter_code_json   JSONB NOT NULL DEFAULT '{}'::jsonb,
    sample_tests_json   JSONB NOT NULL DEFAULT '[]'::jsonb,
    hidden_tests_json   JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE interview_sessions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    round_type          VARCHAR(32) NOT NULL, -- dsa, resume, behavioral, system_design, gd
    interviewer_key     VARCHAR(32) NOT NULL,
    difficulty          VARCHAR(32),
    language            VARCHAR(32),
    company_tag         VARCHAR(80),
    topic_tag           VARCHAR(80),
    jd_text             TEXT,
    problem_id          UUID REFERENCES problems(id),
    livekit_room        VARCHAR(120) UNIQUE,
    status              VARCHAR(32) NOT NULL DEFAULT 'created', -- created, active, completed, failed
    end_reason          VARCHAR(64),
    duration_s          INTEGER,
    audio_recording_url TEXT,
    final_code          TEXT,
    stt_inr             NUMERIC(10, 4),
    llm_inr             NUMERIC(10, 4),
    tts_inr             NUMERIC(10, 4),
    report_inr          NUMERIC(10, 4),
    tokens_in           INTEGER,
    tokens_out          INTEGER,
    user_rating         INTEGER,
    user_comment        TEXT,
    connect_error       VARCHAR(500),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ended_at            TIMESTAMPTZ
);

CREATE INDEX idx_sessions_user_created ON interview_sessions (user_id, created_at DESC);

CREATE TABLE session_events (
    id                  BIGSERIAL PRIMARY KEY,
    session_id          UUID NOT NULL REFERENCES interview_sessions(id) ON DELETE CASCADE,
    timestamp_s         INTEGER NOT NULL,
    event_type          VARCHAR(48) NOT NULL, -- transcript, code_snapshot, diagram_snapshot, test_run, vision_metric
    payload_json        JSONB NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_session_events_session_ts ON session_events (session_id, timestamp_s);

CREATE TABLE session_reports (
    session_id          UUID PRIMARY KEY REFERENCES interview_sessions(id) ON DELETE CASCADE,
    status              VARCHAR(32) NOT NULL DEFAULT 'writing', -- writing, ready, unavailable
    unavailable_reason  TEXT,
    score               INTEGER,
    verdict             VARCHAR(32),
    verdict_note        TEXT,
    summary             TEXT,
    skills_json         JSONB,
    went_well_json      JSONB,
    went_wrong_json     JSONB,
    conduct_rating      VARCHAR(32),
    conduct_remarks     TEXT,
    next_steps_json     JSONB,
    speech_metrics_json JSONB,
    extra_json          JSONB,
    rank_before         VARCHAR(32),
    rank_after          VARCHAR(32),
    points_before       INTEGER,
    points_after        INTEGER,
    points_delta        INTEGER,
    promoted            BOOLEAN NOT NULL DEFAULT FALSE,
    demoted             BOOLEAN NOT NULL DEFAULT FALSE,
    at_risk             BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ready_at            TIMESTAMPTZ
);

CREATE TABLE notifications (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_id          UUID REFERENCES interview_sessions(id) ON DELETE SET NULL,
    kind                VARCHAR(48) NOT NULL,
    title               VARCHAR(255) NOT NULL,
    body                TEXT NOT NULL,
    is_read             BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_user_created ON notifications (user_id, created_at DESC);

CREATE TABLE grievances (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_id          UUID REFERENCES interview_sessions(id) ON DELETE SET NULL,
    category            VARCHAR(48) NOT NULL,
    body                TEXT NOT NULL,
    resolution          TEXT,
    resolved_by         VARCHAR(255),
    resolved_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE plans (
    id                  VARCHAR(64) PRIMARY KEY,
    name                VARCHAR(120) NOT NULL,
    credits             INTEGER,
    duration_days       INTEGER,
    price_inr           INTEGER NOT NULL,
    list_price_inr      INTEGER,
    featured            BOOLEAN NOT NULL DEFAULT FALSE,
    is_skip_wait        BOOLEAN NOT NULL DEFAULT FALSE,
    perks_json          JSONB NOT NULL DEFAULT '[]'::jsonb,
    stock_left          INTEGER,
    active              BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE orders (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    plan_id             VARCHAR(64) NOT NULL REFERENCES plans(id),
    razorpay_order_id   VARCHAR(120) UNIQUE,
    razorpay_payment_id VARCHAR(120),
    amount_inr          INTEGER NOT NULL,
    status              VARCHAR(32) NOT NULL DEFAULT 'created', -- created, paid, failed
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    paid_at             TIMESTAMPTZ
);
