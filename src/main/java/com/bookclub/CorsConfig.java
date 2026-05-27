package com.bookclub;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;


@Configuration
public class CorsConfig {

    @Value("${cors.allowedOrigins}")
    private String[] allowedOrigins;


    // ✅ Development CORS
//    @Bean
//    @Profile("dev")
//    public CorsFilter devCorsFilter() {
//        CorsConfiguration config = new CorsConfiguration();
//        config.setAllowCredentials(false);
////        config.setAllowedOrigins(Arrays.asList(
//////                "http://localhost:3000",  // React dev server
//////                "http://127.0.0.1:3000",
//////                "http://192.168.86.58:3000",
//////                "http://localhost:4000",  // Altair
//////                "http://127.0.0.1:4000",
//////                "http://192.168.86.58:4000",
//////                "https://studio.apollographql.com",// Apollo Studio
//////                "chrome-extension://flnheeellpciglgpaodhkhmapeljopja" //Altair
////
////                // ✅ Use patterns to allow localhost on any port
////
////        ));
//
//        config.addAllowedOriginPattern("*");
//        config.addAllowedOriginPattern("http://127.0.0.1:*");
//        config.addAllowedMethod("*");
//        config.addAllowedHeader("*");
//        config.addExposedHeader("*");
//        config.setAllowCredentials(true);
//        System.out.println("CORS filter initialized for dev mode...");
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return new CorsFilter(source);
//    }

    // ✅ Production CORS
    @Bean
    @Profile("prod")
//    public CorsFilter prodCorsFilter() {
//        System.out.println("CORS filter initializing for prod mode with allowed origins 1: " + Arrays.toString(allowedOrigins));
//        CorsConfiguration config = new CorsConfiguration();
//        config.setAllowCredentials(true);
//        System.out.println("Active origins: " + Arrays.toString(allowedOrigins));
//        //config.setAllowedOrigins(Arrays.asList(allowedOrigins));
//        config.setAllowedOriginPatterns(List.of(
//                "https://www.mnodugarakatte.com",
//                "https://mnodugarakatte.com"
//        ));
//        config.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization", "X-Requested-With", "Origin", "Accept"));
//        config.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
//        config.setAllowedMethods(Arrays.asList("GET", "POST", "OPTIONS", "PUT", "DELETE", "PATCH"));
//        //config.addAllowedHeader("*");
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return new CorsFilter(source);
//    }


    CorsConfigurationSource corsConfigurationSource() {
        System.out.println("CORS filter initializing for prod ");
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of(
                "https://www.mnodugarakatte.com",
                "https://mnodugarakatte.com"
        ));
        cfg.setAllowedMethods(List.of("POST","GET","OPTIONS"));
        cfg.setAllowedHeaders(List.of("Content-Type","Authorization","X-Requested-With","Origin","Accept"));
        cfg.setExposedHeaders(List.of("Authorization","Content-Type"));
        cfg.setAllowCredentials(true);
        cfg.setMaxAge(600L);

        UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/**", cfg);
        return src;
    }
//    @Bean
//    public FilterRegistrationBean<CorsFilter> corsFilterRegistration() {
//        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(corsConfigurationSource()));
//        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
//        return bean;
//    }

}
