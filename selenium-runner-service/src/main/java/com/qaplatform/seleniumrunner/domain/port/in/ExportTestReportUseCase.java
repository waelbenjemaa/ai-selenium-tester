package com.qaplatform.seleniumrunner.domain.port.in;

import com.qaplatform.seleniumrunner.application.dto.ExportedReportDto;
import com.qaplatform.seleniumrunner.domain.model.ExportFormat;
import java.util.UUID;

public interface ExportTestReportUseCase {
    ExportedReportDto export(UUID executionRunId, ExportFormat format);
}
