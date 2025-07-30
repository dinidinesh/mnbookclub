package com.bookclub;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;


@Configuration
public class CorsConfig {

    @Value("${cors.allowedOrigins}")
    private String[] allowedOrigins;

     @Bean
    public CorsFilter corsFilter() {
        System.out.println("Setting CORS config");
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        //config.addAllowedOriginPattern("*"); // Allows any origin
        // config.setAllowedOrigins(Arrays.asList(allowedOrigins));
         System.out.println("Active origins: " + Arrays.toString(allowedOrigins));
         config.setAllowedOriginPatterns(Arrays.asList(allowedOrigins));

         //config.addAllowedHeader("*");        // Allows any header
         config.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization", "X-Requested-With", "Origin", "Accept"));
         config.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));


         //config.addAllowedMethod("*");
         config.setAllowedMethods(Arrays.asList("GET", "POST", "OPTIONS", "PUT", "DELETE", "PATCH"));
        // Allows any HTTP method

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); // Applies to all endpoints

        return new CorsFilter(source);
    }
}