package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.AiProviderConfig;
import com.qaplatform.aiscenario.domain.model.KeySource;

public interface ApiKeyResolverPort {
    ResolvedApiKey resolve(AiProviderConfig config);

    record ResolvedApiKey(String apiKey, KeySource keySource) {
        @Override
        public String toString() {
            return "ResolvedApiKey[keySource=" + keySource + ", apiKey=***MASKED***]";
        }
    }
}
