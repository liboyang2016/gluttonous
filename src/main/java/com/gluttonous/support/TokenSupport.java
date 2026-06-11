package com.gluttonous.support;

public final class TokenSupport {
    private TokenSupport() {
    }

    public static String extractBearerToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring("Bearer ".length()).trim();
    }
}
