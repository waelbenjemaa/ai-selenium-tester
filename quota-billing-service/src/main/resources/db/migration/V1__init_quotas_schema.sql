CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE quota_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope_type VARCHAR(16) NOT NULL CHECK (scope_type IN ('USER', 'PROJECT')),
    user_id VARCHAR(128),
    project_id UUID,
    ai_provider VARCHAR(32) NOT NULL CHECK (ai_provider IN ('ALL', 'GEMINI', 'OPENAI', 'ANTHROPIC')),
    monthly_token_limit BIGINT NOT NULL CHECK (monthly_token_limit >= 0),
    monthly_budget_usd NUMERIC(12, 4) NOT NULL CHECK (monthly_budget_usd >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_policy_scope_target CHECK (
        (scope_type = 'USER' AND user_id IS NOT NULL) OR
        (scope_type = 'PROJECT' AND project_id IS NOT NULL)
    )
);

CREATE UNIQUE INDEX uq_quota_policies_user
    ON quota_policies (user_id, ai_provider)
    WHERE scope_type = 'USER' AND active = TRUE;

CREATE UNIQUE INDEX uq_quota_policies_project
    ON quota_policies (project_id, ai_provider)
    WHERE scope_type = 'PROJECT' AND active = TRUE;

CREATE TABLE quota_reservations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id VARCHAR(128) NOT NULL,
    project_id UUID NOT NULL,
    campaign_id UUID NOT NULL,
    ai_provider VARCHAR(32) NOT NULL CHECK (ai_provider IN ('GEMINI', 'OPENAI', 'ANTHROPIC')),
    model_name VARCHAR(128) NOT NULL,
    reserved_tokens BIGINT NOT NULL CHECK (reserved_tokens > 0),
    status VARCHAR(24) NOT NULL CHECK (status IN ('RESERVED', 'SETTLED', 'RELEASED', 'EXPIRED')),
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_quota_reservations_lookup
    ON quota_reservations (user_id, project_id, status, expires_at);

CREATE TABLE llm_usage_ledger (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reservation_id UUID REFERENCES quota_reservations(id),
    user_id VARCHAR(128) NOT NULL,
    project_id UUID NOT NULL,
    campaign_id UUID NOT NULL,
    ai_provider VARCHAR(32) NOT NULL CHECK (ai_provider IN ('GEMINI', 'OPENAI', 'ANTHROPIC')),
    model_name VARCHAR(128) NOT NULL,
    key_source VARCHAR(32) NOT NULL CHECK (key_source = 'PLATFORM_FALLBACK'),
    prompt_tokens BIGINT NOT NULL CHECK (prompt_tokens >= 0),
    completion_tokens BIGINT NOT NULL CHECK (completion_tokens >= 0),
    total_tokens BIGINT GENERATED ALWAYS AS (prompt_tokens + completion_tokens) STORED,
    unit_cost_input_per_1m NUMERIC(10, 4) NOT NULL CHECK (unit_cost_input_per_1m >= 0),
    unit_cost_output_per_1m NUMERIC(10, 4) NOT NULL CHECK (unit_cost_output_per_1m >= 0),
    total_cost_usd NUMERIC(12, 6) NOT NULL CHECK (total_cost_usd >= 0),
    billing_period CHAR(7) NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_llm_usage_ledger_billing
    ON llm_usage_ledger (project_id, user_id, billing_period);
