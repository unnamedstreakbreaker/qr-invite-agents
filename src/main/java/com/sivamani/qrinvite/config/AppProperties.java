package com.sivamani.qrinvite.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String baseUrl, String staffKey, boolean seedDemo) {
}
