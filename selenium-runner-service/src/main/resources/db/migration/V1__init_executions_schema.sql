CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE execution_runs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL,
    campaign_id UUID NOT NULL,
    triggered_by_user_id VARCHAR(128) NOT NULL,
    target_url VARCHAR(2048) NOT NULL,
    browser_type VARCHAR(32) NOT NULL CHECK (browser_type IN ('CHROME', 'FIREFOX', 'EDGE')),
    headless BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(32) NOT NULL CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'ABORTED')),
    total_scenarios INTEGER NOT NULL DEFAULT 0,
    success_count INTEGER NOT NULL DEFAULT 0,
    failed_count INTEGER NOT NULL DEFAULT 0,
    error_count INTEGER NOT NULL DEFAULT 0,
    started_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_execution_runs_project_id ON execution_runs (project_id);

CREATE TABLE scenario_executions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    execution_run_id UUID NOT NULL REFERENCES execution_runs(id) ON DELETE CASCADE,
    scenario_id UUID NOT NULL,
    page_url VARCHAR(2048) NOT NULL,
    page_title VARCHAR(512) NOT NULL,
    feature_name VARCHAR(255) NOT NULL,
    scenario_code VARCHAR(64) NOT NULL,
    scenario_title VARCHAR(512) NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('SUCCESS', 'FAILED', 'ERROR')),
    input_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    expected_output TEXT NOT NULL DEFAULT '',
    actual_output TEXT NOT NULL DEFAULT '',
    execution_logs TEXT NOT NULL DEFAULT '',
    error_stacktrace TEXT,
    duration_ms BIGINT NOT NULL DEFAULT 0 CHECK (duration_ms >= 0),
    executed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_scenario_executions_run_id ON scenario_executions (execution_run_id);

CREATE TABLE step_execution_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scenario_execution_id UUID NOT NULL REFERENCES scenario_executions(id) ON DELETE CASCADE,
    step_order INTEGER NOT NULL CHECK (step_order > 0),
    action_type VARCHAR(32) NOT NULL,
    target_locator VARCHAR(1024) NOT NULL DEFAULT '',
    input_value TEXT NOT NULL DEFAULT '',
    output_obtained TEXT NOT NULL DEFAULT '',
    status VARCHAR(16) NOT NULL CHECK (status IN ('SUCCESS', 'FAILED', 'ERROR')),
    log_message TEXT NOT NULL DEFAULT '',
    duration_ms BIGINT NOT NULL DEFAULT 0 CHECK (duration_ms >= 0),
    executed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
