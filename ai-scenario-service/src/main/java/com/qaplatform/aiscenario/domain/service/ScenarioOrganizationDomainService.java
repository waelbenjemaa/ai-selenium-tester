package com.qaplatform.aiscenario.domain.service;

import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import com.qaplatform.aiscenario.domain.model.PageFeature;
import com.qaplatform.aiscenario.domain.model.ScenarioKind;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.model.TestStep;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScenarioOrganizationDomainService {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZÀÂÄÉÈÊËÎÏÔÖÙÛÜÇ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyzàâäéèêëîïôöùûüç";

    private static final Pattern FRAGILE_CONTAINS_TEXT = Pattern.compile(
            "contains\\(\\s*text\\(\\)\\s*,\\s*(['\"])(.*?)\\1\\s*\\)");
    private static final Pattern FRAGILE_EQ_TEXT = Pattern.compile(
            "(?:normalize-space\\(\\s*)?text\\(\\)\\s*(?:\\)\\s*)?=\\s*(['\"])(.*?)\\1");
    private static final Pattern URL_PATH_EXTRACTOR = Pattern.compile("(/[a-zA-Z0-9_\\-./?=&]+)");

    public List<DiscoveredPage> normalizeAndOrganize(
            List<DiscoveredPage> rawPages,
            ScenarioKind defaultKind,
            SecurityRequirementLevel defaultSecLevel) {
        List<DiscoveredPage> result = new ArrayList<>();
        AtomicInteger counter = new AtomicInteger(1);
        String prefix = defaultKind == ScenarioKind.SECURITY ? "SEC-" : "TC-";

        for (DiscoveredPage page : rawPages) {
            List<PageFeature> features = new ArrayList<>();
            for (PageFeature feature : page.features()) {
                List<TestScenario> scenarios = new ArrayList<>();
                for (TestScenario sc : feature.scenarios()) {
                    String code = (sc.code() == null || sc.code().isBlank())
                            ? String.format("%s%03d", prefix, counter.getAndIncrement())
                            : sc.code().trim();
                    ScenarioKind kind = sc.scenarioKind() != null ? sc.scenarioKind() : defaultKind;
                    SecurityRequirementLevel secLvl = kind == ScenarioKind.SECURITY
                            ? (sc.securityLevel() != null ? sc.securityLevel() : defaultSecLevel)
                            : null;
                    scenarios.add(new TestScenario(
                            UUID.randomUUID(),
                            code,
                            sc.title(),
                            sc.description() != null ? sc.description() : "",
                            kind == ScenarioKind.SECURITY ? "SECURITY" : normalizeTestType(sc.testType()),
                            sc.preconditions() != null ? sc.preconditions() : "",
                            sc.expectedResult(),
                            kind,
                            secLvl,
                            normalizeSteps(sc.steps(), page.pagePath())));
                }
                features.add(new PageFeature(
                        UUID.randomUUID(),
                        feature.name(),
                        feature.description() != null ? feature.description() : "",
                        normalizePriority(feature.priority()),
                        scenarios));
            }
            result.add(new DiscoveredPage(
                    UUID.randomUUID(),
                    page.pageUrl(),
                    page.pageTitle(),
                    page.pagePath() != null && !page.pagePath().isBlank() ? page.pagePath() : "/",
                    features));
        }
        return result;
    }

    private List<TestStep> normalizeSteps(List<TestStep> rawSteps, String pagePath) {
        List<TestStep> steps = new ArrayList<>();
        int order = 1;
        for (TestStep st : rawSteps) {
            String action = normalizeAction(st.actionType());
            String strategy = normalizeStrategy(st.locatorStrategy());
            String locator = normalizeLocatorValue(strategy, st.locatorValue());
            String expectedOutput = sanitizeExpectedOutput(action, st.expectedOutput(), pagePath);
            steps.add(new TestStep(
                    UUID.randomUUID(),
                    order++,
                    action,
                    strategy,
                    locator,
                    st.inputData() != null ? st.inputData() : "",
                    expectedOutput));
        }
        return steps;
    }

    public String sanitizeExpectedOutput(String action, String rawExpected, String fallbackPath) {
        String val = rawExpected == null ? "" : rawExpected.trim();
        if (!"ASSERT_URL".equals(action)) {
            return val;
        }
        if (val.contains(" ") || val.isBlank()) {
            Matcher m = URL_PATH_EXTRACTOR.matcher(val);
            if (m.find()) {
                return m.group(1);
            }
            return (fallbackPath != null && !fallbackPath.isBlank()) ? fallbackPath : "/";
        }
        return val;
    }

    public String normalizeLocatorValue(String strategy, String rawLocator) {
        if (rawLocator == null || rawLocator.isBlank()) {
            return "";
        }
        String trimmed = rawLocator.trim();
        if (!"XPATH".equals(strategy)) {
            return trimmed;
        }
        Matcher containsMatcher = FRAGILE_CONTAINS_TEXT.matcher(trimmed);
        if (containsMatcher.find()) {
            String needle = containsMatcher.group(2).toLowerCase(Locale.ROOT);
            String replacement = "contains(translate(normalize-space(.), '" + UPPER + "', '" + LOWER + "'), '"
                    + needle.replace("'", "") + "')";
            trimmed = containsMatcher.replaceAll(Matcher.quoteReplacement(replacement));
        }
        Matcher eqMatcher = FRAGILE_EQ_TEXT.matcher(trimmed);
        if (eqMatcher.find()) {
            String needle = eqMatcher.group(2).toLowerCase(Locale.ROOT);
            String replacement = "contains(translate(normalize-space(.), '" + UPPER + "', '" + LOWER + "'), '"
                    + needle.replace("'", "") + "')";
            trimmed = eqMatcher.replaceAll(Matcher.quoteReplacement(replacement));
        }
        return trimmed;
    }

    private String normalizeTestType(String val) {
        if (val == null) return "POSITIVE";
        return switch (val.toUpperCase(Locale.ROOT)) {
            case "NEGATIVE", "BOUNDARY", "SECURITY" -> val.toUpperCase(Locale.ROOT);
            default -> "POSITIVE";
        };
    }

    private String normalizePriority(String val) {
        if (val == null) return "MEDIUM";
        return switch (val.toUpperCase(Locale.ROOT)) {
            case "LOW", "HIGH", "CRITICAL" -> val.toUpperCase(Locale.ROOT);
            default -> "MEDIUM";
        };
    }

    private String normalizeAction(String val) {
        if (val == null) return "WAIT";
        return switch (val.toUpperCase(Locale.ROOT)) {
            case "NAVIGATE", "CLICK", "TYPE", "SELECT", "CLEAR", "WAIT",
                    "ASSERT_TEXT", "ASSERT_URL", "ASSERT_VISIBLE",
                    "CLEAR_SESSION_AND_NAVIGATE", "ASSERT_NO_SECRETS_IN_STORAGE",
                    "ASSERT_NO_SENSITIVE_IN_DOM", "ASSERT_NO_STACKTRACE",
                    "ASSERT_PROTECTED_REDIRECT", "ASSERT_SECURITY_HEADERS" -> val.toUpperCase(Locale.ROOT);
            default -> "WAIT";
        };
    }

    private String normalizeStrategy(String val) {
        if (val == null) return "NONE";
        return switch (val.toUpperCase(Locale.ROOT)) {
            case "ID", "CSS", "XPATH", "NAME", "LINK_TEXT" -> val.toUpperCase(Locale.ROOT);
            default -> "NONE";
        };
    }
}
