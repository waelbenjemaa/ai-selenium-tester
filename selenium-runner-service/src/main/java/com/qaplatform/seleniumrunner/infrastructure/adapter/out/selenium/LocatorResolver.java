package com.qaplatform.seleniumrunner.infrastructure.adapter.out.selenium;

import org.openqa.selenium.By;
import org.springframework.stereotype.Component;

@Component
public class LocatorResolver {
    public By resolve(String strategy, String value) {
        if (strategy == null) {
            return By.cssSelector(value);
        }
        return switch (strategy.toUpperCase()) {
            case "ID" -> By.id(value);
            case "XPATH" -> By.xpath(value);
            case "NAME" -> By.name(value);
            case "LINK_TEXT" -> By.linkText(value);
            default -> By.cssSelector(value);
        };
    }
}
