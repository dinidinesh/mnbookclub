package com.bookclub;

import com.bookclub.dto.AppLoansProps;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@EnableConfigurationProperties(AppLoansProps.class)
@Configuration
public class AppConfig {}