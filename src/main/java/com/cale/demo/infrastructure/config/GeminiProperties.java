
package com.cale.demo.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "gemini.api")
public record GeminiProperties(
        @NotBlank String key,
        @NotBlank String model
) {
}
