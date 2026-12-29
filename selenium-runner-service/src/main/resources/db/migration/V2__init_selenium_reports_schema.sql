CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE test_reports (
    report_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    execution_run_id UUID NOT NULL UNIQUE,
    project_id UUID NOT NULL,
    campaign_id UUID NOT NULL,
    triggered_by_user_id VARCHAR(128) NOT NULL,
    target_url VARCHAR(2048) NOT NULL,
    browser_type VARCHAR(32) NOT NULL CHECK (browser_type IN ('CHROME', 'FIREFOX')),
    headless BOOLEAN NOT NULL DEFAULT TRUE,
    run_status VARCHAR(32) NOT NULL CHECK (run_status IN ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED')),
    total_tests INTEGER NOT NULL DEFAULT 0 CHECK (total_tests >= 0),
    completed_tests INTEGER NOT NULL DEFAULT 0 CHECK (completed_tests >= 0),
    success_count INTEGER NOT NULL DEFAULT 0 CHECK (success_count >= 0),
    failed_count INTEGER NOT NULL DEFAULT 0 CHECK (failed_count >= 0),
    error_count INTEGER NOT NULL DEFAULT 0 CHECK (error_count >= 0),
    pass_rate_percent NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    total_duration_ms BIGINT NOT NULL DEFAULT 0 CHECK (total_duration_ms >= 0),
    error_message TEXT,
    started_at TIMESTAMPTZ NOT NULL,
    generated_at TIMESTAMPTZ
);

CREATE INDEX idx_test_reports_project_id ON test_reports (project_id);
CREATE INDEX idx_test_reports_campaign_id ON test_reports (campaign_id);

CREATE TABLE test_execution_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id UUID NOT NULL REFERENCES test_reports(report_id) ON DELETE CASCADE,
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

CREATE INDEX idx_test_execution_results_report ON test_execution_results (report_id);

CREATE TABLE step_execution_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    execution_result_id UUID NOT NULL REFERENCES test_execution_results(id) ON DELETE CASCADE,
    step_order INTEGER NOT NULL CHECK (step_order > 0),
    action_type VARCHAR(32) NOT NULL,
    locator_strategy VARCHAR(32) NOT NULL,
    locator_value VARCHAR(1024) NOT NULL DEFAULT '',
    input_data TEXT NOT NULL DEFAULT '',
    expected_output TEXT NOT NULL DEFAULT '',
    output_obtained TEXT NOT NULL DEFAULT '',
    status VARCHAR(16) NOT NULL CHECK (status IN ('SUCCESS', 'FAILED', 'ERROR')),
    log_message TEXT NOT NULL DEFAULT '',
    duration_ms BIGINT NOT NULL DEFAULT 0 CHECK (duration_ms >= 0),
    executed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_step_execution_details_parent ON step_execution_details (execution_result_id, step_order);
