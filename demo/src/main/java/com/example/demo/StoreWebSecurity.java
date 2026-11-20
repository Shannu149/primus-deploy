package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class StoreWebSecurity {
    @Bean
    @Profile("production")
    SecurityFilterChain hostedStore(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin", "/admin/").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/chat/status",
                        "/api/pmp/cards/*", "/api/store-information").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/orders", "/api/chat", "/api/pmp/requests").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll())
            .csrf(csrf -> csrf.csrfTokenRepository(
                    org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler())
                .ignoringRequestMatchers(request -> "POST".equals(request.getMethod()) &&
                    java.util.Set.of("/api/orders", "/api/chat", "/api/pmp/requests").contains(request.getServletPath())))
            .httpBasic(Customizer.withDefaults()).build();
    }

    @Bean
    @Profile("!production")
    SecurityFilterChain localStore(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(csrf -> csrf.disable()).build();
    }
}
