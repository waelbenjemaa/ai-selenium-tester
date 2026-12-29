export type BrowserType = 'CHROME' | 'FIREFOX';
export type TestStatus = 'SUCCESS' | 'FAILED' | 'ERROR';
export type ExecutionRunStatus = 'PENDING' | 'RUNNING' | 'COMPLETED' | 'FAILED';
export type ExportFormat = 'JSON' | 'CSV';

export interface StartExecutionInput {
  projectId: string;
  campaignId: string;
  targetUrlOverride: string | null;
  selectedScenarioIds: string[] | null;
  browserType: BrowserType;
  headless: boolean;
}

export interface ExecutionAccepted {
  executionRunId: string;
  reportId: string;
  campaignId: string;
  targetUrl: string;
  browserType: BrowserType;
  status: ExecutionRunStatus;
  totalTests: number;
  startedAt: string;
}

export interface ExecutionStatus {
  executionRunId: string;
  reportId: string;
  status: ExecutionRunStatus;
  browserType: BrowserType;
  totalTests: number;
  completedTests: number;
  successCount: number;
  failedCount: number;
  errorCount: number;
  passRatePercent: number;
  totalDurationMs: number;
  errorMessage: string | null;
  startedAt: string;
  generatedAt: string | null;
}

export interface StepExecutionDetail {
  id: string;
  stepOrder: number;
  actionType: string;
  locatorStrategy: string;
  locatorValue: string;
  inputData: string;
  expectedOutput: string;
  outputObtained: string;
  status: TestStatus;
  logMessage: string;
  durationMs: number;
  executedAt: string;
}

export interface TestExecutionResult {
  id: string;
  scenarioId: string;
  pageUrl: string;
  pageTitle: string;
  featureName: string;
  scenarioCode: string;
  scenarioTitle: string;
  status: TestStatus;
  inputs: Record<string, string>;
  expectedOutput: string;
  actualOutput: string;
  logs: string[];
  errorStacktrace: string | null;
  durationMs: number;
  executedAt: string;
  stepDetails: StepExecutionDetail[];
}

export interface ReportKpiSummary {
  totalTests: number;
  completedTests: number;
  successCount: number;
  failedCount: number;
  errorCount: number;
  passRatePercent: number;
  totalDurationMs: number;
}

export interface TestReport {
  reportId: string;
  executionRunId: string;
  projectId: string;
  campaignId: string;
  targetUrl: string;
  browserType: BrowserType;
  status: ExecutionRunStatus;
  kpis: ReportKpiSummary;
  startedAt: string;
  generatedAt: string | null;
  results: TestExecutionResult[];
}

export interface ExportedReportFile {
  blob: Blob;
  fileName: string;
}
