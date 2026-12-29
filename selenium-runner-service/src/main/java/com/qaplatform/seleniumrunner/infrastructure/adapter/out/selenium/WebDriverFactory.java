package com.qaplatform.seleniumrunner.infrastructure.adapter.out.selenium;

import com.qaplatform.seleniumrunner.domain.exception.WebDriverExecutionException;
import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.stereotype.Component;

@Component
public class WebDriverFactory {

    private final SeleniumProperties properties;

    public WebDriverFactory(SeleniumProperties properties) {
        this.properties = properties;
    }

    public WebDriver createDriver(BrowserType browserType, boolean headless) {
        try {
            WebDriver driver;
            if (properties.remoteUrl() != null && !properties.remoteUrl().isBlank()) {
                MutableCapabilities capabilities = browserType == BrowserType.FIREFOX
                        ? buildFirefoxOptions(headless)
                        : buildChromeOptions(headless);
                driver = new RemoteWebDriver(URI.create(properties.remoteUrl()).toURL(), capabilities);
            } else if (browserType == BrowserType.FIREFOX) {
                driver = new FirefoxDriver(buildFirefoxOptions(headless));
            } else {
                driver = new ChromeDriver(buildChromeOptions(headless));
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(properties.implicitWaitSeconds()));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(properties.pageLoadTimeoutSeconds()));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(15));
            return driver;
        } catch (Exception ex) {
            throw new WebDriverExecutionException(
                    "Impossible d'initialiser WebDriver (" + browserType + ") : " + ex.getMessage(), ex);
        }
    }

    private ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080");
        return options;
    }

    private FirefoxOptions buildFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920", "--height=1080");
        return options;
    }
}
