package com.shinobiverse.team_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                        "/actuator/health",
                                        "/actuator/info",
                                        "/actuator/metrics",
                                        "/actuator/metrics/**",
                                        "/actuator/prometheus"
                                ).permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/teams/**")
                        .hasAuthority("SCOPE_team:read")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/teams",
                                "/api/teams/*/members"
                        ).hasAuthority("SCOPE_team:write")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/teams/*/members/*"
                        ).hasAuthority("SCOPE_team:write")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/teams/**"
                        ).hasAuthority("SCOPE_team:write")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/teams/*"
                        ).hasAuthority("SCOPE_team:write")

                        .requestMatchers("/api/teams/**").denyAll()
                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(Customizer.withDefaults())
                )
                .build();
    }
}