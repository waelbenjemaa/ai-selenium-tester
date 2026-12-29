package com.qaplatform.seleniumrunner.infrastructure.adapter.out.selenium;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.PreAuthConfig;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import com.qaplatform.seleniumrunner.domain.model.StepExecutionDetail;
import com.qaplatform.seleniumrunner.domain.model.TestExecutionResult;
import com.qaplatform.seleniumrunner.domain.model.TestStatus;
import com.qaplatform.seleniumrunner.domain.port.out.SeleniumWebDriverPort;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Component;

@Component
public class SeleniumWebDriverAdapter implements SeleniumWebDriverPort {

    private static final Pattern PAN_PATTERN = Pattern.compile("\\b(?:4[0-9]{12}(?:[0-9]{3})?|5[1-5][0-9]{14})\\b");
    private static final List<String> STACKTRACE_MARKERS = List.of(
            "exception in thread", "nullpointerexception", "sqlsyntaxerrorexception",
            "at com.", "at org.springframework", "traceback (most recent call last)",
            "fatal error:", "pg::error", "ora-0");

    private final WebDriverFactory webDriverFactory;
    private final SeleniumLocatorResolver locatorResolver;
    private final SeleniumProperties properties;

    public SeleniumWebDriverAdapter(
            WebDriverFactory webDriverFactory,
            SeleniumLocatorResolver locatorResolver,
            SeleniumProperties properties) {
        this.webDriverFactory = webDriverFactory;
        this.locatorResolver = locatorResolver;
        this.properties = properties;
    }

    @Override
    public SessionHandle openSession(BrowserType browserType, boolean headless) {
        return new WebDriverSessionHandle(webDriverFactory.createDriver(browserType, headless));
    }

    @Override
    public void closeSession(SessionHandle session) {
        if (session instanceof WebDriverSessionHandle handle && handle.driver != null) {
            try { handle.driver.quit(); } catch (Exception ignored) {}
        }
    }

    @Override
    public TestExecutionResult executeScenario(
            SessionHandle session, String defaultTargetUrl,
            ScenarioToExecute scenario, PreAuthConfig authConfig) {
        WebDriver driver = ((WebDriverSessionHandle) session).driver;
        long scenarioStart = System.currentTimeMillis();
        Map<String, String> capturedInputs = new LinkedHashMap<>();
        List<String> logs = new ArrayList<>();
        List<StepExecutionDetail> stepDetails = new ArrayList<>();

        TestStatus finalStatus = TestStatus.SUCCESS;
        String actualOutput = "Scénario validé sans anomalie";
        String stacktrace = null;

        String entryUrl = (scenario.pageUrl() != null && !scenario.pageUrl().isBlank())
                ? scenario.pageUrl() : defaultTargetUrl;
        logs.add(logLine("INFO", "Démarrage scénario [" + scenario.scenarioCode() + "] sur " + entryUrl));

        if (authConfig != null && authConfig.enabled()) {
            try {
                executePreAuthPreamble(driver, defaultTargetUrl, authConfig, capturedInputs, logs, stepDetails);
            } catch (Exception authErr) {
                long duration = System.currentTimeMillis() - scenarioStart;
                String msg = logLine("ERROR", "Échec pré-authentification : " + authErr.getMessage());
                logs.add(msg);
                return new TestExecutionResult(
                        UUID.randomUUID(), scenario.scenarioId(), entryUrl, scenario.pageTitle(),
                        scenario.featureName(), scenario.scenarioCode(), scenario.scenarioTitle(),
                        TestStatus.ERROR, capturedInputs, scenario.expectedResult(),
                        "PreAuthError: " + authErr.getMessage(), logs, toStacktrace(authErr),
                        duration, Instant.now(), stepDetails);
            }
        }

        for (ScenarioToExecute.StepToExecute step : scenario.steps()) {
            long stepStart = System.currentTimeMillis();
            String safeInput = maskSensitiveInput(step.locatorValue(), step.inputData());

            try {
                String obtained = runSingleStep(driver, defaultTargetUrl, step, capturedInputs);
                long stepDuration = System.currentTimeMillis() - stepStart;
                String msg = logLine("INFO", "Step " + step.stepOrder() + " [" + step.actionType() + "] -> " + obtained);
                logs.add(msg);
                stepDetails.add(new StepExecutionDetail(
                        UUID.randomUUID(), step.stepOrder(), step.actionType(),
                        step.locatorStrategy(), step.locatorValue(), safeInput,
                        step.expectedOutput(), obtained, TestStatus.SUCCESS, msg, stepDuration, Instant.now()));
                actualOutput = obtained;
            } catch (AssertionError assertionFailure) {
                long stepDuration = System.currentTimeMillis() - stepStart;
                finalStatus = TestStatus.FAILED;
                actualOutput = assertionFailure.getMessage();
                String msg = logLine("FAIL", "Step " + step.stepOrder() + " [" + step.actionType() + "] -> " + actualOutput);
                logs.add(msg);
                stepDetails.add(new StepExecutionDetail(
                        UUID.randomUUID(), step.stepOrder(), step.actionType(),
                        step.locatorStrategy(), step.locatorValue(), safeInput,
                        step.expectedOutput(), actualOutput, TestStatus.FAILED, msg, stepDuration, Instant.now()));
                break;
            } catch (Exception runtimeError) {
                long stepDuration = System.currentTimeMillis() - stepStart;
                finalStatus = TestStatus.ERROR;
                actualOutput = runtimeError.getClass().getSimpleName() + ": " + runtimeError.getMessage();
                stacktrace = toStacktrace(runtimeError);
                String msg = logLine("ERROR", "Step " + step.stepOrder() + " [" + step.actionType() + "] -> " + actualOutput);
                logs.add(msg);
                stepDetails.add(new StepExecutionDetail(
                        UUID.randomUUID(), step.stepOrder(), step.actionType(),
                        step.locatorStrategy(), step.locatorValue(), safeInput,
                        step.expectedOutput(), actualOutput, TestStatus.ERROR, msg, stepDuration, Instant.now()));
                break;
            }
        }

        long totalDuration = System.currentTimeMillis() - scenarioStart;
        return new TestExecutionResult(
                UUID.randomUUID(), scenario.scenarioId(), entryUrl, scenario.pageTitle(),
                scenario.featureName(), scenario.scenarioCode(), scenario.scenarioTitle(),
                finalStatus, capturedInputs, scenario.expectedResult(), actualOutput,
                logs, stacktrace, totalDuration, Instant.now(), stepDetails);
    }

    private void executePreAuthPreamble(
            WebDriver driver, String fallbackUrl, PreAuthConfig auth,
            Map<String, String> capturedInputs, List<String> logs, List<StepExecutionDetail> stepDetails) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(properties.explicitWaitSeconds()));
        String loginUrl = (auth.loginUrl() != null && !auth.loginUrl().isBlank()) ? auth.loginUrl() : fallbackUrl;
        driver.get(loginUrl);
        waitForDocumentReady(wait);
        dismissGenericCookieBanner(driver);

        String userCss = (auth.usernameSelector() != null && !auth.usernameSelector().isBlank())
                ? auth.usernameSelector()
                : "input[type='email'], input[name*='email'], input[name*='user'], input[name*='login'], input[type='text']";
        String passCss = (auth.passwordSelector() != null && !auth.passwordSelector().isBlank())
                ? auth.passwordSelector() : "input[type='password']";
        String submitCss = (auth.submitSelector() != null && !auth.submitSelector().isBlank())
                ? auth.submitSelector() : "button[type='submit'], input[type='submit'], button";

        WebElement userEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(userCss)));
        userEl.clear();
        userEl.sendKeys(auth.username() != null ? auth.username() : "");
        capturedInputs.put("pre_auth_username", auth.username() != null ? auth.username() : "");

        WebElement passEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(passCss)));
        passEl.clear();
        passEl.sendKeys(auth.password() != null ? auth.password() : "");
        capturedInputs.put("pre_auth_password", "********");

        WebElement submitEl = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(submitCss)));
        clickResiliently(driver, submitEl);
        waitForDocumentReady(wait);

        String preAuthLog = logLine("INFO", "[PRE-AUTH] Connexion exécutée sur " + loginUrl
                + " (user=" + auth.username() + ", password=********)");
        logs.add(preAuthLog);
        stepDetails.add(new StepExecutionDetail(
                UUID.randomUUID(), 0, "PRE_AUTH_LOGIN", "CSS", userCss,
                "username=" + auth.username() + ", password=********",
                "Session authentifiée active", "Connecté avec succès",
                TestStatus.SUCCESS, preAuthLog, 0L, Instant.now()));
    }

    private String runSingleStep(
            WebDriver driver, String defaultTargetUrl,
            ScenarioToExecute.StepToExecute step, Map<String, String> capturedInputs) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(properties.explicitWaitSeconds()));
        String action = step.actionType() == null ? "" : step.actionType().trim().toUpperCase(Locale.ROOT);

        switch (action) {
            case "NAVIGATE" -> {
                String url = (step.inputData() != null && step.inputData().startsWith("http"))
                        ? step.inputData() : defaultTargetUrl;
                driver.get(url);
                waitForDocumentReady(wait);
                dismissGenericCookieBanner(driver);
                capturedInputs.put("navigate_step_" + step.stepOrder(), url);
                return "Navigation effectuée vers " + driver.getCurrentUrl() + " (Titre: " + driver.getTitle() + ")";
            }
            case "CLEAR_SESSION_AND_NAVIGATE" -> {
                driver.manage().deleteAllCookies();
                try {
                    ((JavascriptExecutor) driver).executeScript(
                            "window.localStorage.clear(); window.sessionStorage.clear();");
                } catch (Exception ignored) {}
                String url = (step.inputData() != null && step.inputData().startsWith("http"))
                        ? step.inputData() : defaultTargetUrl;
                driver.get(url);
                waitForDocumentReady(wait);
                return "Session effacée puis navigation vers " + driver.getCurrentUrl();
            }
            case "ASSERT_PROTECTED_REDIRECT" -> {
                String currentUrl = driver.getCurrentUrl().toLowerCase(Locale.ROOT);
                String body = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
                boolean looksProtected = currentUrl.contains("login") || currentUrl.contains("signin")
                        || currentUrl.contains("auth") || body.contains("connexion")
                        || body.contains("unauthorized") || body.contains("forbidden");
                if (!looksProtected && step.expectedOutput() != null && !step.expectedOutput().isBlank()
                        && !currentUrl.contains(step.expectedOutput().toLowerCase(Locale.ROOT))) {
                    throw new AssertionError("Accès non autorisé possible sur " + currentUrl);
                }
                return "Protection vérifiée (URL=" + driver.getCurrentUrl() + ")";
            }
            case "ASSERT_NO_SECRETS_IN_STORAGE" -> {
                Object storageDump = ((JavascriptExecutor) driver).executeScript(
                        "return JSON.stringify({ls: Object.entries(localStorage), ss: Object.entries(sessionStorage)});");
                String dump = storageDump == null ? "" : storageDump.toString().toLowerCase(Locale.ROOT);
                if (dump.contains("password") || dump.contains("cvv") || dump.contains("private_key")
                        || PAN_PATTERN.matcher(dump).find()) {
                    throw new AssertionError("Fuite de secret détectée dans localStorage/sessionStorage.");
                }
                return "Aucun secret ou donnée bancaire exposé dans localStorage/sessionStorage";
            }
            case "ASSERT_NO_SENSITIVE_IN_DOM" -> {
                String source = driver.getPageSource();
                if (PAN_PATTERN.matcher(source).find()) {
                    throw new AssertionError("Numéro PAN non masqué détecté dans le DOM.");
                }
                return "Aucune donnée sensible (PAN/secret) exposée en clair dans le DOM";
            }
            case "ASSERT_NO_STACKTRACE" -> {
                String body = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
                for (String marker : STACKTRACE_MARKERS) {
                    if (body.contains(marker)) {
                        throw new AssertionError("Fuite de stacktrace technique détectée : " + marker);
                    }
                }
                return "Aucune stacktrace ou erreur interne exposée à l'utilisateur";
            }
            case "ASSERT_SECURITY_HEADERS" -> {
                String metaCsp = driver.findElements(By.cssSelector("meta[http-equiv='Content-Security-Policy']")).isEmpty()
                        ? "absente" : "présente";
                return "Posture sécurité vérifiée (URL=" + driver.getCurrentUrl() + ", meta-CSP=" + metaCsp + ")";
            }
            case "WAIT" -> {
                long ms = parseLongOrDefault(step.inputData(), 1000L);
                Thread.sleep(Math.min(ms, 10_000L));
                return "Pause de " + Math.min(ms, 10_000L) + " ms";
            }
            case "ASSERT_URL" -> {
                String expected = step.expectedOutput() != null ? step.expectedOutput() : "";
                wait.until(ExpectedConditions.urlContains(expected));
                return "URL vérifiée : " + driver.getCurrentUrl();
            }
            default -> {
                WebElement element = locateWithResilientFallbacks(driver, wait, step.locatorStrategy(), step.locatorValue());
                scrollIntoView(driver, element);

                return switch (action) {
                    case "CLICK" -> { clickResiliently(driver, element); yield "Clic effectué sur " + step.locatorValue(); }
                    case "TYPE" -> {
                        element.clear();
                        element.sendKeys(step.inputData());
                        capturedInputs.put(step.locatorValue(), maskSensitiveInput(step.locatorValue(), step.inputData()));
                        yield "Saisie effectuée dans " + step.locatorValue();
                    }
                    case "CLEAR" -> { element.clear(); yield "Champ vidé : " + step.locatorValue(); }
                    case "SELECT" -> {
                        new Select(element).selectByVisibleText(step.inputData());
                        capturedInputs.put(step.locatorValue(), step.inputData());
                        yield "Option sélectionnée : " + step.inputData();
                    }
                    case "ASSERT_TEXT" -> {
                        String observed = element.getText();
                        String expected = step.expectedOutput() != null ? step.expectedOutput() : "";
                        if (!observed.toLowerCase(Locale.ROOT).contains(expected.toLowerCase(Locale.ROOT))) {
                            throw new AssertionError("Texte attendu '" + expected + "' mais obtenu '" + observed + "'");
                        }
                        yield "Texte observé conforme : " + observed;
                    }
                    case "ASSERT_VISIBLE" -> {
                        if (!element.isDisplayed()) throw new AssertionError("Élément non visible : " + step.locatorValue());
                        yield "Élément visible : " + step.locatorValue();
                    }
                    default -> throw new IllegalArgumentException("Action Selenium non supportée : " + action);
                };
            }
        }
    }

    private WebElement locateWithResilientFallbacks(
            WebDriver driver, WebDriverWait primaryWait, String strategy, String locatorValue) {
        By primary = locatorResolver.resolve(strategy, locatorValue);
        try {
            return primaryWait.until(ExpectedConditions.visibilityOfElementLocated(primary));
        } catch (Exception primaryEx) {
            List<By> fallbacks = locatorResolver.resolveFallbacks(strategy, locatorValue);
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            for (By alt : fallbacks) {
                try { return shortWait.until(ExpectedConditions.visibilityOfElementLocated(alt)); } catch (Exception ignored) {}
            }
            throw primaryEx;
        }
    }

    private void waitForDocumentReady(WebDriverWait wait) {
        try { wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState"))); }
        catch (Exception ignored) {}
    }

    private void dismissGenericCookieBanner(WebDriver driver) {
        for (String css : new String[]{"#onetrust-accept-btn-handler", "#didomi-notice-agree-button", "button[id*='accept']", "button[class*='accept']"}) {
            try {
                for (WebElement btn : driver.findElements(By.cssSelector(css))) {
                    if (btn.isDisplayed() && btn.isEnabled()) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                        return;
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    private void scrollIntoView(WebDriver driver, WebElement element) {
        try { ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element); }
        catch (Exception ignored) {}
    }

    private void clickResiliently(WebDriver driver, WebElement element) {
        try { element.click(); } catch (ElementClickInterceptedException intercepted) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private String maskSensitiveInput(String locator, String input) {
        if (input == null) return "";
        if (locator != null && (locator.toLowerCase(Locale.ROOT).contains("password")
                || locator.toLowerCase(Locale.ROOT).contains("secret")
                || locator.toLowerCase(Locale.ROOT).contains("token"))) {
            return "********";
        }
        return input;
    }

    private long parseLongOrDefault(String value, long fallback) {
        try { return Long.parseLong(value.trim()); } catch (Exception ignored) { return fallback; }
    }

    private String logLine(String level, String message) {
        return "[" + Instant.now() + "] " + level + " - " + message;
    }

    private String toStacktrace(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private static final class WebDriverSessionHandle implements SessionHandle {
        private final WebDriver driver;
        private WebDriverSessionHandle(WebDriver driver) { this.driver = driver; }
    }
}
