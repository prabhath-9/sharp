package com.sharp.config;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ProdSafetyChecksTest {

    @Test
    void refusesToStart_whenJwtSecretIsStillTheDevDefault() {
        ProdSafetyChecks checks = new ProdSafetyChecks();
        ReflectionTestUtils.setField(checks, "jwtSecret",
                "sharp-dev-secret-change-me-please-0123456789-abcdef");

        assertThatThrownBy(checks::verifyJwtSecretIsNotTheDevDefault)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("dev JWT secret");
    }

    @Test
    void startsCleanly_whenJwtSecretHasBeenOverridden() {
        ProdSafetyChecks checks = new ProdSafetyChecks();
        ReflectionTestUtils.setField(checks, "jwtSecret", "a-unique-production-secret-0123456789");

        assertThatCode(checks::verifyJwtSecretIsNotTheDevDefault).doesNotThrowAnyException();
    }
}
