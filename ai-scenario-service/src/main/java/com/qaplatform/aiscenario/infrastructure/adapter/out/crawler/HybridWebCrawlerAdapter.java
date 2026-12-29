package com.qaplatform.aiscenario.infrastructure.adapter.out.crawler;

import com.qaplatform.aiscenario.domain.exception.TargetUrlUnreachableException;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import com.qaplatform.aiscenario.domain.port.out.WebCrawlerPort;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
public class HybridWebCrawlerAdapter implements WebCrawlerPort {

    private static final Logger log = LoggerFactory.getLogger(HybridWebCrawlerAdapter.class);
    private static final String TAB_CSS =
            "[role='tab'], [data-bs-toggle='tab'], [data-toggle='tab'], .nav-tabs a, .nav-tabs button";

    private final CrawlerProperties properties;
    private final WebCrawlerPort jsoupFallback;

    public HybridWebCrawlerAdapter(
            CrawlerProperties properties,
            @Qualifier("jsoupWebCrawlerAdapter") WebCrawlerPort jsoupFallback) {
        this.properties = properties;
        this.jsoupFallback = jsoupFallback;
    }

    @Override
    public List<CrawledPageContent> crawlApplication(String targetUrl, int maxPages, PreAuthConfig authConfig) {
        if (properties.seleniumRemoteUrl() == null || properties.seleniumRemoteUrl().isBlank()) {
            return jsoupFallback.crawlApplication(targetUrl, maxPages, authConfig);
        }

        WebDriver driver = null;
        try {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
            driver = new RemoteWebDriver(URI.create(properties.seleniumRemoteUrl()).toURL(), options);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(properties.effectivePageLoadTimeout()));
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

            if (authConfig != null && authConfig.enabled()) {
                performPreAuthentication(driver, targetUrl, authConfig);
            }

            return crawlWithSelenium(driver, targetUrl, Math.max(1, maxPages));
        } catch (Exception ex) {
            log.warn("Crawler Selenium indisponible ({}), repli sur Jsoup : {}",
                    properties.seleniumRemoteUrl(), ex.getMessage());
            return jsoupFallback.crawlApplication(targetUrl, maxPages, authConfig);
        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void performPreAuthentication(WebDriver driver, String fallbackUrl, PreAuthConfig auth) {
        String loginUrl = (auth.loginUrl() != null && !auth.loginUrl().isBlank()) ? auth.loginUrl() : fallbackUrl;
        driver.get(loginUrl);
        waitForSettledDom(driver);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        String userCss = (auth.usernameSelector() != null && !auth.usernameSelector().isBlank())
                ? auth.usernameSelector()
                : "input[type='email'], input[name*='email'], input[name*='user'], input[name*='login'], input[type='text']";
        String passCss = (auth.passwordSelector() != null && !auth.passwordSelector().isBlank())
                ? auth.passwordSelector()
                : "input[type='password']";
        String submitCss = (auth.submitSelector() != null && !auth.submitSelector().isBlank())
                ? auth.submitSelector()
                : "button[type='submit'], input[type='submit'], button";

        WebElement userEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(userCss)));
        userEl.clear();
        userEl.sendKeys(auth.username() != null ? auth.username() : "");

        WebElement passEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(passCss)));
        passEl.clear();
        passEl.sendKeys(auth.password() != null ? auth.password() : "");

        WebElement submitEl = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(submitCss)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitEl);
        waitForSettledDom(driver);
    }

    private List<CrawledPageContent> crawlWithSelenium(WebDriver driver, String rootUrl, int maxPages) {
        List<CrawledPageContent> pages = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>();
        queue.add(rootUrl);
        String rootHost = URI.create(rootUrl).getHost();

        while (!queue.isEmpty() && pages.size() < maxPages) {
            String currentUrl = queue.poll();
            if (!visited.add(currentUrl)) continue;
            try {
                driver.get(currentUrl);
                waitForSettledDom(driver);

                Set<String> buttonsSet = new LinkedHashSet<>();
                Set<String> fieldsSet = new LinkedHashSet<>();
                List<CrawledPageContent.DiscoveredForm> forms = new ArrayList<>();
                List<CrawledPageContent.DiscoveredTab> discoveredTabs = new ArrayList<>();
                List<String> links = new ArrayList<>();

                expandAccordions(driver);
                collectVisibleControls(driver, "", buttonsSet, fieldsSet, forms);

                int tabCount = Math.min(driver.findElements(By.cssSelector(TAB_CSS)).size(),
                        properties.effectiveMaxTabs());
                for (int i = 0; i < tabCount; i++) {
                    try {
                        List<WebElement> currentTabs = driver.findElements(By.cssSelector(TAB_CSS));
                        if (i >= currentTabs.size()) break;
                        WebElement tab = currentTabs.get(i);
                        String tabLabel = extractLabel(tab);
                        String tabHint = buildCssHint(tab);

                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
                        Thread.sleep(250);

                        Set<String> tabButtons = new LinkedHashSet<>();
                        Set<String> tabFields = new LinkedHashSet<>();
                        collectVisibleControls(driver, tabLabel, tabButtons, tabFields, forms);
                        buttonsSet.addAll(tabButtons);
                        fieldsSet.addAll(tabFields);

                        discoveredTabs.add(new CrawledPageContent.DiscoveredTab(
                                tabLabel, tabHint, new ArrayList<>(tabButtons), new ArrayList<>(tabFields)));
                    } catch (Exception ignored) {
                    }
                }

                for (WebElement linkEl : driver.findElements(By.cssSelector("a[href]"))) {
                    try {
                        String href = linkEl.getAttribute("href");
                        if (href != null && href.startsWith("http")) {
                            URI linkUri = URI.create(href);
                            if (rootHost != null && rootHost.equalsIgnoreCase(linkUri.getHost())) {
                                links.add(extractLabel(linkEl) + " -> " + href);
                                if (!visited.contains(href) && queue.size() < maxPages * 2) {
                                    queue.add(href);
                                }
                            }
                        }
                        if (links.size() >= 30) break;
                    } catch (Exception ignored) {
                    }
                }

                List<String> interactives = new ArrayList<>(buttonsSet);
                discoveredTabs.forEach(t -> interactives.add("TAB[" + t.tabLabel() + "] -> " + t.locatorHint()));
                String path = URI.create(currentUrl).getPath();

                pages.add(new CrawledPageContent(
                        currentUrl,
                        driver.getTitle().isBlank() ? currentUrl : driver.getTitle(),
                        (path == null || path.isBlank()) ? "/" : path,
                        interactives, new ArrayList<>(fieldsSet),
                        discoveredTabs, new ArrayList<>(buttonsSet), forms, links));
            } catch (Exception ex) {
                if (pages.isEmpty()) {
                    throw new TargetUrlUnreachableException(
                            "Impossible d'analyser l'URL cible via Selenium : " + currentUrl, ex);
                }
            }
        }
        return pages;
    }

    private void waitForSettledDom(WebDriver driver) {
        try { Thread.sleep(700); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
    }

    private void expandAccordions(WebDriver driver) {
        for (WebElement toggle : driver.findElements(By.cssSelector("[aria-expanded='false'], details > summary"))) {
            try { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", toggle); } catch (Exception ignored) {}
        }
    }

    private void collectVisibleControls(
            WebDriver driver, String tabContext,
            Set<String> buttonsOut, Set<String> fieldsOut,
            List<CrawledPageContent.DiscoveredForm> formsOut) {
        String prefix = (tabContext == null || tabContext.isBlank()) ? "" : "[Onglet: " + tabContext + "] ";

        for (WebElement btn : driver.findElements(
                By.cssSelector("button, [role='button'], input[type='submit'], input[type='button']"))) {
            try {
                if (!btn.isDisplayed()) continue;
                buttonsOut.add(prefix + btn.getTagName() + " '" + extractLabel(btn) + "' (" + buildCssHint(btn) + ")");
                if (buttonsOut.size() >= 45) break;
            } catch (Exception ignored) {}
        }

        for (WebElement field : driver.findElements(By.cssSelector("input, select, textarea"))) {
            try {
                if (!field.isDisplayed()) continue;
                String type = safeAttr(field, "type");
                if ("hidden".equalsIgnoreCase(type) || "submit".equalsIgnoreCase(type)) continue;
                fieldsOut.add(prefix + field.getTagName()
                        + "[type=" + type + ",selector=" + buildCssHint(field)
                        + ",name=" + safeAttr(field, "name")
                        + ",required=" + (field.getAttribute("required") != null) + "]");
                if (fieldsOut.size() >= 40) break;
            } catch (Exception ignored) {}
        }

        if (formsOut.size() < 20) {
            for (WebElement form : driver.findElements(By.cssSelector("form"))) {
                try {
                    if (!form.isDisplayed()) continue;
                    List<String> fFields = new ArrayList<>();
                    for (WebElement input : form.findElements(By.cssSelector("input, select, textarea"))) {
                        fFields.add(input.getTagName() + "[type=" + safeAttr(input, "type")
                                + ",selector=" + buildCssHint(input) + "]");
                    }
                    if (!fFields.isEmpty()) {
                        formsOut.add(new CrawledPageContent.DiscoveredForm(
                                buildCssHint(form), prefix + "action=" + safeAttr(form, "action"), fFields));
                    }
                } catch (Exception ignored) {}
            }
        }
    }

    private String extractLabel(WebElement el) {
        String text = el.getText();
        if (text != null && !text.isBlank()) return text.trim();
        String aria = safeAttr(el, "aria-label");
        if (!aria.isBlank()) return aria;
        String val = safeAttr(el, "value");
        return val.isBlank() ? buildCssHint(el) : val;
    }

    private String buildCssHint(WebElement el) {
        String id = safeAttr(el, "id");
        if (!id.isBlank()) return "#" + id;
        String testId = safeAttr(el, "data-testid");
        if (!testId.isBlank()) return "[data-testid='" + testId + "']";
        String name = safeAttr(el, "name");
        if (!name.isBlank()) return el.getTagName() + "[name='" + name + "']";
        return el.getTagName();
    }

    private String safeAttr(WebElement el, String attr) {
        String v = el.getAttribute(attr);
        return v == null ? "" : v.trim();
    }
}
