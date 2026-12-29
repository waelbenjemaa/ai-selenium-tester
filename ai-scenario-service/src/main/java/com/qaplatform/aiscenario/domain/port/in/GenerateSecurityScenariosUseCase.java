package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.application.command.GenerateSecurityScenariosCommand;
import com.qaplatform.aiscenario.application.dto.GeneratedCampaignResultDto;

public interface GenerateSecurityScenariosUseCase {
    GeneratedCampaignResultDto generateSecurity(GenerateSecurityScenariosCommand command);
}
