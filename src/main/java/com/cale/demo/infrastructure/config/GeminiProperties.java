package com.cale.demo.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "gemini.api")
public record GeminiProperties(
        String key,
        String model
) {
}
