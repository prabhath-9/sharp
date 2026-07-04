package com.sharp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Enables @CreatedDate / @LastModifiedDate population on auditable entities. */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
