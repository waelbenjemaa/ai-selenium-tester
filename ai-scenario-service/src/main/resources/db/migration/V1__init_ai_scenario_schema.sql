CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE test_campaigns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL,
    created_by_user_id VARCHAR(128) NOT NULL,
    target_url VARCHAR(2048) NOT NULL,
    ai_provider VARCHAR(32) NOT NULL CHECK (ai_provider IN ('GEMINI', 'OPENAI', 'ANTHROPIC')),
    model_name VARCHAR(128) NOT NULL,
    used_platform_fallback_key BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(32) NOT NULL CHECK (status IN ('PENDING', 'GENERATING', 'READY', 'FAILED')),
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_test_campaigns_project_id ON test_campaigns (project_id);
CREATE INDEX idx_test_campaigns_user_id ON test_campaigns (created_by_user_id);

CREATE TABLE discovered_pages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campaign_id UUID NOT NULL REFERENCES test_campaigns(id) ON DELETE CASCADE,
    page_url VARCHAR(2048) NOT NULL,
    page_title VARCHAR(512) NOT NULL,
    page_path VARCHAR(1024) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_discovered_pages_campaign_id ON discovered_pages (campaign_id);

CREATE TABLE page_features (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    page_id UUID NOT NULL REFERENCES discovered_pages(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    priority VARCHAR(16) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_page_features_page_id ON page_features (page_id);

CREATE TABLE test_scenarios (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campaign_id UUID NOT NULL REFERENCES test_campaigns(id) ON DELETE CASCADE,
    feature_id UUID NOT NULL REFERENCES page_features(id) ON DELETE CASCADE,
    code VARCHAR(64) NOT NULL,
    title VARCHAR(512) NOT NULL,
    description TEXT,
    test_type VARCHAR(32) NOT NULL CHECK (test_type IN ('POSITIVE', 'NEGATIVE', 'BOUNDARY', 'SECURITY')),
    preconditions TEXT,
    expected_result TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_test_scenarios_campaign_id ON test_scenarios (campaign_id);
CREATE INDEX idx_test_scenarios_feature_id ON test_scenarios (feature_id);

CREATE TABLE test_steps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scenario_id UUID NOT NULL REFERENCES test_scenarios(id) ON DELETE CASCADE,
    step_order INTEGER NOT NULL CHECK (step_order > 0),
    action_type VARCHAR(32) NOT NULL CHECK (action_type IN ('NAVIGATE', 'CLICK', 'TYPE', 'SELECT', 'CLEAR', 'WAIT', 'ASSERT_TEXT', 'ASSERT_URL', 'ASSERT_VISIBLE')),
    locator_strategy VARCHAR(32) NOT NULL CHECK (locator_strategy IN ('NONE', 'ID', 'CSS', 'XPATH', 'NAME', 'LINK_TEXT')),
    locator_value VARCHAR(1024) NOT NULL DEFAULT '',
    input_data TEXT NOT NULL DEFAULT '',
    expected_output TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (scenario_id, step_order)
);

CREATE INDEX idx_test_steps_scenario_id ON test_steps (scenario_id);

CREATE TABLE quota_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id VARCHAR(128),
    project_id UUID NOT NULL,
    monthly_token_limit BIGINT NOT NULL CHECK (monthly_token_limit >= 0),
    remaining_tokens BIGINT NOT NULL CHECK (remaining_tokens >= 0),
    billing_period VARCHAR(7) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, project_id, billing_period)
);

CREATE TABLE quota_usage_ledger (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id VARCHAR(128) NOT NULL,
    project_id UUID NOT NULL,
    campaign_id UUID NOT NULL REFERENCES test_campaigns(id) ON DELETE CASCADE,
    ai_provider VARCHAR(32) NOT NULL CHECK (ai_provider IN ('GEMINI', 'OPENAI', 'ANTHROPIC')),
    model_name VARCHAR(128) NOT NULL,
    key_source VARCHAR(32) NOT NULL CHECK (key_source = 'PLATFORM_FALLBACK'),
    prompt_tokens BIGINT NOT NULL CHECK (prompt_tokens >= 0),
    completion_tokens BIGINT NOT NULL CHECK (completion_tokens >= 0),
    total_tokens BIGINT NOT NULL CHECK (total_tokens >= 0),
    estimated_cost_usd NUMERIC(12, 6) NOT NULL CHECK (estimated_cost_usd >= 0),
    billing_period VARCHAR(7) NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_quota_usage_ledger_lookup
    ON quota_usage_ledger (user_id, project_id, billing_period);
