package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.LlmGenerationResult;
import com.qaplatform.aiscenario.domain.model.RandomTestDataResult;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import java.util.List;

public interface LlmProviderAdapter {
    AiProvider supportedProvider();

    LlmGenerationResult generate(
            String modelName,
            String apiKey,
            String targetUrl,
            List<CrawledPageContent> crawledPages);

    LlmGenerationResult generateSecurity(
            String modelName,
            String apiKey,
            String targetUrl,
            SecurityRequirementLevel securityLevel,
            List<CrawledPageContent> crawledPages);

    RandomTestDataResult generateTestDatasets(
            String modelName,
            String apiKey,
            TestScenario scenario,
            List<TestDataCategory> categories,
            int count);
}
