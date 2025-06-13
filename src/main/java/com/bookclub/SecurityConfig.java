package com.bookclub;

import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@Configuration
//@EnableWebSecurity

public class SecurityConfig {

//    @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http.cors().and().csrf().disable()
//             .authorizeHttpRequests(authorize -> authorize
//                 .requestMatchers("/graphql", "/graphql/**").permitAll() // Permit all access to /graphql
//                 .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Allow CORS preflight requests
//                 .anyRequest().permitAll() // For testing, permit all requests globally
//             );

//         return http.build();
//     }
}