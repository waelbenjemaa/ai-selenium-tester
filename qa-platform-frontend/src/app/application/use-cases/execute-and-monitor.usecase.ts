import {
  ExecutionAccepted,
  ExecutionStatus,
  StartExecutionInput,
  TestReport
} from '../../domain/models/execution-report.model';
import { ExecutionReportGatewayPort } from '../../domain/ports/execution-report-gateway.port';

export class ExecuteAndMonitorUseCase {
  constructor(private readonly executionReportGateway: ExecutionReportGatewayPort) {}

  async launch(input: StartExecutionInput): Promise<ExecutionAccepted> {
    return this.executionReportGateway.startExecution(input);
  }

  async fetchStatus(executionRunId: string): Promise<ExecutionStatus> {
    return this.executionReportGateway.getExecutionStatus(executionRunId);
  }

  async fetchReport(executionRunId: string): Promise<TestReport> {
    return this.executionReportGateway.getWebReport(executionRunId);
  }
}
