package com.qaplatform.seleniumrunner.infrastructure.adapter.out.selenium;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.springframework.stereotype.Component;

@Component
public class SeleniumLocatorResolver {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZÀÂÄÉÈÊËÎÏÔÖÙÛÜÇ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyzàâäéèêëîïôöùûüç";

    private static final Pattern XPATH_TEXT_PATTERN = Pattern.compile(
            "(?:contains\\(\\s*(?:text\\(\\)|normalize-space\\(\\.\\)|\\.)\\s*,\\s*|text\\(\\)\\s*=\\s*)(['\"])(.*?)\\1");

    public By resolve(String strategy, String locatorValue) {
        if (strategy == null || strategy.isBlank()) {
            return By.cssSelector(locatorValue);
        }
        return switch (strategy.trim().toUpperCase(Locale.ROOT)) {
            case "ID" -> By.id(locatorValue);
            case "XPATH" -> By.xpath(normalizeCaseInsensitiveXpath(locatorValue));
            case "NAME" -> By.name(locatorValue);
            case "LINK_TEXT" -> By.partialLinkText(locatorValue);
            default -> By.cssSelector(locatorValue);
        };
    }

    public List<By> resolveFallbacks(String strategy, String locatorValue) {
        List<By> fallbacks = new ArrayList<>();
        if (locatorValue == null || locatorValue.isBlank()) {
            return fallbacks;
        }
        if ("XPATH".equalsIgnoreCase(strategy)) {
            Matcher m = XPATH_TEXT_PATTERN.matcher(locatorValue);
            if (m.find()) {
                String needle = m.group(2).trim().toLowerCase(Locale.ROOT).replace("'", "");
                if (!needle.isBlank()) {
                    fallbacks.add(By.xpath(
                            "//*[self::button or self::a or self::label or @role='button']"
                                    + "[contains(translate(normalize-space(.), '" + UPPER + "', '" + LOWER + "'), '"
                                    + needle + "')]"));
                    fallbacks.add(By.xpath(
                            "//*[contains(translate(normalize-space(@aria-label), '" + UPPER + "', '" + LOWER + "'), '"
                                    + needle + "')]"));
                }
            }
        } else if ("ID".equalsIgnoreCase(strategy)) {
            fallbacks.add(By.cssSelector("[id='" + locatorValue + "'], [name='" + locatorValue + "']"));
        }
        return fallbacks;
    }

    private String normalizeCaseInsensitiveXpath(String rawXpath) {
        if (rawXpath == null) return "";
        Matcher m = XPATH_TEXT_PATTERN.matcher(rawXpath);
        if (m.find() && !rawXpath.contains("translate(")) {
            String needle = m.group(2).toLowerCase(Locale.ROOT).replace("'", "");
            String replacement = "contains(translate(normalize-space(.), '" + UPPER + "', '" + LOWER + "'), '"
                    + needle + "')";
            return rawXpath.replace(m.group(0) + (m.group(0).startsWith("contains") ? ")" : ""), replacement);
        }
        return rawXpath;
    }
}
