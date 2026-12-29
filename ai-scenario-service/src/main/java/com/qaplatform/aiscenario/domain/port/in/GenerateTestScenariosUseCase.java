package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.application.command.GenerateScenariosCommand;
import com.qaplatform.aiscenario.application.dto.GeneratedCampaignResultDto;

public interface GenerateTestScenariosUseCase {
    GeneratedCampaignResultDto generate(GenerateScenariosCommand command);
}
