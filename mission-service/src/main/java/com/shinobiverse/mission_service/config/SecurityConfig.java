package com.shinobiverse.mission_service.config;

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
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/info",
                                "/actuator/metrics",
                                "/actuator/metrics/**",
                                "/actuator/prometheus"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:read")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:write")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:write")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:write")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/missions/**"
                        ).hasAuthority("SCOPE_mission:write")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/missions/*/complete"
                        ).hasAuthority("SCOPE_mission:write")

                        .anyRequest().denyAll()

                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(Customizer.withDefaults())
                )

                .build();
    }
}
