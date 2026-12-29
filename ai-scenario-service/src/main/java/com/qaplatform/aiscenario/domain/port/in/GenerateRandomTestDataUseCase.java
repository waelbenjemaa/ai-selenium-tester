package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.application.command.GenerateRandomTestDataCommand;
import com.qaplatform.aiscenario.application.dto.GeneratedTestDataOutcomeDto;

public interface GenerateRandomTestDataUseCase {
    GeneratedTestDataOutcomeDto generateRandomData(GenerateRandomTestDataCommand command);
}
