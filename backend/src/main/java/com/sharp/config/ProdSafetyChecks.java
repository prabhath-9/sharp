package com.sharp.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Fails startup fast under the {@code prod} profile if the app is still
 * configured with the dev-only default JWT secret — better a startup crash
 * than a production deployment silently signing tokens with a well-known key.
 */
@Component
@Profile("prod")
@RequiredArgsConstructor
public class ProdSafetyChecks {

    private static final String DEV_DEFAULT_SECRET =
            "sharp-dev-secret-change-me-please-0123456789-abcdef";

    @Value("${sharp.security.jwt.secret}")
    private String jwtSecret;

    @PostConstruct
    public void verifyJwtSecretIsNotTheDevDefault() {
        if (DEV_DEFAULT_SECRET.equals(jwtSecret)) {
            throw new IllegalStateException(
                    "Refusing to start with the default dev JWT secret under the 'prod' profile. "
                            + "Set SHARP_JWT_SECRET to a unique, sufficiently long secret.");
        }
    }
}
