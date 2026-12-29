package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.LlmGenerationResult;
import com.qaplatform.aiscenario.domain.model.RandomTestDataResult;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import java.util.List;

public interface LlmClientPort {
    String resolveEffectiveModel(AiProvider provider, String requestedModel);

    LlmGenerationResult generateOrganizedScenarios(
            AiProvider provider,
            String modelName,
            String apiKey,
            String targetUrl,
            List<CrawledPageContent> crawledPages);

    LlmGenerationResult generateSecurityScenarios(
            AiProvider provider,
            String modelName,
            String apiKey,
            String targetUrl,
            SecurityRequirementLevel securityLevel,
            List<CrawledPageContent> crawledPages);

    RandomTestDataResult generateTestDatasets(
            AiProvider provider,
            String modelName,
            String apiKey,
            TestScenario scenario,
            List<TestDataCategory> categories,
            int count);
}
