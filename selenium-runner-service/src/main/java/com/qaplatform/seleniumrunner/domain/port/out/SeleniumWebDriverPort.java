package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.PreAuthConfig;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import com.qaplatform.seleniumrunner.domain.model.TestExecutionResult;

public interface SeleniumWebDriverPort {
    SessionHandle openSession(BrowserType browserType, boolean headless);

    TestExecutionResult executeScenario(
            SessionHandle session,
            String defaultTargetUrl,
            ScenarioToExecute scenario,
            PreAuthConfig authConfig);

    void closeSession(SessionHandle session);

    interface SessionHandle {}
}
