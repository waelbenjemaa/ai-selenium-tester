package com.qaplatform.quotabilling.domain.port.in;

import com.qaplatform.quotabilling.application.command.AuthorizeQuotaCommand;
import com.qaplatform.quotabilling.application.dto.QuotaAuthorizationResultDto;

public interface AuthorizeQuotaUseCase {
    QuotaAuthorizationResultDto authorize(AuthorizeQuotaCommand command);
}
