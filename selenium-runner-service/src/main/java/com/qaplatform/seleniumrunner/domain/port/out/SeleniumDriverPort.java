package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.ScenarioExecution;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import java.util.List;

public interface SeleniumDriverPort {
    List<ScenarioExecution> executeScenarios(
            BrowserType browserType,
            boolean headless,
            List<ScenarioToExecute> scenarios);
}
