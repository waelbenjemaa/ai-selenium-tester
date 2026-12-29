package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.aiscenario.domain.exception.LlmIntegrationException;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import com.qaplatform.aiscenario.domain.model.GeneratedTestDataset;
import com.qaplatform.aiscenario.domain.model.PageFeature;
import com.qaplatform.aiscenario.domain.model.ScenarioKind;
import com.qaplatform.aiscenario.domain.model.StepInputValue;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.model.TestStep;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LlmStructuredPromptBuilder {

    private final ObjectMapper objectMapper;
    private final LlmProviderProperties properties;

    public LlmStructuredPromptBuilder(ObjectMapper objectMapper, LlmProviderProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public String buildSystemInstruction() {
        int minPerFeature = properties.effectiveMinScenariosPerFeature();
        return "You are a principal QA test automation architect specializing in resilient Selenium WebDriver suites. "
                + "Your mandate is EXHAUSTIVE functional test coverage. "
                + "For EVERY distinct functional block / feature discovered on the page (search, filters, comparator, forms, tabs, cart, navigation), "
                + "generate AT LEAST " + minPerFeature + " rich, detailed scenarios covering: "
                + "1) POSITIVE (all valid journeys and option combinations), "
                + "2) NEGATIVE (empty required fields, invalid formats, max length overflow, special characters, double-submit), "
                + "3) BOUNDARY (min/max values, empty lists, pagination, disabled states, back navigation). "
                + "CRITICAL RELIABILITY RULES: "
                + "- NEVER use descriptive sentences in ASSERT_URL expectedOutput (NEVER write 'URL matches search page'; ONLY use concrete URL path segments like '/recherche' or '/dashboard'). "
                + "- NEVER rely on uppercase CSS visual casing in XPath text() selectors; prefer #id, [data-testid], [name] CSS selectors or case-insensitive normalize-space(.) XPath. "
                + "- ALWAYS include prerequisite steps (selecting items, opening tabs/dropdowns, filling required inputs) BEFORE clicking conditional buttons. "
                + "- Each scenario must have detailed atomic steps (NAVIGATE, prerequisites, actions, explicit assertions). "
                + "Return ONLY valid JSON matching the requested schema, with no markdown fences.";
    }

    public String buildUserPrompt(String targetUrl, List<CrawledPageContent> crawledPages) {
        try {
            return "Target Web Application URL: " + targetUrl
                    + "\nExhaustive crawled map (pages, tabs, buttons, forms, fields, links) JSON:\n"
                    + objectMapper.writeValueAsString(crawledPages);
        } catch (Exception ex) {
            return "Target Web Application URL: " + targetUrl;
        }
    }

    public String buildTestDataSystemInstruction() {
        return "You are a senior QA Test Data specialist. Generate varied, realistic test datasets "
                + "matching the exact stepOrder and locatorValue of the provided Selenium scenario. "
                + "Include requested categories (VALID, BOUNDARY, INVALID). "
                + "Return ONLY valid JSON matching the schema with root key `datasets`, no markdown fences.";
    }

    public String buildTestDataUserPrompt(TestScenario scenario, List<TestDataCategory> categories, int count) {
        try {
            return "Generate " + count + " distinct test datasets covering categories " + categories
                    + " for this Selenium scenario:\n" + objectMapper.writeValueAsString(scenario);
        } catch (Exception ex) {
            return "Generate " + count + " test datasets for scenario: " + scenario.title();
        }
    }

    public Map<String, Object> buildGeminiResponseSchema() {
        Map<String, Object> stepProperties = Map.of(
                "stepOrder", Map.of("type", "INTEGER"),
                "actionType", Map.of("type", "STRING", "enum",
                        List.of("NAVIGATE", "CLICK", "TYPE", "SELECT", "CLEAR", "WAIT",
                                "ASSERT_TEXT", "ASSERT_URL", "ASSERT_VISIBLE",
                                "CLEAR_SESSION_AND_NAVIGATE", "ASSERT_NO_SECRETS_IN_STORAGE",
                                "ASSERT_NO_SENSITIVE_IN_DOM", "ASSERT_NO_STACKTRACE",
                                "ASSERT_PROTECTED_REDIRECT", "ASSERT_SECURITY_HEADERS")),
                "locatorStrategy", Map.of("type", "STRING", "enum",
                        List.of("NONE", "ID", "CSS", "XPATH", "NAME", "LINK_TEXT")),
                "locatorValue", Map.of("type", "STRING"),
                "inputData", Map.of("type", "STRING"),
                "expectedOutput", Map.of("type", "STRING"));

        Map<String, Object> scenarioProperties = Map.of(
                "code", Map.of("type", "STRING"),
                "title", Map.of("type", "STRING"),
                "description", Map.of("type", "STRING"),
                "testType", Map.of("type", "STRING", "enum",
                        List.of("POSITIVE", "NEGATIVE", "BOUNDARY", "SECURITY")),
                "preconditions", Map.of("type", "STRING"),
                "expectedResult", Map.of("type", "STRING"),
                "steps", Map.of("type", "ARRAY", "items", Map.of(
                        "type", "OBJECT",
                        "properties", stepProperties,
                        "required", List.of("stepOrder", "actionType", "locatorStrategy", "locatorValue", "inputData", "expectedOutput"))));

        Map<String, Object> featureProperties = Map.of(
                "name", Map.of("type", "STRING"),
                "description", Map.of("type", "STRING"),
                "priority", Map.of("type", "STRING", "enum", List.of("LOW", "MEDIUM", "HIGH", "CRITICAL")),
                "scenarios", Map.of("type", "ARRAY", "items", Map.of(
                        "type", "OBJECT",
                        "properties", scenarioProperties,
                        "required", List.of("code", "title", "testType", "expectedResult", "steps"))));

        Map<String, Object> pageProperties = Map.of(
                "pageUrl", Map.of("type", "STRING"),
                "pageTitle", Map.of("type", "STRING"),
                "pagePath", Map.of("type", "STRING"),
                "features", Map.of("type", "ARRAY", "items", Map.of(
                        "type", "OBJECT",
                        "properties", featureProperties,
                        "required", List.of("name", "priority", "scenarios"))));

        return Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "pages", Map.of(
                                "type", "ARRAY",
                                "items", Map.of(
                                        "type", "OBJECT",
                                        "properties", pageProperties,
                                        "required", List.of("pageUrl", "pageTitle", "pagePath", "features")))),
                "required", List.of("pages"));
    }

    public Map<String, Object> buildGeminiTestDataResponseSchema() {
        Map<String, Object> stepInputProps = Map.of(
                "stepOrder", Map.of("type", "INTEGER"),
                "locatorValue", Map.of("type", "STRING"),
                "inputData", Map.of("type", "STRING"));

        Map<String, Object> datasetProps = Map.of(
                "datasetName", Map.of("type", "STRING"),
                "category", Map.of("type", "STRING", "enum", List.of("VALID", "BOUNDARY", "INVALID")),
                "description", Map.of("type", "STRING"),
                "expectedOutcome", Map.of("type", "STRING"),
                "stepInputs", Map.of("type", "ARRAY", "items", Map.of(
                        "type", "OBJECT",
                        "properties", stepInputProps,
                        "required", List.of("stepOrder", "locatorValue", "inputData"))));

        return Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "datasets", Map.of(
                                "type", "ARRAY",
                                "items", Map.of(
                                        "type", "OBJECT",
                                        "properties", datasetProps,
                                        "required", List.of("datasetName", "category", "expectedOutcome", "stepInputs")))),
                "required", List.of("datasets"));
    }

    public List<DiscoveredPage> parseStructuredPages(String rawJson) {
        try {
            String cleaned = stripMarkdownFences(rawJson);
            JsonNode root = objectMapper.readTree(cleaned);
            JsonNode pagesNode = root.has("pages") ? root.get("pages") : root;
            List<RawPage> rawPages = objectMapper.convertValue(pagesNode, new TypeReference<>() {});
            List<DiscoveredPage> pages = new ArrayList<>();

            for (RawPage rp : rawPages) {
                List<PageFeature> features = new ArrayList<>();
                if (rp.features() != null) {
                    for (RawFeature rf : rp.features()) {
                        List<TestScenario> scenarios = new ArrayList<>();
                        if (rf.scenarios() != null) {
                            for (RawScenario rs : rf.scenarios()) {
                                List<TestStep> steps = new ArrayList<>();
                                if (rs.steps() != null) {
                                    for (RawStep st : rs.steps()) {
                                        steps.add(new TestStep(null, st.stepOrder(), st.actionType(),
                                                st.locatorStrategy(), st.locatorValue(),
                                                st.inputData(), st.expectedOutput()));
                                    }
                                }
                                scenarios.add(new TestScenario(null, rs.code(), rs.title(), rs.description(),
                                        rs.testType(), rs.preconditions(), rs.expectedResult(),
                                        ScenarioKind.FUNCTIONAL, null, steps));
                            }
                        }
                        features.add(new PageFeature(null, rf.name(), rf.description(), rf.priority(), scenarios));
                    }
                }
                pages.add(new DiscoveredPage(null, rp.pageUrl(), rp.pageTitle(), rp.pagePath(), features));
            }
            return pages;
        } catch (Exception ex) {
            throw new LlmIntegrationException("Réponse JSON du LLM invalide : " + ex.getMessage(), ex);
        }
    }

    public List<GeneratedTestDataset> parseGeneratedDatasets(String rawJson) {
        try {
            String cleaned = stripMarkdownFences(rawJson);
            JsonNode root = objectMapper.readTree(cleaned);
            JsonNode datasetsNode = root.has("datasets") ? root.get("datasets") : root;
            List<RawDataset> rawDatasets = objectMapper.convertValue(datasetsNode, new TypeReference<>() {});
            List<GeneratedTestDataset> datasets = new ArrayList<>();

            for (RawDataset rd : rawDatasets) {
                TestDataCategory category = parseCategory(rd.category());
                List<StepInputValue> inputs = rd.stepInputs() == null
                        ? List.of()
                        : rd.stepInputs().stream()
                                .map(si -> new StepInputValue(
                                        si.stepOrder(),
                                        si.locatorValue() != null ? si.locatorValue() : "",
                                        si.inputData() != null ? si.inputData() : ""))
                                .toList();
                datasets.add(new GeneratedTestDataset(
                        rd.datasetName() != null ? rd.datasetName() : "Dataset " + category.name(),
                        category,
                        rd.description() != null ? rd.description() : "",
                        rd.expectedOutcome() != null ? rd.expectedOutcome() : "",
                        inputs));
            }
            return datasets;
        } catch (Exception ex) {
            throw new LlmIntegrationException("Réponse JSON Test Data du LLM invalide : " + ex.getMessage(), ex);
        }
    }

    private TestDataCategory parseCategory(String value) {
        if (value == null) return TestDataCategory.VALID;
        return switch (value.trim().toUpperCase()) {
            case "BOUNDARY" -> TestDataCategory.BOUNDARY;
            case "INVALID" -> TestDataCategory.INVALID;
            default -> TestDataCategory.VALID;
        };
    }

    private String stripMarkdownFences(String rawJson) {
        String cleaned = rawJson.trim();
        if (cleaned.startsWith("```")) {
            int firstNl = cleaned.indexOf('\n');
            int lastFence = cleaned.lastIndexOf("```");
            if (firstNl > 0 && lastFence > firstNl) {
                cleaned = cleaned.substring(firstNl + 1, lastFence).trim();
            }
        }
        return cleaned;
    }

    private record RawPage(String pageUrl, String pageTitle, String pagePath, List<RawFeature> features) {}
    private record RawFeature(String name, String description, String priority, List<RawScenario> scenarios) {}
    private record RawScenario(String code, String title, String description, String testType,
                               String preconditions, String expectedResult, List<RawStep> steps) {}
    private record RawStep(int stepOrder, String actionType, String locatorStrategy,
                           String locatorValue, String inputData, String expectedOutput) {}
    private record RawDataset(String datasetName, String category, String description,
                              String expectedOutcome, List<RawStepInput> stepInputs) {}
    private record RawStepInput(int stepOrder, String locatorValue, String inputData) {}
}
