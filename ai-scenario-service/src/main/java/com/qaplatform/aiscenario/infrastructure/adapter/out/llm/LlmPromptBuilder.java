package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import com.qaplatform.aiscenario.domain.model.PageFeature;
import com.qaplatform.aiscenario.domain.model.ScenarioKind;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.model.TestStep;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LlmPromptBuilder {

    private static final int MAX_PAGES_IN_PROMPT = 6;
    private static final int MAX_STRING_FIELD_CHARS = 1200;
    private static final int MAX_LIST_ITEMS = 15;
    private static final int MAX_TOTAL_PROMPT_CHARS = 14000;

    private final ObjectMapper objectMapper;

    public LlmPromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // ------------------------------------------------------------------
    // Construction des prompts
    // ------------------------------------------------------------------

    public String buildSystemPrompt() {
        return """
                You are a senior QA automation architect. Return ONLY valid JSON (no markdown, no commentary).
                Keep steps concise, deterministic, and directly tied to observed page elements.
                Schema: {"pages":[{"pageUrl":"...","pageTitle":"...","pagePath":"...",
                "features":[{"name":"...","description":"...","priority":"HIGH",
                "scenarios":[{"code":"TC-001","title":"...","description":"...",
                "testType":"POSITIVE","preconditions":"...","expectedResult":"...",
                "steps":[{"stepOrder":1,"actionType":"NAVIGATE|CLICK|TYPE|ASSERT_TEXT|ASSERT_URL|ASSERT_VISIBLE",
                "locatorStrategy":"NONE|ID|CSS|XPATH|NAME","locatorValue":"...","inputData":"...","expectedOutput":"..."}]}]}]}]}
                """;
    }

    public String buildUserPrompt(String targetUrl, List<CrawledPageContent> pages) {
        try {
            List<Map<String, Object>> compactPages = buildCompactPages(pages);
            String jsonSummary = serializeWithinLimit(compactPages);
            return "Target URL: " + targetUrl
                    + "\nPages count: " + (pages == null ? 0 : pages.size())
                    + "\nCompact crawled context: " + jsonSummary
                    + "\nGenerate focused functional Selenium test scenarios organized by page and feature.";
        } catch (Exception e) {
            return "Generate QA Selenium test scenarios for " + targetUrl;
        }
    }

    /**
     * Sérialise la liste de pages en JSON en retirant des pages en fin de liste
     * jusqu'à respecter la limite, afin de toujours produire un JSON valide.
     */
    private String serializeWithinLimit(List<Map<String, Object>> compactPages) throws Exception {
        List<Map<String, Object>> current = new ArrayList<>(compactPages);
        String json = objectMapper.writeValueAsString(current);
        while (json.length() > MAX_TOTAL_PROMPT_CHARS && current.size() > 1) {
            current.remove(current.size() - 1);
            json = objectMapper.writeValueAsString(current);
        }
        if (json.length() > MAX_TOTAL_PROMPT_CHARS) {
            // Une seule page reste mais elle est encore trop grosse : coupe brute en dernier recours.
            json = json.substring(0, MAX_TOTAL_PROMPT_CHARS) + "...(truncated)";
        }
        return json;
    }

    private List<Map<String, Object>> buildCompactPages(List<CrawledPageContent> pages) {
        if (pages == null || pages.isEmpty()) {
            return List.of();
        }
        int limit = Math.min(pages.size(), MAX_PAGES_IN_PROMPT);
        List<Map<String, Object>> result = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            Map<String, Object> rawMap = objectMapper.convertValue(
                    pages.get(i), new TypeReference<LinkedHashMap<String, Object>>() {});
            result.add(sanitizeNode(rawMap));
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Nettoyage / compactage des données crawlées
    // ------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private Object sanitizeValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String text) {
            String normalized = text.replaceAll("\\s+", " ").trim();
            if (normalized.length() <= MAX_STRING_FIELD_CHARS) {
                return normalized;
            }
            return normalized.substring(0, MAX_STRING_FIELD_CHARS) + "...";
        }
        if (value instanceof Map<?, ?> map) {
            return sanitizeNode((Map<String, Object>) map);
        }
        if (value instanceof List<?> list) {
            int maxItems = Math.min(list.size(), MAX_LIST_ITEMS);
            List<Object> trimmed = new ArrayList<>(maxItems);
            for (int i = 0; i < maxItems; i++) {
                trimmed.add(sanitizeValue(list.get(i)));
            }
            return trimmed;
        }
        return value;
    }

    private Map<String, Object> sanitizeNode(Map<String, Object> source) {
        Map<String, Object> cleaned = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            cleaned.put(entry.getKey(), sanitizeValue(entry.getValue()));
        }
        return cleaned;
    }

    // ------------------------------------------------------------------
    // Parsing de la réponse du LLM
    // ------------------------------------------------------------------

    public List<DiscoveredPage> parsePagesJson(String rawText) {
        return parsePagesJson(rawText, ScenarioKind.FUNCTIONAL, null);
    }

    public List<DiscoveredPage> parsePagesJson(
            String rawText, ScenarioKind scenarioKind, SecurityRequirementLevel securityLevel) {
        try {
            String cleaned = extractJsonPayload(rawText);
            JsonNode root = objectMapper.readTree(cleaned);
            JsonNode pagesNode = root.has("pages") ? root.get("pages") : root;
            List<RawPage> rawPages = objectMapper.convertValue(pagesNode, new TypeReference<List<RawPage>>() {});

            List<DiscoveredPage> result = new ArrayList<>();
            if (rawPages == null) {
                return result;
            }
            for (RawPage rp : rawPages) {
                result.add(toDiscoveredPage(rp, scenarioKind, securityLevel));
            }
            return result;
        } catch (Exception ex) {
            throw new IllegalStateException("Impossible de parser la réponse JSON du LLM : " + ex.getMessage(), ex);
        }
    }

    private DiscoveredPage toDiscoveredPage(
            RawPage rp, ScenarioKind scenarioKind, SecurityRequirementLevel securityLevel) {
        List<PageFeature> features = new ArrayList<>();
        if (rp.features() != null) {
            for (RawFeature rf : rp.features()) {
                features.add(toPageFeature(rf, scenarioKind, securityLevel));
            }
        }
        return new DiscoveredPage(null, rp.pageUrl(), rp.pageTitle(), rp.pagePath(), features);
    }

    private PageFeature toPageFeature(
            RawFeature rf, ScenarioKind scenarioKind, SecurityRequirementLevel securityLevel) {
        List<TestScenario> scenarios = new ArrayList<>();
        if (rf.scenarios() != null) {
            for (RawScenario rs : rf.scenarios()) {
                scenarios.add(toTestScenario(rs, scenarioKind, securityLevel));
            }
        }
        return new PageFeature(null, rf.name(), rf.description(), rf.priority(), scenarios);
    }

    private TestScenario toTestScenario(
            RawScenario rs, ScenarioKind scenarioKind, SecurityRequirementLevel securityLevel) {
        List<TestStep> steps = new ArrayList<>();
        if (rs.steps() != null) {
            int index = 1;
            for (RawStep st : rs.steps()) {
                int order = st.stepOrder() != null ? st.stepOrder() : index;
                steps.add(new TestStep(
                        null,
                        order,
                        st.actionType(),
                        st.locatorStrategy(),
                        st.locatorValue(),
                        st.inputData(),
                        st.expectedOutput()));
                index++;
            }
        }
        return new TestScenario(
                null,
                rs.code(),
                rs.title(),
                rs.description(),
                rs.testType(),
                rs.preconditions(),
                rs.expectedResult(),
                scenarioKind,
                securityLevel,
                steps);
    }

    private String extractJsonPayload(String rawText) {
        String cleaned = rawText == null ? "" : rawText.trim();
        if (cleaned.startsWith("```")) {
            int firstNewline = cleaned.indexOf('\n');
            int lastFence = cleaned.lastIndexOf("```");
            if (firstNewline > 0 && lastFence > firstNewline) {
                cleaned = cleaned.substring(firstNewline + 1, lastFence).trim();
            }
        }
        int firstBrace = cleaned.indexOf('{');
        int firstBracket = cleaned.indexOf('[');
        int start = -1;
        if (firstBrace >= 0 && firstBracket >= 0) {
            start = Math.min(firstBrace, firstBracket);
        } else if (firstBrace >= 0) {
            start = firstBrace;
        } else if (firstBracket >= 0) {
            start = firstBracket;
        }
        if (start > 0) {
            cleaned = cleaned.substring(start).trim();
        }
        return cleaned;
    }

    // ------------------------------------------------------------------
    // DTO internes pour le parsing (tolérants aux champs inconnus du LLM)
    // ------------------------------------------------------------------

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record RawPage(String pageUrl, String pageTitle, String pagePath, List<RawFeature> features) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record RawFeature(String name, String description, String priority, List<RawScenario> scenarios) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record RawScenario(String code, String title, String description, String testType,
                               String preconditions, String expectedResult, List<RawStep> steps) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record RawStep(Integer stepOrder, String actionType, String locatorStrategy,
                           String locatorValue, String inputData, String expectedOutput) {}
}