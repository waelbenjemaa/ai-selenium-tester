import {
  ExecutionAccepted,
  ExecutionStatus,
  ExportedReportFile,
  ExportFormat,
  StartExecutionInput,
  TestReport
} from '../models/execution-report.model';

export interface ExecutionReportGatewayPort {
  startExecution(input: StartExecutionInput): Promise<ExecutionAccepted>;
  getExecutionStatus(executionRunId: string): Promise<ExecutionStatus>;
  getWebReport(executionRunId: string): Promise<TestReport>;
  downloadReportFile(executionRunId: string, format: ExportFormat): Promise<ExportedReportFile>;
}
