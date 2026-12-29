import { HttpClient, HttpResponse } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  ExecutionAccepted,
  ExecutionStatus,
  ExportedReportFile,
  ExportFormat,
  StartExecutionInput,
  TestReport
} from '../../domain/models/execution-report.model';
import { ExecutionReportGatewayPort } from '../../domain/ports/execution-report-gateway.port';

export class HttpExecutionReportGatewayAdapter implements ExecutionReportGatewayPort {
  private readonly apiRoot = `${environment.apiBaseUrl}/api/v1`;

  constructor(private readonly http: HttpClient) {}

  startExecution(input: StartExecutionInput): Promise<ExecutionAccepted> {
    return firstValueFrom(
      this.http.post<ExecutionAccepted>(`${this.apiRoot}/executions`, {
        ...input,
        inlineScenarios: null
      })
    );
  }

  getExecutionStatus(executionRunId: string): Promise<ExecutionStatus> {
    return firstValueFrom(
      this.http.get<ExecutionStatus>(`${this.apiRoot}/executions/${executionRunId}/status`)
    );
  }

  getWebReport(executionRunId: string): Promise<TestReport> {
    return firstValueFrom(
      this.http.get<TestReport>(`${this.apiRoot}/reports/${executionRunId}`)
    );
  }

  async downloadReportFile(
    executionRunId: string,
    format: ExportFormat
  ): Promise<ExportedReportFile> {
    const response: HttpResponse<Blob> = await firstValueFrom(
      this.http.get(`${this.apiRoot}/reports/${executionRunId}/export`, {
        params: { format },
        observe: 'response',
        responseType: 'blob'
      })
    );
    const fallbackName = `qa-report-${executionRunId}.${format.toLowerCase()}`;
    const disposition = response.headers.get('Content-Disposition') ?? '';
    const match = /filename="?([^"]+)"?/i.exec(disposition);
    const fileName = match?.[1] ?? fallbackName;

    return {
      blob: response.body ?? new Blob(),
      fileName
    };
  }
}
