package com.qaplatform.seleniumrunner.domain.model;

public record PreAuthConfig(
        boolean enabled,
        String loginUrl,
        String username,
        String password,
        String usernameSelector,
        String passwordSelector,
        String submitSelector) {

    @Override
    public String toString() {
        return "PreAuthConfig[enabled=" + enabled + ", loginUrl=" + loginUrl
                + ", username=" + username + ", password=********]";
    }
}
