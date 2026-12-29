import { ExportFormat } from '../../domain/models/execution-report.model';
import { ExecutionReportGatewayPort } from '../../domain/ports/execution-report-gateway.port';
import { FileDownloadPort } from '../../domain/ports/file-download.port';

export class ExportReportUseCase {
  constructor(
    private readonly executionReportGateway: ExecutionReportGatewayPort,
    private readonly fileDownloadPort: FileDownloadPort
  ) {}

  async execute(executionRunId: string, format: ExportFormat): Promise<void> {
    const exported = await this.executionReportGateway.downloadReportFile(executionRunId, format);
    this.fileDownloadPort.saveBlobToDisk(exported.blob, exported.fileName);
  }
}
