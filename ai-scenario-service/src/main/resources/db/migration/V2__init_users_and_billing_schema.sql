CREATE TABLE app_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(512),
    full_name VARCHAR(255) NOT NULL,
    auth_provider VARCHAR(32) NOT NULL CHECK (auth_provider IN ('LOCAL', 'GOOGLE')),
    google_sub VARCHAR(255),
    country_code VARCHAR(8) NOT NULL DEFAULT 'FR',
    preferred_currency VARCHAR(8) NOT NULL DEFAULT 'EUR',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_app_users_email ON app_users (email);

CREATE TABLE payment_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id VARCHAR(128) NOT NULL,
    project_id UUID NOT NULL,
    campaign_id UUID,
    step_count INTEGER NOT NULL CHECK (step_count >= 0),
    used_platform_fallback_key BOOLEAN NOT NULL DEFAULT FALSE,
    steps_cost_eur NUMERIC(12, 4) NOT NULL CHECK (steps_cost_eur >= 0),
    ai_token_cost_eur NUMERIC(12, 4) NOT NULL CHECK (ai_token_cost_eur >= 0),
    currency VARCHAR(8) NOT NULL,
    exchange_rate NUMERIC(12, 6) NOT NULL CHECK (exchange_rate > 0),
    total_amount NUMERIC(12, 4) NOT NULL CHECK (total_amount >= 0),
    status VARCHAR(24) NOT NULL CHECK (status IN ('PAID', 'BYPASSED_DEV', 'FAILED')),
    card_last4 VARCHAR(4),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payment_transactions_user ON payment_transactions (user_id, project_id, created_at DESC);
