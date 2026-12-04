package com.aivle.bookapp.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA Auditing을 켠다.
 * 이게 있어야 BaseEntity의 @CreatedDate · @LastModifiedDate가 자동으로 채워진다.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
