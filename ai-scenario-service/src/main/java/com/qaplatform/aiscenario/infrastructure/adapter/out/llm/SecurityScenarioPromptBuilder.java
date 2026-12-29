package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SecurityScenarioPromptBuilder {

    private final ObjectMapper objectMapper;

    public SecurityScenarioPromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String buildSystemInstruction(SecurityRequirementLevel level) {
        String levelDirectives = switch (level) {
            case STANDARD -> "LEVEL 1 (STANDARD - OWASP Top 10 Web Hygiene): "
                    + "Test reflected/stored XSS with harmless probe '<script>alert(1)</script>', basic SQLi probe \"' OR '1'='1\", "
                    + "sensitive data exposure in URL/DOM (ASSERT_NO_SENSITIVE_IN_DOM), and basic security headers (ASSERT_SECURITY_HEADERS).";
            case ADVANCED -> "LEVEL 2 (ADVANCED - E-Commerce / SaaS B2B): "
                    + "Include Level 1 tests PLUS authentication bypass attempts, horizontal IDOR checks (changing ID/URL parameters), "
                    + "strict input/upload validation, CSRF/session expiry checks (CLEAR_SESSION_AND_NAVIGATE + ASSERT_PROTECTED_REDIRECT), "
                    + "and secret leakage in localStorage/sessionStorage (ASSERT_NO_SECRETS_IN_STORAGE).";
            case CRITICAL -> "LEVEL 3 (CRITICAL - Healthcare / Sensitive PII / GDPR): "
                    + "Include Levels 1-2 PLUS PII leakage prevention in DOM/storage/errors, vertical privilege escalation (RBAC), "
                    + "template/command injection probes '{{7*7}}' / ';id', and strict absence of backend stacktraces (ASSERT_NO_STACKTRACE).";
            case BANKING_INSURANCE -> "LEVEL 4 (BANKING & INSURANCE - DORA / PCI-DSS / ISO 27001 / OWASP ASVS L3): "
                    + "Include Levels 1-3 PLUS financial transaction integrity & anti-replay (client-side tampering of amounts/currency/IBAN), "
                    + "brute-force resistance & strict session termination (CLEAR_SESSION_AND_NAVIGATE + ASSERT_PROTECTED_REDIRECT), "
                    + "strict multi-tenant isolation / anti-IDOR on accounts, policies and transfers, "
                    + "mandatory masking of PAN/CVV/passwords/tokens in DOM & browser storage (ASSERT_NO_SECRETS_IN_STORAGE, ASSERT_NO_SENSITIVE_IN_DOM), "
                    + "and Maker/Checker granular RBAC checks.";
        };

        return "You are a Principal Application Security Engineer (AppSec / OWASP ASVS). "
                + "Generate ONLY valid JSON (schema root `pages` -> `features` -> `scenarios` -> `steps`, testType='SECURITY', no markdown fences). "
                + "Use executable Selenium security actions where appropriate: "
                + "NAVIGATE, CLICK, TYPE, SELECT, CLEAR, WAIT, ASSERT_TEXT, ASSERT_URL, ASSERT_VISIBLE, "
                + "CLEAR_SESSION_AND_NAVIGATE, ASSERT_PROTECTED_REDIRECT, ASSERT_NO_SECRETS_IN_STORAGE, "
                + "ASSERT_NO_SENSITIVE_IN_DOM, ASSERT_NO_STACKTRACE, ASSERT_SECURITY_HEADERS. "
                + "NEVER use descriptive sentences in ASSERT_URL (only real URL path segments). "
                + levelDirectives;
    }

    public String buildUserPrompt(
            String targetUrl,
            SecurityRequirementLevel level,
            List<CrawledPageContent> crawledPages) {
        try {
            return "Generate comprehensive SECURITY scenarios calibrated for " + level.name()
                    + " (" + level.label() + ") on targetUrl=" + targetUrl
                    + "\nCrawled UI & forms JSON:\n" + objectMapper.writeValueAsString(crawledPages);
        } catch (Exception ex) {
            return "Generate SECURITY scenarios (" + level.name() + ") for " + targetUrl;
        }
    }
}
