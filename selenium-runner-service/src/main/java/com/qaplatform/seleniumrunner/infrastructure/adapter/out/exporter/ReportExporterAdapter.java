package com.qaplatform.seleniumrunner.infrastructure.adapter.out.exporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.qaplatform.seleniumrunner.domain.model.ExportFormat;
import com.qaplatform.seleniumrunner.domain.model.TestExecutionResult;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.port.out.ReportExportPort;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

@Component
public class ReportExporterAdapter implements ReportExportPort {

    private final ObjectMapper prettyObjectMapper;

    public ReportExporterAdapter(ObjectMapper objectMapper) {
        this.prettyObjectMapper = objectMapper.copy()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public byte[] exportReport(TestReport report, ExportFormat format) {
        return switch (format) {
            case JSON -> exportAsJson(report);
            case CSV -> exportAsCsv(report);
        };
    }

    private byte[] exportAsJson(TestReport report) {
        try {
            return prettyObjectMapper.writeValueAsBytes(report);
        } catch (Exception ex) {
            throw new IllegalStateException("Erreur lors de l'export JSON du rapport : " + ex.getMessage(), ex);
        }
    }

    private byte[] exportAsCsv(TestReport report) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT)) {

            csvPrinter.printRecord(
                    "report_id",
                    "execution_run_id",
                    "target_url",
                    "browser_type",
                    "page_title",
                    "feature_name",
                    "scenario_code",
                    "scenario_title",
                    "status",
                    "inputs",
                    "expected_output",
                    "actual_output",
                    "logs_summary",
                    "duration_ms",
                    "executed_at");

            for (TestExecutionResult r : report.results()) {
                String inputsJson = prettyObjectMapper.writeValueAsString(r.inputs());
                String logsJoined = String.join(" | ", r.logs());
                csvPrinter.printRecord(
                        report.reportId(),
                        report.executionRunId(),
                        report.targetUrl(),
                        report.browserType().name(),
                        r.pageTitle(),
                        r.featureName(),
                        r.scenarioCode(),
                        r.scenarioTitle(),
                        r.status().name(),
                        inputsJson,
                        r.expectedOutput(),
                        r.actualOutput(),
                        logsJoined,
                        r.durationMs(),
                        r.executedAt());
            }
            csvPrinter.flush();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Erreur lors de l'export CSV du rapport : " + ex.getMessage(), ex);
        }
    }
}
