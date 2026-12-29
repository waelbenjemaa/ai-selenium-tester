package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.ExportFormat;
import com.qaplatform.seleniumrunner.domain.model.TestReport;

public interface ReportExportPort {
    byte[] exportReport(TestReport report, ExportFormat format);
}
