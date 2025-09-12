package com.bookclub.dto;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

// AppLoansProps.java

@ConfigurationProperties(prefix = "app.loans")
public record AppLoansProps(
        boolean enabled,
        String baseUrl,
        String lendPath) {}

