package org.openapitools.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Llamadas a otros servicios  */
@ConfigurationProperties(prefix = "clients")
public record ClientProperties(
        Target users,
        Target category,
        Duration connectTimeout,
        Duration readTimeout) {

    public record Target(String baseUrl) {
    }
}
