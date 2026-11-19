package org.openapitools.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix="clients")
public record ClientProperties (Target bills, Duration connectTimeout, Duration readTimeout) {
    public record Target (String baseUrl){

    }
}
