package com.qaplatform.seleniumrunner.application.usecase;

import com.qaplatform.seleniumrunner.application.dto.ExportedReportDto;
import com.qaplatform.seleniumrunner.domain.exception.ExecutionNotFoundException;
import com.qaplatform.seleniumrunner.domain.model.ExportFormat;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.port.in.ExportTestReportUseCase;
import com.qaplatform.seleniumrunner.domain.port.out.ReportExportPort;
import com.qaplatform.seleniumrunner.domain.port.out.TestReportRepositoryPort;
import java.util.UUID;

public class ExportTestReportService implements ExportTestReportUseCase {

    private final TestReportRepositoryPort reportRepositoryPort;
    private final ReportExportPort reportExportPort;

    public ExportTestReportService(
            TestReportRepositoryPort reportRepositoryPort,
            ReportExportPort reportExportPort) {
        this.reportRepositoryPort = reportRepositoryPort;
        this.reportExportPort = reportExportPort;
    }

    @Override
    public ExportedReportDto export(UUID executionRunId, ExportFormat format) {
        TestReport report = reportRepositoryPort.findByExecutionRunId(executionRunId)
                .orElseThrow(() -> new ExecutionNotFoundException(executionRunId));

        byte[] payload = reportExportPort.exportReport(report, format);
        String contentType = format == ExportFormat.CSV
                ? "text/csv; charset=UTF-8"
                : "application/json; charset=UTF-8";
        String ext = format == ExportFormat.CSV ? "csv" : "json";
        String fileName = "qa-report-" + executionRunId + "." + ext;

        return new ExportedReportDto(payload, contentType, fileName);
    }
}
