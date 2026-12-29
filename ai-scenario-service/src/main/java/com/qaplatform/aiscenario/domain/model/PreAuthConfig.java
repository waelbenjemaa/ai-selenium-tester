package com.qaplatform.aiscenario.domain.model;

public record PreAuthConfig(
        boolean enabled,
        String loginUrl,
        String username,
        String password,
        String usernameSelector,
        String passwordSelector,
        String submitSelector) {

    public static PreAuthConfig disabled() {
        return new PreAuthConfig(false, null, null, null, null, null, null);
    }

    @Override
    public String toString() {
        return "PreAuthConfig[enabled=" + enabled
                + ", loginUrl=" + loginUrl
                + ", username=" + username
                + ", password=********]";
    }
}
