package com.cvmatch.api.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.hf")
public record HfProperties(
        String baseUrl,
        String model,
        String apiKey
) {}
